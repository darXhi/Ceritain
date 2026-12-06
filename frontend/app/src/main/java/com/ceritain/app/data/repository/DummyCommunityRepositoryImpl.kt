package com.ceritain.app.data.repository

import com.ceritain.app.core.network.NetworkResult
import com.ceritain.app.data.model.Comment
import com.ceritain.app.data.model.Post
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class DummyCommunityRepositoryImpl : CommunityRepository {

    private val postsFlow = MutableStateFlow(
        listOf(
            Post(
                id = "post_1",
                userId = "usr_99",
                authorName = "Anonim",
                authorAvatarUrl = null,
                isAnonymous = true,
                category = "Curhat",
                content = "Beberapa hari ini rasanya cemas banget kalau mau tidur. Selalu kepikiran pekerjaan besok. Ada yang punya saran cara menenangkan pikiran sebelum tidur?",
                timestamp = "10 mnt yang lalu",
                likeCount = 14,
                isLiked = false,
                commentCount = 5
            ),
            Post(
                id = "post_2",
                userId = "usr_1",
                authorName = "Haidar Nabil",
                authorAvatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=200",
                isAnonymous = false,
                category = "Motivasi",
                content = "Ingat ya teman-teman, tidak apa-apa kalau hari ini berjalan tidak sempurna. Mengistirahatkan pikiran adalah bentuk keberanian, bukan kelemahan.",
                timestamp = "45 mnt yang lalu",
                likeCount = 32,
                isLiked = true,
                commentCount = 8
            ),
            Post(
                id = "post_3",
                userId = "usr_98",
                authorName = "Anonim",
                authorAvatarUrl = null,
                isAnonymous = true,
                category = "Pengalaman",
                content = "Akhirnya minggu ini memberanikan diri untuk pertama kali sesi konsultasi dengan psikolog di Ceritain. Ternyata lega banget bisa cerita tanpa di-judge.",
                timestamp = "2 jam yang lalu",
                likeCount = 45,
                isLiked = false,
                commentCount = 12
            ),
            Post(
                id = "post_4",
                userId = "usr_3",
                authorName = "Rina Melati",
                authorAvatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=200",
                isAnonymous = false,
                category = "Tips Kesehatan Mental",
                content = "Tips sederhana saat serangan panik (Panic Attack): Teknik 5-4-3-2-1. Lihat 5 benda, sentuh 4 hal, dengar 3 suara, cium 2 aroma, dan rasakan 1 rasa.",
                timestamp = "3 jam yang lalu",
                likeCount = 68,
                isLiked = true,
                commentCount = 15
            ),
            Post(
                id = "post_5",
                userId = "usr_97",
                authorName = "Anonim",
                authorAvatarUrl = null,
                isAnonymous = true,
                category = "Dukungan",
                content = "Buat siapa pun yang hari ini merasa berjuang sendirian: kamu tidak sendiri. Terima kasih sudah bertahan sampai hari ini!",
                timestamp = "5 jam yang lalu",
                likeCount = 89,
                isLiked = false,
                commentCount = 20
            ),
            Post(
                id = "post_6",
                userId = "usr_4",
                authorName = "Bagus Setiawan",
                authorAvatarUrl = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?w=200",
                isAnonymous = false,
                category = "Curhat",
                content = "Pernah merasa burnout padahal baru masuk hari Selasa? Bagaimana cara kalian menetapkan batas antara kerjaan dan kehidupan pribadi?",
                timestamp = "8 jam yang lalu",
                likeCount = 27,
                isLiked = false,
                commentCount = 9
            ),
            Post(
                id = "post_7",
                userId = "usr_96",
                authorName = "Anonim",
                authorAvatarUrl = null,
                isAnonymous = true,
                category = "Pengalaman",
                content = "Belajar bilang 'tidak' tanpa merasa bersalah adalah pencapaian terbesar kesehatan mental saya tahun ini.",
                timestamp = "12 jam yang lalu",
                likeCount = 54,
                isLiked = true,
                commentCount = 7
            ),
            Post(
                id = "post_8",
                userId = "usr_5",
                authorName = "Dian Sastro",
                authorAvatarUrl = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=200",
                isAnonymous = false,
                category = "Motivasi",
                content = "Kemajuan kecil tetaplah kemajuan. Bangun tidur tepat waktu dan minum air putih cukup hari ini sudah sebuah kemenangan!",
                timestamp = "1 hari yang lalu",
                likeCount = 41,
                isLiked = false,
                commentCount = 4
            ),
            Post(
                id = "post_9",
                userId = "usr_95",
                authorName = "Anonim",
                authorAvatarUrl = null,
                isAnonymous = true,
                category = "Tips Kesehatan Mental",
                content = "Menulis jurnal emosi setiap malam sebelum tidur membantu mengurangi beban pikiran berlebih (overthinking). Sangat merekomendasikan!",
                timestamp = "1 hari yang lalu",
                likeCount = 38,
                isLiked = false,
                commentCount = 6
            ),
            Post(
                id = "post_10",
                userId = "usr_6",
                authorName = "Fikri Maulana",
                authorAvatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=200",
                isAnonymous = false,
                category = "Dukungan",
                content = "Semoga hari kalian menyenangkan dan penuh dengan ketenangan pikiran. Salam hangat untuk semuanya!",
                timestamp = "2 hari yang lalu",
                likeCount = 22,
                isLiked = false,
                commentCount = 2
            )
        )
    )

    private val commentsMap = mutableMapOf<String, MutableList<Comment>>(
        "post_1" to mutableListOf(
            Comment("c_1", "post_1", "Siti Rahma", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=200", false, "Coba minum teh chamomile dan kurangi screen time 30 menit sebelum tidur.", "8 mnt yang lalu"),
            Comment("c_2", "post_1", "Anonim", null, true, "Sama banget kak, biasanya aku latihan pernapasan 4-7-8 cukup membantu.", "5 mnt yang lalu")
        )
    )

    override fun getPosts(category: String?): Flow<List<Post>> {
        return postsFlow.map { list ->
            if (category.isNullOrEmpty() || category == "Semua") list
            else list.filter { it.category.equals(category, ignoreCase = true) }
        }
    }

    override fun getPostById(postId: String): Flow<Post?> {
        return postsFlow.map { list -> list.find { it.id == postId } }
    }

    override fun getComments(postId: String): Flow<List<Comment>> {
        return MutableStateFlow(commentsMap[postId] ?: emptyList())
    }

    override suspend fun createPost(
        content: String,
        category: String,
        isAnonymous: Boolean
    ): NetworkResult<Post> {
        delay(800)
        val newPost = Post(
            id = "post_${System.currentTimeMillis()}",
            userId = if (isAnonymous) "usr_anon" else "usr_1",
            authorName = if (isAnonymous) "Anonim" else "Haidar Nabil",
            authorAvatarUrl = if (isAnonymous) null else "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=200",
            isAnonymous = isAnonymous,
            category = category,
            content = content,
            timestamp = "Baru saja",
            likeCount = 0,
            isLiked = false,
            commentCount = 0
        )

        val currentList = postsFlow.value.toMutableList()
        currentList.add(0, newPost)
        postsFlow.value = currentList
        return NetworkResult.Success(newPost)
    }

    override suspend fun toggleLike(postId: String): Boolean {
        val currentList = postsFlow.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == postId }
        if (index != -1) {
            val post = currentList[index]
            val newIsLiked = !post.isLiked
            val newLikeCount = if (newIsLiked) post.likeCount + 1 else post.likeCount - 1
            currentList[index] = post.copy(isLiked = newIsLiked, likeCount = newLikeCount)
            postsFlow.value = currentList
            return true
        }
        return false
    }

    override suspend fun addComment(
        postId: String,
        content: String,
        isAnonymous: Boolean
    ): NetworkResult<Comment> {
        delay(500)
        val newComment = Comment(
            id = "c_${System.currentTimeMillis()}",
            postId = postId,
            authorName = if (isAnonymous) "Anonim" else "Haidar Nabil",
            authorAvatarUrl = if (isAnonymous) null else "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=200",
            isAnonymous = isAnonymous,
            content = content,
            timestamp = "Baru saja"
        )

        val commentList = commentsMap.getOrPut(postId) { mutableListOf() }
        commentList.add(newComment)

        // Update post comment count
        val currentPosts = postsFlow.value.toMutableList()
        val postIndex = currentPosts.indexOfFirst { it.id == postId }
        if (postIndex != -1) {
            val post = currentPosts[postIndex]
            currentPosts[postIndex] = post.copy(commentCount = post.commentCount + 1)
            postsFlow.value = currentPosts
        }

        return NetworkResult.Success(newComment)
    }

    override suspend fun reportPost(postId: String, reason: String): NetworkResult<Boolean> {
        delay(600)
        return NetworkResult.Success(true)
    }
}
