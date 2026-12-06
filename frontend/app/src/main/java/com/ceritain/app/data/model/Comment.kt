package com.ceritain.app.data.model

data class Comment(
    val id: String,
    val postId: String,
    val authorName: String,
    val authorAvatarUrl: String?,
    val isAnonymous: Boolean,
    val content: String,
    val timestamp: String
)
