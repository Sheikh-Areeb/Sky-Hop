package com.example.mykotlinapplication.feature.flights.domain

enum class TripType(val label: String) {
    ROUND_TRIP("Round trip"),
    ONE_WAY("One way"),
}

enum class CabinClass(val label: String, val apiValue: String) {
    ECONOMY("Economy", "economy"),
    BUSINESS("Business", "business"),
    FIRST("First", "first"),
}

enum class SuggestionField {
    ORIGIN,
    DESTINATION,
}

data class AirportOption(
    val skyId: String,
    val entityId: String,
    val title: String,
    val subtitle: String,
) {
    val displayLabel: String = listOf(title, subtitle)
        .filter { it.isNotBlank() }
        .joinToString(", ")
}

data class SearchFormState(
    val originQuery: String = "",
    val destinationQuery: String = "",
    val departDate: String = "2026-05-01",
    val returnDate: String = "2026-05-08",
    val adults: String = "1",
    val tripType: TripType = TripType.ROUND_TRIP,
    val cabinClass: CabinClass = CabinClass.ECONOMY,
    val selectedOrigin: AirportOption? = null,
    val selectedDestination: AirportOption? = null,
    val originSuggestions: List<AirportOption> = emptyList(),
    val destinationSuggestions: List<AirportOption> = emptyList(),
    val loadingSuggestionsFor: SuggestionField? = null,
)

data class FlightOffer(
    val price: String,
    val scoreLabel: String,
    val carrierName: String,
    val outboundSummary: String,
    val outboundTiming: String,
    val outboundStops: String,
    val returnSummary: String? = null,
    val returnTiming: String? = null,
    val returnStops: String? = null,
)

data class FlightSearchRequest(
    val originQuery: String,
    val destinationQuery: String,
    val selectedOrigin: AirportOption?,
    val selectedDestination: AirportOption?,
    val departDate: String,
    val returnDate: String?,
    val adults: Int,
    val cabinClass: CabinClass,
)
