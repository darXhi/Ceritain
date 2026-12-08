package com.ceritain.app.presentation.community

import android.os.Bundle
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.ceritain.app.R
import com.ceritain.app.presentation.common.Stage2PageFragment
import com.ceritain.app.presentation.common.Stage2UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class CommunityFragment : Stage2PageFragment(R.layout.fragment_community) {
    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        card("Ruang Aman & Bebas Penghakiman",
            "Saling mendengar dengan empati dan rasa hormat. Curahan hatimu selalu dihargai dan dijaga kerahasiaannya.")
        card("Apa yang ingin kamu ceritakan hari ini?", "Bagikan cerita atau dukunganmu.") {
            go(R.id.createPostFragment)
        }
        var category = "Semua"
        var start = 0
        var job: Job? = null
        fun render() {
            job?.cancel()
            if (content.childCount > start) content.removeViews(start, content.childCount - start)
            job = viewLifecycleOwner.lifecycleScope.launch {
                val posts = Stage2UiState.community.getPosts(category).first()
                if (posts.isEmpty()) card("Belum ada cerita", "Jadilah yang pertama berbagi.")
                posts.forEach { post ->
                    card(post.authorName + " • " + post.timestamp, post.category, post.content,
                        "♡ " + post.likeCount + "     " + post.commentCount + " komentar") {
                        go(R.id.postDetailFragment, "postId", post.id)
                    }
                    button(if (post.isLiked) "♥ Disukai" else "♡ Suka") {
                        viewLifecycleOwner.lifecycleScope.launch {
                            Stage2UiState.community.toggleLike(post.id)
                            render()
                        }
                    }
                }
            }
        }
        choices(listOf("Semua", "Curhat", "Motivasi", "Dukungan")) { category = it; render() }
        start = content.childCount
        render()
    }
}
