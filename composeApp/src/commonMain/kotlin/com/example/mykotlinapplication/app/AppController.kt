package com.example.mykotlinapplication.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.mykotlinapplication.feature.auth.data.AuthRepository
import com.example.mykotlinapplication.feature.auth.domain.SignUpFormState
import com.example.mykotlinapplication.feature.flights.data.SkyScrapperApi
import com.example.mykotlinapplication.feature.flights.domain.AirportOption
import com.example.mykotlinapplication.feature.flights.domain.CabinClass
import com.example.mykotlinapplication.feature.flights.domain.FlightSearchRequest
import com.example.mykotlinapplication.feature.flights.domain.SuggestionField
import com.example.mykotlinapplication.feature.flights.domain.TripType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AppController(
    private val authRepository: AuthRepository = AuthRepository(),
    private val skyScrapperApi: SkyScrapperApi = SkyScrapperApi(),
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var originSuggestionJob: Job? = null
    private var destinationSuggestionJob: Job? = null
    // Cache: query -> results. Avoids hitting the API for the same string twice.
    private val suggestionCache = mutableMapOf<String, List<AirportOption>>()

    var uiState by mutableStateOf(
        AppUiState(
            currentUser = authRepository.currentUser(),
            infoMessage = if (skyScrapperApi.isConfigured) null else "Add your RapidAPI key in RapidApiConfig to enable live search results.",
        )
    )
        private set

    fun onDispose() {
        scope.cancel()
    }

    fun updateName(value: String) {
        uiState = uiState.copy(signUpForm = uiState.signUpForm.copy(fullName = value), errorMessage = null)
    }

    fun updateEmail(value: String) {
        uiState = uiState.copy(signUpForm = uiState.signUpForm.copy(email = value), errorMessage = null)
    }

    fun updatePassword(value: String) {
        uiState = uiState.copy(signUpForm = uiState.signUpForm.copy(password = value), errorMessage = null)
    }

    fun updateConfirmPassword(value: String) {
        uiState = uiState.copy(signUpForm = uiState.signUpForm.copy(confirmPassword = value), errorMessage = null)
    }

    fun submitSignUp() {
        val result = authRepository.signUp(uiState.signUpForm)
        result.fold(
            onSuccess = { user ->
                uiState = uiState.copy(
                    currentUser = user,
                    signUpForm = SignUpFormState(),
                    errorMessage = null,
                    infoMessage = "Welcome ${user.fullName}. Search and compare routes below.",
                )
            },
            onFailure = { error ->
                uiState = uiState.copy(errorMessage = error.message)
            },
        )
    }

    fun switchToLogin() {
        uiState = uiState.copy(showLogin = true, errorMessage = null)
    }

    fun switchToSignUp() {
        uiState = uiState.copy(showLogin = false, errorMessage = null)
    }

    fun updateLoginEmail(value: String) {
        uiState = uiState.copy(loginForm = uiState.loginForm.copy(email = value), errorMessage = null)
    }

    fun updateLoginPassword(value: String) {
        uiState = uiState.copy(loginForm = uiState.loginForm.copy(password = value), errorMessage = null)
    }

    fun submitLogin() {
        val result = authRepository.login(uiState.loginForm)
        result.fold(
            onSuccess = { user ->
                uiState = uiState.copy(
                    currentUser = user,
                    loginForm = com.example.mykotlinapplication.feature.auth.domain.LoginFormState(),
                    errorMessage = null,
                    infoMessage = "Welcome back, ${user.fullName}!",
                )
            },
            onFailure = { error ->
                uiState = uiState.copy(errorMessage = error.message)
            },
        )
    }

    fun signOut() {
        authRepository.signOut()
        uiState = uiState.copy(
            currentUser = null,
            offers = emptyList(),
            errorMessage = null,
            infoMessage = "Create an account to unlock flight search.",
        )
    }

    fun updateOriginQuery(value: String) {
        uiState = uiState.copy(
            searchForm = uiState.searchForm.copy(
                originQuery = value,
                selectedOrigin = uiState.searchForm.selectedOrigin?.takeIf { it.displayLabel == value },
            ),
            errorMessage = null,
        )
        fetchSuggestions(SuggestionField.ORIGIN, value)
    }

    fun updateDestinationQuery(value: String) {
        uiState = uiState.copy(
            searchForm = uiState.searchForm.copy(
                destinationQuery = value,
                selectedDestination = uiState.searchForm.selectedDestination?.takeIf { it.displayLabel == value },
            ),
            errorMessage = null,
        )
        fetchSuggestions(SuggestionField.DESTINATION, value)
    }

    fun selectOrigin(option: AirportOption) {
        uiState = uiState.copy(
            searchForm = uiState.searchForm.copy(
                originQuery = option.displayLabel,
                selectedOrigin = option,
                originSuggestions = emptyList(),
                loadingSuggestionsFor = null,
            ),
            errorMessage = null,
        )
    }

    fun selectDestination(option: AirportOption) {
        uiState = uiState.copy(
            searchForm = uiState.searchForm.copy(
                destinationQuery = option.displayLabel,
                selectedDestination = option,
                destinationSuggestions = emptyList(),
                loadingSuggestionsFor = null,
            ),
            errorMessage = null,
        )
    }

    fun updateDepartDate(value: String) {
        uiState = uiState.copy(searchForm = uiState.searchForm.copy(departDate = value), errorMessage = null)
    }

    fun updateReturnDate(value: String) {
        uiState = uiState.copy(searchForm = uiState.searchForm.copy(returnDate = value), errorMessage = null)
    }

    fun updateAdults(value: String) {
        uiState = uiState.copy(searchForm = uiState.searchForm.copy(adults = value), errorMessage = null)
    }

    fun updateTripType(value: TripType) {
        uiState = uiState.copy(searchForm = uiState.searchForm.copy(tripType = value), errorMessage = null)
    }

    fun updateCabinClass(value: CabinClass) {
        uiState = uiState.copy(searchForm = uiState.searchForm.copy(cabinClass = value), errorMessage = null)
    }

    fun searchFlights() {
        val form = uiState.searchForm
        val adults = form.adults.toIntOrNull()

        when {
            uiState.currentUser == null -> {
                uiState = uiState.copy(errorMessage = "Create an account before searching.")
                return
            }

            form.originQuery.isBlank() || form.destinationQuery.isBlank() -> {
                uiState = uiState.copy(errorMessage = "Choose both origin and destination.")
                return
            }

            form.selectedOrigin == null -> {
                uiState = uiState.copy(errorMessage = "Select an origin from the suggestions list.")
                return
            }

            form.selectedDestination == null -> {
                uiState = uiState.copy(errorMessage = "Select a destination from the suggestions list.")
                return
            }

            form.departDate.length != 10 -> {
                uiState = uiState.copy(errorMessage = "Enter departure date as YYYY-MM-DD.")
                return
            }

            form.tripType == TripType.ROUND_TRIP && form.returnDate.length != 10 -> {
                uiState = uiState.copy(errorMessage = "Enter return date as YYYY-MM-DD.")
                return
            }

            adults == null || adults !in 1..9 -> {
                uiState = uiState.copy(errorMessage = "Adults must be between 1 and 9.")
                return
            }
        }

        uiState = uiState.copy(isSearching = true, errorMessage = null, offers = emptyList())

        scope.launch {
            runCatching {
                skyScrapperApi.searchFlights(
                    FlightSearchRequest(
                        originQuery = form.originQuery,
                        destinationQuery = form.destinationQuery,
                        selectedOrigin = form.selectedOrigin,
                        selectedDestination = form.selectedDestination,
                        departDate = form.departDate,
                        returnDate = form.returnDate.takeIf { form.tripType == TripType.ROUND_TRIP },
                        adults = adults,
                        cabinClass = form.cabinClass,
                    )
                )
            }.fold(
                onSuccess = { offers ->
                    uiState = uiState.copy(
                        isSearching = false,
                        offers = offers,
                        errorMessage = if (offers.isEmpty()) "No flights matched that route and date selection." else null,
                        infoMessage = if (offers.isEmpty()) uiState.infoMessage else "Showing ${offers.size} itinerary options.",
                    )
                },
                onFailure = { error ->
                    uiState = uiState.copy(
                        isSearching = false,
                        offers = emptyList(),
                        errorMessage = error.message ?: "Search failed. Check your key and route selection.",
                    )
                },
            )
        }
    }

    private fun fetchSuggestions(field: SuggestionField, query: String) {
        // Cancel previous pending request for this field
        when (field) {
            SuggestionField.ORIGIN -> { originSuggestionJob?.cancel() }
            SuggestionField.DESTINATION -> { destinationSuggestionJob?.cancel() }
        }

        val trimmed = query.trim()

        if (trimmed.length < 3 || !skyScrapperApi.isConfigured) {
            uiState = uiState.copy(
                searchForm = when (field) {
                    SuggestionField.ORIGIN -> uiState.searchForm.copy(
                        originSuggestions = emptyList(),
                        loadingSuggestionsFor = null,
                    )
                    SuggestionField.DESTINATION -> uiState.searchForm.copy(
                        destinationSuggestions = emptyList(),
                        loadingSuggestionsFor = null,
                    )
                },
            )
            return
        }

        // Cache hit — no network call needed
        val cached = suggestionCache[trimmed.lowercase()]
        if (cached != null) {
            uiState = uiState.copy(
                searchForm = when (field) {
                    SuggestionField.ORIGIN -> uiState.searchForm.copy(
                        originSuggestions = cached,
                        loadingSuggestionsFor = null,
                    )
                    SuggestionField.DESTINATION -> uiState.searchForm.copy(
                        destinationSuggestions = cached,
                        loadingSuggestionsFor = null,
                    )
                },
            )
            return
        }

        uiState = uiState.copy(
            searchForm = uiState.searchForm.copy(loadingSuggestionsFor = field),
        )

        val job = scope.launch {
            delay(600) // debounce — wait for user to stop typing
            val result = runCatching { skyScrapperApi.searchAirports(trimmed) }
            val suggestions = result.getOrElse { emptyList() }.take(6)
            val fetchError = result.exceptionOrNull()?.message
            if (suggestions.isNotEmpty()) suggestionCache[trimmed.lowercase()] = suggestions
            uiState = uiState.copy(
                errorMessage = fetchError,
                searchForm = when (field) {
                    SuggestionField.ORIGIN -> uiState.searchForm.copy(
                        originSuggestions = suggestions,
                        loadingSuggestionsFor = null,
                    )
                    SuggestionField.DESTINATION -> uiState.searchForm.copy(
                        destinationSuggestions = suggestions,
                        loadingSuggestionsFor = null,
                    )
                },
            )
        }
        when (field) {
            SuggestionField.ORIGIN -> originSuggestionJob = job
            SuggestionField.DESTINATION -> destinationSuggestionJob = job
        }
    }
}
