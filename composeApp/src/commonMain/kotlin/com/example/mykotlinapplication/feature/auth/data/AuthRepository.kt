package com.example.mykotlinapplication.feature.auth.data

import com.russhwolf.settings.Settings
import com.example.mykotlinapplication.feature.auth.domain.LoginFormState
import com.example.mykotlinapplication.feature.auth.domain.RegisteredUser
import com.example.mykotlinapplication.feature.auth.domain.SignUpFormState
import com.example.mykotlinapplication.feature.flights.data.appJson
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class AuthRepository(
    private val settings: Settings = Settings(),
    private val json: Json = appJson,
) {
    fun currentUser(): RegisteredUser? {
        val savedUser = settings.getStringOrNull(USER_KEY) ?: return null
        return runCatching { json.decodeFromString<RegisteredUser>(savedUser) }.getOrNull()
    }

    fun signUp(form: SignUpFormState): Result<RegisteredUser> {
        val name = form.fullName.trim()
        val email = form.email.trim()
        val password = form.password.trim()

        val error = when {
            name.length < 2 -> "Enter your full name."
            "@" !in email || "." !in email.substringAfter("@", "") -> "Enter a valid email address."
            password.length < 6 -> "Password must be at least 6 characters."
            password != form.confirmPassword -> "Passwords do not match."
            else -> null
        }

        if (error != null) {
            return Result.failure(IllegalArgumentException(error))
        }

        val user = RegisteredUser(
            fullName = name,
            email = email,
            password = password,
        )
        settings.putString(USER_KEY, json.encodeToString(user))
        return Result.success(user)
    }

    fun signOut() {
        settings.remove(USER_KEY)
    }

    fun login(form: LoginFormState): Result<RegisteredUser> {
        val email = form.email.trim()
        val password = form.password

        val user = currentUser()
        return when {
            user == null -> Result.failure(IllegalArgumentException("No account found. Please sign up first."))
            !user.email.equals(email, ignoreCase = true) -> Result.failure(IllegalArgumentException("Email not found."))
            user.password != password -> Result.failure(IllegalArgumentException("Incorrect password."))
            else -> Result.success(user)
        }
    }

    private companion object {
        const val USER_KEY = "registered_user"
    }
}
