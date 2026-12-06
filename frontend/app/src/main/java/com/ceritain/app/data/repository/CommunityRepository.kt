package com.ceritain.app.data.repository

import com.ceritain.app.core.network.NetworkResult
import com.ceritain.app.data.model.Comment
import com.ceritain.app.data.model.Post
import kotlinx.coroutines.flow.Flow

interface CommunityRepository {
    fun getPosts(category: String? = null): Flow<List<Post>>
    fun getPostById(postId: String): Flow<Post?>
    fun getComments(postId: String): Flow<List<Comment>>
    suspend fun createPost(content: String, category: String, isAnonymous: Boolean): NetworkResult<Post>
    suspend fun toggleLike(postId: String): Boolean
    suspend fun addComment(postId: String, content: String, isAnonymous: Boolean): NetworkResult<Comment>
    suspend fun reportPost(postId: String, reason: String): NetworkResult<Boolean>
}
