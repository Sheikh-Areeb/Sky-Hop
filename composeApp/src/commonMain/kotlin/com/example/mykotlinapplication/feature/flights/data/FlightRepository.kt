package com.example.mykotlinapplication.feature.flights.data

import com.example.mykotlinapplication.feature.flights.domain.AirportOption
import com.example.mykotlinapplication.feature.flights.domain.FlightOffer
import com.example.mykotlinapplication.feature.flights.domain.FlightSearchRequest

class FlightRepository {

    fun searchAirports(query: String): List<AirportOption> {
        val q = query.trim().lowercase()
        if (q.length < 3) return emptyList()
        return mockAirports
            .filter {
                it.title.lowercase().contains(q) ||
                    it.subtitle.lowercase().contains(q) ||
                    it.skyId.lowercase().contains(q)
            }
            .take(6)
    }

    fun searchFlights(request: FlightSearchRequest): List<FlightOffer> {
        // Returns mock offers filtered to reflect the selected route for realism
        val origin = request.selectedOrigin?.skyId ?: return mockFlightOffers
        val destination = request.selectedDestination?.skyId ?: return mockFlightOffers
        return mockFlightOffers.map { offer ->
            offer.copy(
                outboundSummary = "$origin to $destination",
                returnSummary = offer.returnSummary?.let { "$destination to $origin" },
            )
        }
    }
}
