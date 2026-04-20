package com.example.mykotlinapplication.app

import com.example.mykotlinapplication.feature.auth.domain.LoginFormState
import com.example.mykotlinapplication.feature.auth.domain.RegisteredUser
import com.example.mykotlinapplication.feature.auth.domain.SignUpFormState
import com.example.mykotlinapplication.feature.flights.domain.FlightOffer
import com.example.mykotlinapplication.feature.flights.domain.SearchFormState

enum class Screen {
    SEARCH,
    RESULTS,
}

data class AppUiState(
    val currentUser: RegisteredUser? = null,
    val showLogin: Boolean = false,
    val signUpForm: SignUpFormState = SignUpFormState(),
    val loginForm: LoginFormState = LoginFormState(),
    val searchForm: SearchFormState = SearchFormState(),
    val offers: List<FlightOffer> = emptyList(),
    val isSearching: Boolean = false,
    val currentScreen: Screen = Screen.SEARCH,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
)
