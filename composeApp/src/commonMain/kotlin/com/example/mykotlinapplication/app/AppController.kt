package com.example.mykotlinapplication.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.mykotlinapplication.feature.auth.data.AuthRepository
import com.example.mykotlinapplication.feature.auth.domain.LoginFormState
import com.example.mykotlinapplication.feature.auth.domain.SignUpFormState
import com.example.mykotlinapplication.feature.flights.data.FlightRepository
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
    private val flightRepository: FlightRepository = FlightRepository(),
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var originSuggestionJob: Job? = null
    private var destinationSuggestionJob: Job? = null

    var uiState by mutableStateOf(
        AppUiState(currentUser = authRepository.currentUser())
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
        authRepository.signUp(uiState.signUpForm).fold(
            onSuccess = { user ->
                uiState = uiState.copy(
                    currentUser = user,
                    signUpForm = SignUpFormState(),
                    errorMessage = null,
                    infoMessage = "Welcome, ${user.fullName}!",
                )
            },
            onFailure = { uiState = uiState.copy(errorMessage = it.message) },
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
        authRepository.login(uiState.loginForm).fold(
            onSuccess = { user ->
                uiState = uiState.copy(
                    currentUser = user,
                    loginForm = LoginFormState(),
                    errorMessage = null,
                    infoMessage = "Welcome back, ${user.fullName}!",
                )
            },
            onFailure = { uiState = uiState.copy(errorMessage = it.message) },
        )
    }

    fun signOut() {
        authRepository.signOut()
        uiState = AppUiState()
    }

    fun navigateBack() {
        uiState = uiState.copy(currentScreen = Screen.SEARCH, errorMessage = null)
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

    fun swapOriginDestination() {
        val form = uiState.searchForm
        uiState = uiState.copy(
            searchForm = form.copy(
                originQuery = form.destinationQuery,
                destinationQuery = form.originQuery,
                selectedOrigin = form.selectedDestination,
                selectedDestination = form.selectedOrigin,
                originSuggestions = emptyList(),
                destinationSuggestions = emptyList(),
            ),
        )
    }

    fun updateDepartDate(value: String) {
        uiState = uiState.copy(searchForm = uiState.searchForm.copy(departDate = autoFormatDate(value)), errorMessage = null)
    }

    fun updateReturnDate(value: String) {
        uiState = uiState.copy(searchForm = uiState.searchForm.copy(returnDate = autoFormatDate(value)), errorMessage = null)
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
            form.originQuery.isBlank() || form.destinationQuery.isBlank() ->
                return setError("Enter both origin and destination.")
            form.selectedOrigin == null ->
                return setError("Select an origin from the suggestions.")
            form.selectedDestination == null ->
                return setError("Select a destination from the suggestions.")
            form.departDate.length != 10 ->
                return setError("Enter departure date as YYYY-MM-DD.")
            form.tripType == TripType.ROUND_TRIP && form.returnDate.length != 10 ->
                return setError("Enter return date as YYYY-MM-DD.")
            adults == null || adults !in 1..9 ->
                return setError("Passengers must be between 1 and 9.")
        }

        uiState = uiState.copy(isSearching = true, errorMessage = null, offers = emptyList())

        scope.launch {
            delay(600)
            val offers = flightRepository.searchFlights(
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
            uiState = uiState.copy(
                isSearching = false,
                offers = offers,
                currentScreen = Screen.RESULTS,
                infoMessage = "${offers.size} itineraries found.",
            )
        }
    }

    private fun setError(message: String) {
        uiState = uiState.copy(errorMessage = message)
    }

    private fun fetchSuggestions(field: SuggestionField, query: String) {
        when (field) {
            SuggestionField.ORIGIN -> originSuggestionJob?.cancel()
            SuggestionField.DESTINATION -> destinationSuggestionJob?.cancel()
        }

        if (query.trim().length < 3) {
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

        uiState = uiState.copy(
            searchForm = uiState.searchForm.copy(loadingSuggestionsFor = field),
        )

        val job = scope.launch {
            delay(300)
            val suggestions = flightRepository.searchAirports(query)
            uiState = uiState.copy(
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

    // Auto-format a raw digit string into YYYY-MM-DD.
    // Dashes are stripped first so the user can type 8 digits and get formatting for free.
    private fun autoFormatDate(input: String): String {
        val digits = input.filter { it.isDigit() }.take(8)
        return buildString {
            digits.forEachIndexed { i, c ->
                if (i == 4 || i == 6) append('-')
                append(c)
            }
        }
    }
}
