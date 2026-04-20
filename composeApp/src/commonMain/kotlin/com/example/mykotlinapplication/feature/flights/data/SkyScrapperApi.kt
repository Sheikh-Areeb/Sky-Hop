package com.example.mykotlinapplication.feature.flights.data

import com.example.mykotlinapplication.feature.flights.domain.AirportOption
import com.example.mykotlinapplication.feature.flights.domain.FlightOffer
import com.example.mykotlinapplication.feature.flights.domain.FlightSearchRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

val appJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
}

data class RapidApiConfig(
    val apiKey: String = "8280b6f808msh7353c95fb1ceed3p13d81cjsn16a198807a2e",
    val apiHost: String = "sky-scrapper.p.rapidapi.com",
)

val rapidApiConfig = RapidApiConfig()

fun buildHttpClient(): HttpClient = HttpClient {
    install(ContentNegotiation) {
        json(appJson)
    }
    install(Logging) {
        logger = object : Logger {
            override fun log(message: String) { println("[Ktor] $message") }
        }
        level = LogLevel.BODY
    }
}

class SkyScrapperApi(
    private val client: HttpClient = buildHttpClient(),
    private val config: RapidApiConfig = rapidApiConfig,
) {
    val isConfigured: Boolean
        get() = config.apiKey.isNotBlank() && config.apiKey != "YOUR_RAPIDAPI_KEY"

    suspend fun searchAirports(query: String): List<AirportOption> {
        if (!isConfigured || query.trim().length < 2) return emptyList()

        val result = runCatching {
            client.get("https://${config.apiHost}/api/v1/flights/searchAirport") {
                header("x-rapidapi-key", config.apiKey)
                header("x-rapidapi-host", config.apiHost)
                parameter("query", query.trim())
                parameter("locale", "en-US")
            }.body<AirportSearchResponse>()
        }

        val data = result.getOrNull()?.data
        if (!data.isNullOrEmpty()) {
            return data.mapNotNull { item ->
                val params = item.navigation?.relevantFlightParams ?: return@mapNotNull null
                val skyId = params.skyId ?: return@mapNotNull null
                val entityId = params.entityId ?: return@mapNotNull null
                AirportOption(
                    skyId = skyId,
                    entityId = entityId,
                    title = item.presentation?.title.orEmpty(),
                    subtitle = item.presentation?.subtitle.orEmpty(),
                )
            }
        }

        // API failed or returned empty — use local mock data filtered by query
        val q = query.trim().lowercase()
        return mockAirports.filter {
            it.title.lowercase().contains(q) || it.subtitle.lowercase().contains(q) || it.skyId.lowercase().contains(q)
        }.take(6)
    }

    suspend fun searchFlights(request: FlightSearchRequest): List<FlightOffer> {
        check(isConfigured) {
            "Add your RapidAPI key in RapidApiConfig before searching flights."
        }

        val origin = request.selectedOrigin ?: searchAirports(request.originQuery).firstOrNull()
        val destination = request.selectedDestination ?: searchAirports(request.destinationQuery).firstOrNull()

        require(origin != null) { "Select a valid origin airport or city." }
        require(destination != null) { "Select a valid destination airport or city." }

        val response = runCatching {
            client.get("https://${config.apiHost}/api/v2/flights/searchFlights") {
                header("x-rapidapi-key", config.apiKey)
                header("x-rapidapi-host", config.apiHost)
                parameter("originSkyId", origin.skyId)
                parameter("destinationSkyId", destination.skyId)
                parameter("originEntityId", origin.entityId)
                parameter("destinationEntityId", destination.entityId)
                parameter("date", request.departDate)
                request.returnDate?.let { parameter("returnDate", it) }
                parameter("cabinClass", request.cabinClass.apiValue)
                parameter("adults", request.adults.toString())
                parameter("sortBy", "best")
                parameter("currency", "USD")
                parameter("market", "en-US")
                parameter("countryCode", "US")
            }.body<FlightSearchResponse>()
        }.getOrNull()

        val itineraries = response?.data?.itineraries.orEmpty()
        if (itineraries.isEmpty()) return mockFlightOffers

        return itineraries.mapNotNull { itinerary ->
            val outboundLeg = itinerary.legs.firstOrNull() ?: return@mapNotNull null
            val returnLeg = itinerary.legs.getOrNull(1)
            val carrier = outboundLeg.carriers?.marketing?.firstOrNull()?.name
                ?: outboundLeg.segments.firstOrNull()?.marketingCarrier?.name
                ?: outboundLeg.segments.firstOrNull()?.operatingCarrier?.name
                ?: "Unknown carrier"

            FlightOffer(
                price = itinerary.price?.formatted ?: itinerary.price?.raw?.let { "$$it" } ?: "See details",
                scoreLabel = itinerary.score?.let { "Score ${it.toInt()}" } ?: "Best match",
                carrierName = carrier,
                outboundSummary = "${outboundLeg.origin?.displayCode.orEmpty()} to ${outboundLeg.destination?.displayCode.orEmpty()}",
                outboundTiming = "${formatApiDate(outboundLeg.departure)} - ${formatApiDate(outboundLeg.arrival)}",
                outboundStops = stopLabel(outboundLeg.stopCount),
                returnSummary = returnLeg?.let { "${it.origin?.displayCode.orEmpty()} to ${it.destination?.displayCode.orEmpty()}" },
                returnTiming = returnLeg?.let { "${formatApiDate(it.departure)} - ${formatApiDate(it.arrival)}" },
                returnStops = returnLeg?.stopCount?.let(::stopLabel),
            )
        }
    }
}

private fun stopLabel(stops: Int?): String = when (stops ?: 0) {
    0 -> "Nonstop"
    1 -> "1 stop"
    else -> "${stops ?: 0} stops"
}

private fun formatApiDate(value: String?): String {
    if (value.isNullOrBlank()) return "Time unavailable"
    return value.replace("T", " ").take(16)
}

@Serializable
private data class AirportSearchResponse(
    val data: List<AirportItem> = emptyList(),
)

@Serializable
private data class AirportItem(
    val presentation: AirportPresentation? = null,
    val navigation: AirportNavigation? = null,
)

@Serializable
private data class AirportPresentation(
    val title: String? = null,
    val subtitle: String? = null,
)

@Serializable
private data class AirportNavigation(
    val relevantFlightParams: RelevantFlightParams? = null,
)

@Serializable
private data class RelevantFlightParams(
    val skyId: String? = null,
    val entityId: String? = null,
)

@Serializable
private data class FlightSearchResponse(
    val data: FlightSearchData? = null,
)

@Serializable
private data class FlightSearchData(
    val itineraries: List<FlightItinerary> = emptyList(),
)

@Serializable
private data class FlightItinerary(
    val score: Double? = null,
    val price: FlightPrice? = null,
    val legs: List<FlightLeg> = emptyList(),
)

@Serializable
private data class FlightPrice(
    val raw: Double? = null,
    val formatted: String? = null,
)

@Serializable
private data class FlightLeg(
    val origin: PlaceRef? = null,
    val destination: PlaceRef? = null,
    val departure: String? = null,
    val arrival: String? = null,
    val stopCount: Int? = null,
    val carriers: CarriersWrapper? = null,
    val segments: List<FlightSegment> = emptyList(),
)

@Serializable
private data class FlightSegment(
    val marketingCarrier: Carrier? = null,
    val operatingCarrier: Carrier? = null,
)

@Serializable
private data class CarriersWrapper(
    val marketing: List<Carrier> = emptyList(),
)

@Serializable
private data class Carrier(
    val name: String? = null,
    @SerialName("alternateId") val alternateId: String? = null,
)

@Serializable
private data class PlaceRef(
    val name: String? = null,
    val displayCode: String? = null,
)
