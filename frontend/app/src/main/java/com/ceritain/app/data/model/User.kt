package com.ceritain.app.data.model

data class User(
    val id: String,
    val fullName: String,
    val username: String,
    val phoneNumber: String,
    val email: String,
    val avatarUrl: String? = null
)
