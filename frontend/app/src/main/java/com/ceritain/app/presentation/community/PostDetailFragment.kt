package com.ceritain.app.presentation.community

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.ceritain.app.R
import com.ceritain.app.core.network.NetworkResult
import com.ceritain.app.presentation.common.Stage2PageFragment
import com.ceritain.app.presentation.common.Stage2UiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PostDetailFragment : Stage2PageFragment(R.layout.fragment_post_detail) {
    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        val id = arguments?.getString("postId")
        if (id == null) {
            card("Cerita tidak ditemukan", "Pilih cerita dari Komunitas.")
            return
        }
        val start = content.childCount
        fun render() {
            if (content.childCount > start) content.removeViews(start, content.childCount - start)
            viewLifecycleOwner.lifecycleScope.launch {
                val post = Stage2UiState.community.getPostById(id).first() ?: return@launch
                card(post.authorName + " • " + post.timestamp, post.category, post.content)
                button(if (post.isLiked) "♥ Disukai" else "♡ Suka") {
                    viewLifecycleOwner.lifecycleScope.launch {
                        Stage2UiState.community.toggleLike(id)
                        render()
                    }
                }
                button("Laporkan post") {
                    AlertDialog.Builder(requireContext())
                        .setTitle("Laporkan post")
                        .setItems(arrayOf("Spam", "Konten tidak pantas", "Lainnya")) { _, which ->
                            viewLifecycleOwner.lifecycleScope.launch {
                                Stage2UiState.community.reportPost(
                                    id, listOf("Spam", "Konten tidak pantas", "Lainnya")[which]
                                )
                                notice("Laporan terkirim (simulasi)")
                            }
                        }.show()
                }
                line("Komentar", 18f, true)
                space()
                Stage2UiState.community.getComments(id).first().forEach { comment ->
                    card(comment.authorName, comment.content, comment.timestamp)
                }
                val comment = input("Tulis komentar...")
                var anonymous = false
                choices(listOf("Nama saya", "Anonim")) { anonymous = it == "Anonim" }
                button("Kirim komentar") {
                    val message = comment.text.toString().trim()
                    if (message.isBlank()) {
                        comment.error = "Tulis komentar terlebih dahulu"
                    } else viewLifecycleOwner.lifecycleScope.launch {
                        when (val result = Stage2UiState.community.addComment(id, message, anonymous)) {
                            is NetworkResult.Success -> render()
                            is NetworkResult.Error -> notice(result.message)
                            else -> Unit
                        }
                    }
                }
            }
        }
        render()
    }
}
