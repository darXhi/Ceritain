package com.ceritain.app.data.remote

import com.google.gson.annotations.SerializedName

data class SessionResponseDto(@SerializedName("data") val data: SessionDataDto?)

data class SessionDataDto(
    @SerializedName("tokens") val tokens: TokensDto?,
    @SerializedName("user") val user: BackendUserDto?
)

data class TokensDto(
    @SerializedName("access_token") val accessToken: String?,
    @SerializedName("refresh_token") val refreshToken: String?
)

data class ProfileResponseDto(@SerializedName("data") val data: BackendUserDto?)

data class BackendUserDto(
    @SerializedName("id") val id: String?,
    @SerializedName("name") val name: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("phone") val phone: String?,
    @SerializedName("avatar_url") val avatarUrl: String?
)

data class ErrorResponseDto(@SerializedName("error") val error: ErrorBodyDto?)

data class ErrorBodyDto(
    @SerializedName("code") val code: String?,
    @SerializedName("message") val message: String?
)
