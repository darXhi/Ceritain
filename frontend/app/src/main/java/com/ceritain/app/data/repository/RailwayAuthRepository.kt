package com.ceritain.app.data.repository

import com.ceritain.app.core.network.NetworkResult
import com.ceritain.app.core.preferences.SecureTokenStore
import com.ceritain.app.core.preferences.UserPreferences
import com.ceritain.app.data.model.User
import com.ceritain.app.data.remote.BackendUserDto
import com.ceritain.app.data.remote.ErrorResponseDto
import com.ceritain.app.data.remote.LoginRequestDto
import com.ceritain.app.data.remote.RailwayApi
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import retrofit2.Response
import java.io.IOException

class RailwayAuthRepository(
    private val preferences: UserPreferences,
    private val tokens: SecureTokenStore
) : AuthRepository {
    private val api = RailwayApi.service

    override suspend fun login(username: String, password: String): NetworkResult<User> = withContext(Dispatchers.IO) {
        try {
            val response = api.login(LoginRequestDto(username.trim(), password))
            if (!response.isSuccessful) return@withContext NetworkResult.Error(errorMessage(response))

            val credentials = response.body()?.data?.tokens
            val access = credentials?.accessToken
            val refresh = credentials?.refreshToken
            if (access.isNullOrBlank() || refresh.isNullOrBlank()) {
                return@withContext NetworkResult.Error("Respons login tidak memuat token yang lengkap")
            }

            val profileResponse = api.getMe("Bearer $access")
            if (!profileResponse.isSuccessful) return@withContext NetworkResult.Error(errorMessage(profileResponse))
            val user = profileResponse.body()?.data?.toUser()
                ?: return@withContext NetworkResult.Error("Profil pengguna tidak tersedia dari API")
            if (!tokens.save(access, refresh)) {
                return@withContext NetworkResult.Error("Sesi tidak dapat disimpan secara aman")
            }
            preferences.saveBackendUser(user)
            NetworkResult.Success(user)
        } catch (_: IOException) {
            NetworkResult.Error("Tidak dapat terhubung ke server. Periksa koneksi internet.")
        } catch (_: Exception) {
            NetworkResult.Error("Login gagal. Coba lagi beberapa saat.")
        }
    }

    private fun BackendUserDto.toUser(): User? {
        if (id.isNullOrBlank() || name.isNullOrBlank() || email.isNullOrBlank()) return null
        return User(id, name, email, phone.orEmpty(), email, avatarUrl)
    }

    private fun errorMessage(response: Response<*>): String {
        val error = runCatching {
            response.errorBody()?.charStream()?.use { Gson().fromJson(it, ErrorResponseDto::class.java)?.error }
        }.getOrNull()
        return when (error?.code) {
            "INVALID_CREDENTIALS" -> "Email atau kata sandi salah"
            else -> error?.message?.takeIf { it.isNotBlank() } ?: "Server gagal memproses login (${response.code()})"
        }
    }

    override suspend fun register(fullName: String, username: String, phoneNumber: String, password: String): NetworkResult<Boolean> =
        NetworkResult.Error("Pendaftaran belum terhubung ke server")

    override suspend fun logout(): Boolean {
        tokens.clear()
        preferences.clearSession()
        return true
    }

    override fun getLoggedInUser(): Flow<User?> = preferences.backendUser
}
