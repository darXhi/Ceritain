package com.ceritain.app.data.repository

import com.ceritain.app.core.network.NetworkResult
import com.ceritain.app.data.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun login(username: String, password: String): NetworkResult<User>
    suspend fun register(fullName: String, username: String, phoneNumber: String, password: String): NetworkResult<Boolean>
    suspend fun logout(): Boolean
    fun getLoggedInUser(): Flow<User?>
}
