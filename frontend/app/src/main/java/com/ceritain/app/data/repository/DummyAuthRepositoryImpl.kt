package com.ceritain.app.data.repository

import com.ceritain.app.core.network.NetworkResult
import com.ceritain.app.core.preferences.UserPreferences
import com.ceritain.app.data.model.User
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DummyAuthRepositoryImpl(
    private val userPreferences: UserPreferences
) : AuthRepository {

    // Dummy registered users in memory for frontend simulation
    private val mockUsers = mutableListOf(
        User("usr_1", "Haidar Nabil", "haidar", "081234567890", "haidar@ceritain.com"),
        User("usr_2", "Siti Rahma", "sitirahma", "085678901234", "siti@ceritain.com")
    )

    override suspend fun login(username: String, password: String): NetworkResult<User> {
        delay(1000) // Simulate network delay
        val trimmedUsername = username.trim().lowercase()

        val user = mockUsers.find { it.username.lowercase() == trimmedUsername }
        return if (user != null || trimmedUsername == "haidar" || trimmedUsername == "user") {
            val loggedInUser = user ?: User("usr_1", "Haidar Nabil", trimmedUsername, "081234567890", "$trimmedUsername@ceritain.com")
            val dummyToken = "dummy_jwt_token_${System.currentTimeMillis()}"
            userPreferences.saveUserSession(
                token = dummyToken,
                userId = loggedInUser.id,
                fullName = loggedInUser.fullName,
                username = loggedInUser.username,
                phoneNumber = loggedInUser.phoneNumber,
                email = loggedInUser.email
            )
            NetworkResult.Success(loggedInUser)
        } else {
            NetworkResult.Error("Username atau password salah")
        }
    }

    override suspend fun register(
        fullName: String,
        username: String,
        phoneNumber: String,
        password: String
    ): NetworkResult<Boolean> {
        delay(1200)
        val trimmedUsername = username.trim().lowercase()
        if (mockUsers.any { it.username.lowercase() == trimmedUsername }) {
            return NetworkResult.Error("Username sudah digunakan, pilih username lain")
        }

        val newUser = User(
            id = "usr_${System.currentTimeMillis()}",
            fullName = fullName.trim(),
            username = trimmedUsername,
            phoneNumber = phoneNumber.trim(),
            email = "$trimmedUsername@ceritain.com"
        )
        mockUsers.add(newUser)
        return NetworkResult.Success(true)
    }

    override suspend fun logout(): Boolean {
        userPreferences.clearSession()
        return true
    }

    override fun getLoggedInUser(): Flow<User?> {
        return userPreferences.userId.map { id ->
            if (id != null) {
                User(
                    id = id,
                    fullName = "Haidar Nabil",
                    username = "haidar",
                    phoneNumber = "081234567890",
                    email = "haidar@ceritain.com"
                )
            } else null
        }
    }
}
