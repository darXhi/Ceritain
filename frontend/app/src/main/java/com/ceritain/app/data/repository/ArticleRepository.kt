package com.ceritain.app.data.repository

import com.ceritain.app.data.model.Article
import kotlinx.coroutines.flow.Flow

interface ArticleRepository {
    fun getArticles(): Flow<List<Article>>
    fun getArticleById(id: String): Flow<Article?>
}
