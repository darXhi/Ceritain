package com.ceritain.app.data.model

import java.io.Serializable

data class Article(
    val id: String,
    val title: String,
    val category: String,
    val readTime: String,
    val imageUrl: String,
    val content: String,
    val author: String,
    val date: String
) : Serializable
