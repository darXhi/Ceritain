package com.ceritain.app.data.repository

import com.ceritain.app.core.network.NetworkResult
import com.ceritain.app.core.preferences.UserPreferences
import com.ceritain.app.data.model.User
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DummyProfileRepositoryImpl(
    private val userPreferences: UserPreferences
) : ProfileRepository {

    override fun getUserProfile(): Flow<User?> {
        return userPreferences.fullName.map { name ->
            User(
                id = "usr_1",
                fullName = name ?: "Haidar Nabil",
                username = "haidar",
                phoneNumber = "081234567890",
                email = "haidar@ceritain.com"
            )
        }
    }

    override suspend fun updateProfile(
        fullName: String,
        phoneNumber: String,
        email: String
    ): NetworkResult<User> {
        delay(1000)
        userPreferences.updateProfile(fullName, phoneNumber, email)
        val updatedUser = User(
            id = "usr_1",
            fullName = fullName,
            username = "haidar",
            phoneNumber = phoneNumber,
            email = email
        )
        return NetworkResult.Success(updatedUser)
    }

    override suspend fun changePassword(
        oldPassword: String,
        newPassword: String
    ): NetworkResult<Boolean> {
        delay(1000)
        if (oldPassword.length < 6) {
            return NetworkResult.Error("Password lama tidak sesuai")
        }
        return NetworkResult.Success(true)
    }
}
