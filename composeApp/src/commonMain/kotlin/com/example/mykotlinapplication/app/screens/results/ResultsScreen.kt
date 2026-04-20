package com.example.mykotlinapplication.app.screens.results

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mykotlinapplication.app.AppController
import com.example.mykotlinapplication.app.AppUiState
import com.example.mykotlinapplication.feature.flights.domain.FlightOffer

@Composable
fun ResultsScreen(
    uiState: AppUiState,
    controller: AppController,
) {
    val form = uiState.searchForm
    val routeLabel = buildString {
        append(form.selectedOrigin?.skyId ?: form.originQuery)
        append("  →  ")
        append(form.selectedDestination?.skyId ?: form.destinationQuery)
    }
    val subtitleParts = buildList {
        add(form.departDate.let { d ->
            if (d.length == 10) "${d.substring(8, 10)} ${
                listOf("Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec")
                    .getOrElse(d.substring(5, 7).toIntOrNull()?.minus(1) ?: 12) { "" }
            } ${d.substring(0, 4)}" else d
        })
        if (form.tripType.name == "ROUND_TRIP" && form.returnDate.length == 10) {
            val r = form.returnDate
            add("→ ${r.substring(8, 10)} ${
                listOf("Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec")
                    .getOrElse(r.substring(5, 7).toIntOrNull()?.minus(1) ?: 12) { "" }
            } ${r.substring(0, 4)}")
        }
        val n = form.adults.toIntOrNull() ?: 1
        add(if (n == 1) "1 adult" else "$n adults")
        add(form.cabinClass.label)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // ── Header ──
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF1060AC),
                                Color(0xFF1060AC).copy(alpha = 0.85f),
                            ),
                        ),
                    ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = controller::navigateBack) {
                            Text(
                                text = "←",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = routeLabel,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                            Text(
                                text = subtitleParts.joinToString(" · "),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f),
                            )
                        }
                    }
                }
            }
        }

        // ── Results count ──
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Available flights",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = "${uiState.offers.size} results",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // ── Flight cards ──
        items(uiState.offers) { offer ->
            FlightOfferCard(offer = offer)
        }
    }
}

// ─── Flight offer card ────────────────────────────────────────────────────────

@Composable
private fun FlightOfferCard(offer: FlightOffer) {
    val initial = offer.carrierName.firstOrNull()?.uppercaseChar()?.toString() ?: "?"

    val (scoreBadgeLabel, scoreBadgeColor) = when (offer.scoreLabel) {
        "Best value" -> Pair("Best value", Color(0xFFF57C00))
        "Cheapest"   -> Pair("Cheapest",   Color(0xFF2E7D32))
        "Fastest"    -> Pair("Fastest",    Color(0xFF1565C0))
        else         -> Pair(null, Color.Transparent)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Carrier row + price
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = initial,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = offer.carrierName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        if (scoreBadgeLabel != null) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = scoreBadgeColor.copy(alpha = 0.14f),
                            ) {
                                Text(
                                    text = scoreBadgeLabel,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = scoreBadgeColor,
                                )
                            }
                        }
                    }
                }
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = offer.price,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        text = "per person",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            FlightLegSummary(
                title = "Outbound",
                route = offer.outboundSummary,
                timing = offer.outboundTiming,
                stops = offer.outboundStops,
                isOutbound = true,
            )

            if (offer.returnSummary != null && offer.returnTiming != null && offer.returnStops != null) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                FlightLegSummary(
                    title = "Return",
                    route = offer.returnSummary,
                    timing = offer.returnTiming,
                    stops = offer.returnStops,
                    isOutbound = false,
                )
            }
        }
    }
}

// ─── Flight leg summary ───────────────────────────────────────────────────────

@Composable
private fun FlightLegSummary(
    title: String,
    route: String,
    timing: String,
    stops: String,
    isOutbound: Boolean = true,
) {
    val routeParts = route.split(" to ")
    val originCode = routeParts.getOrElse(0) { route }
    val destCode   = routeParts.getOrElse(1) { "" }

    val timingParts = timing.split(" - ")
    val depPart = timingParts.getOrElse(0) { "" }
    val arrPart = timingParts.getOrElse(1) { "" }
    val depTime = depPart.substringAfter(" ").take(5).ifEmpty { depPart }
    val arrTime = arrPart.substringAfter(" ").take(5).ifEmpty { arrPart }
    val isNextDay = depPart.take(10) != arrPart.take(10)
        && depPart.length >= 10 && arrPart.length >= 10

    val stopColor = when {
        stops.startsWith("Non") -> Color(0xFF2E7D32)
        stops.startsWith("1")   -> Color(0xFFE65100)
        else                    -> Color(0xFFC62828)
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Direction tag
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = if (isOutbound) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.secondaryContainer,
        ) {
            Text(
                text = title,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (isOutbound) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.secondary,
            )
        }

        // Timeline: DEP ─── stop badge ─── ARR
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Departure
            Column(
                horizontalAlignment = Alignment.Start,
                modifier = Modifier.width(56.dp),
            ) {
                Text(
                    text = depTime,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = originCode,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Centre: stop badge + divider line
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Surface(shape = RoundedCornerShape(50), color = stopColor) {
                    Text(
                        text = stops,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }

            // Arrival
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.width(56.dp),
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = arrTime,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    if (isNextDay) {
                        Text(
                            text = "+1",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 2.dp, top = 2.dp),
                        )
                    }
                }
                Text(
                    text = destCode,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
