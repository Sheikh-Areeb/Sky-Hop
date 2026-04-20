package com.example.mykotlinapplication.feature.auth.domain

import kotlinx.serialization.Serializable

@Serializable
data class RegisteredUser(
    val fullName: String,
    val email: String,
    val password: String,
)

data class SignUpFormState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
)

data class LoginFormState(
    val email: String = "",
    val password: String = "",
)
