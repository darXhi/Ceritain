package com.ceritain.app.data.repository

import com.ceritain.app.core.network.NetworkResult
import com.ceritain.app.data.model.User
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    fun getUserProfile(): Flow<User?>
    suspend fun updateProfile(fullName: String, phoneNumber: String, email: String): NetworkResult<User>
    suspend fun changePassword(oldPassword: String, newPassword: String): NetworkResult<Boolean>
}
