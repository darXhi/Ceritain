package com.ceritain.app.data.model

import java.io.Serializable

data class Post(
    val id: String,
    val userId: String,
    val authorName: String,
    val authorAvatarUrl: String?,
    val isAnonymous: Boolean,
    val category: String,
    val content: String,
    val timestamp: String,
    var likeCount: Int,
    var isLiked: Boolean = false,
    var commentCount: Int = 0
) : Serializable
