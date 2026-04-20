package com.example.mykotlinapplication.app.screens.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mykotlinapplication.app.AppController
import com.example.mykotlinapplication.app.AppUiState
import com.example.mykotlinapplication.feature.flights.domain.AirportOption
import com.example.mykotlinapplication.feature.flights.domain.CabinClass
import com.example.mykotlinapplication.feature.flights.domain.SuggestionField
import com.example.mykotlinapplication.feature.flights.domain.TripType

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    uiState: AppUiState,
    controller: AppController,
) {
    val form = uiState.searchForm
    val userName = uiState.currentUser?.fullName.orEmpty()
    val userInitial = userName.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    val firstName = userName.split(" ").firstOrNull().orEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // ── Gradient header ──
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Hello, $firstName ✈",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Text(
                            text = "Where would you like to fly?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.82f),
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.22f),
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = userInitial,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                            }
                        }
                        TextButton(onClick = controller::signOut) {
                            Text(text = "Sign out", color = Color.White)
                        }
                    }
                }
            }
        }

        // ── Search form card ──
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Trip type chips
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TripType.entries.forEach { tripType ->
                            FilterChip(
                                selected = tripType == form.tripType,
                                onClick = { controller.updateTripType(tripType) },
                                label = { Text(tripType.label) },
                                leadingIcon = if (tripType == form.tripType) {
                                    { Text("✓", style = MaterialTheme.typography.labelSmall) }
                                } else null,
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    // Origin
                    OutlinedTextField(
                        value = form.originQuery,
                        onValueChange = controller::updateOriginQuery,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("From") },
                        supportingText = {
                            if (form.originQuery.isNotBlank() && form.selectedOrigin == null)
                                Text("Tap a suggestion below to select", color = MaterialTheme.colorScheme.error)
                            else
                                Text("Airport or city")
                        },
                        isError = form.originQuery.isNotBlank() && form.selectedOrigin == null,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        leadingIcon = { Text("✈", style = MaterialTheme.typography.bodyMedium) },
                    )
                    SuggestionList(
                        suggestions = form.originSuggestions,
                        isLoading = form.loadingSuggestionsFor == SuggestionField.ORIGIN,
                        onSelect = controller::selectOrigin,
                    )

                    // Swap button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        OutlinedButton(
                            onClick = controller::swapOriginDestination,
                            shape = CircleShape,
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.size(40.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Text("⇅", style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    // Destination
                    OutlinedTextField(
                        value = form.destinationQuery,
                        onValueChange = controller::updateDestinationQuery,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("To") },
                        supportingText = {
                            if (form.destinationQuery.isNotBlank() && form.selectedDestination == null)
                                Text("Tap a suggestion below to select", color = MaterialTheme.colorScheme.error)
                            else
                                Text("Airport or city")
                        },
                        isError = form.destinationQuery.isNotBlank() && form.selectedDestination == null,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        leadingIcon = { Text("🛬", style = MaterialTheme.typography.bodyMedium) },
                    )
                    SuggestionList(
                        suggestions = form.destinationSuggestions,
                        isLoading = form.loadingSuggestionsFor == SuggestionField.DESTINATION,
                        onSelect = controller::selectDestination,
                    )

                    // Dates
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OutlinedTextField(
                            value = form.departDate,
                            onValueChange = controller::updateDepartDate,
                            modifier = Modifier.weight(1f),
                            label = { Text("Depart") },
                            supportingText = {
                                val hint = formatDateHint(form.departDate)
                                Text(if (hint.isNotEmpty()) hint else "e.g. 20260501")
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        )
                        if (form.tripType == TripType.ROUND_TRIP) {
                            OutlinedTextField(
                                value = form.returnDate,
                                onValueChange = controller::updateReturnDate,
                                modifier = Modifier.weight(1f),
                                label = { Text("Return") },
                                supportingText = {
                                    val hint = formatDateHint(form.returnDate)
                                    Text(if (hint.isNotEmpty()) hint else "e.g. 20260508")
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            )
                        }
                    }

                    // Passengers stepper
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Passengers",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            val n = form.adults.toIntOrNull() ?: 1
                            Text(
                                text = if (n == 1) "1 adult" else "$n adults",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val n = form.adults.toIntOrNull() ?: 1
                                    if (n > 1) controller.updateAdults((n - 1).toString())
                                },
                                shape = CircleShape,
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.size(36.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Text("−", style = MaterialTheme.typography.titleMedium)
                            }
                            Text(
                                text = form.adults.ifEmpty { "1" },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(28.dp),
                                textAlign = TextAlign.Center,
                            )
                            OutlinedButton(
                                onClick = {
                                    val n = form.adults.toIntOrNull() ?: 1
                                    if (n < 9) controller.updateAdults((n + 1).toString())
                                },
                                shape = CircleShape,
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.size(36.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Text("+", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }

                    // Cabin class
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Cabin class",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CabinClass.entries.forEach { cabin ->
                                FilterChip(
                                    selected = form.cabinClass == cabin,
                                    onClick = { controller.updateCabinClass(cabin) },
                                    label = { Text(cabin.label) },
                                )
                            }
                        }
                    }

                    // Search button
                    Button(
                        onClick = controller::searchFlights,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        if (uiState.isSearching) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Searching…")
                        } else {
                            Text(
                                text = "Search flights",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }

        // ── Empty state ──
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 48.dp, horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("🌍", style = MaterialTheme.typography.displaySmall)
                Text(
                    text = "Find your next flight",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Enter a route and dates above, then tap Search to compare available itineraries.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

// ─── Suggestion list ──────────────────────────────────────────────────────────

@Composable
internal fun SuggestionList(
    suggestions: List<AirportOption>,
    isLoading: Boolean,
    onSelect: (AirportOption) -> Unit,
) {
    if (isLoading) {
        Row(
            modifier = Modifier.padding(start = 4.dp, top = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
            Text(
                text = "Finding airports…",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    if (suggestions.isNotEmpty()) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                suggestions.forEachIndexed { index, suggestion ->
                    if (index > 0) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                            modifier = Modifier.padding(horizontal = 12.dp),
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(suggestion) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "✈",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = suggestion.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = suggestion.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─── Helpers ──────────────────────────────────────────────────────────────────

/** Returns "1 May 2026" for a valid YYYY-MM-DD input, empty string otherwise. */
internal fun formatDateHint(date: String): String {
    if (date.length != 10) return ""
    val parts = date.split("-")
    if (parts.size != 3) return ""
    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val monthName = months.getOrNull((parts[1].toIntOrNull() ?: return "") - 1) ?: return ""
    val day = parts[2].toIntOrNull() ?: return ""
    return "$day $monthName ${parts[0]}"
}
