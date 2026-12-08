package com.ceritain.app.presentation.community

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.ImageView
import com.google.android.material.imageview.ShapeableImageView
import com.google.android.material.shape.RelativeCornerSize
import androidx.appcompat.widget.SwitchCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.ceritain.app.R
import com.ceritain.app.data.model.Post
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
            .background = rounded(R.color.emergency_surface)
        val create = card()
        create.addView(text("🌸   Bagikan ceritamu hari ini...", 14f, tint = R.color.text_secondary).apply {
            background = rounded(R.color.mood_background)
            setPadding(dp(12), dp(13), dp(12), dp(13))
            setOnClickListener { go(R.id.createPostFragment) }
        })
        val tools = LinearLayout(requireContext()).apply { orientation = LinearLayout.HORIZONTAL; gravity = android.view.Gravity.CENTER_VERTICAL }
        val anonymous = SwitchCompat(requireContext()).apply {
            text = "Posting Anonim"
            textSize = 12f
            isChecked = Stage2UiState.createAnonymous
            setTextColor(color(R.color.text_primary))
            setOnCheckedChangeListener { _, checked -> Stage2UiState.createAnonymous = checked }
        }
        tools.addView(anonymous, LinearLayout.LayoutParams(0, -2, 1f))
        tools.addView(actionView("Tulis Cerita", { go(R.id.createPostFragment) }))
        create.addView(tools, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
        var category = "Semua"
        var start = 0
        var job: Job? = null
        fun render() {
            job?.cancel()
            if (content.childCount > start) content.removeViews(start, content.childCount - start)
            job = viewLifecycleOwner.lifecycleScope.launch {
                val posts = Stage2UiState.community.getPosts(category).first()
                if (posts.isEmpty()) card("Belum ada cerita", "Jadilah yang pertama berbagi.")
                posts.forEach { post -> postCard(post, ::render) }
            }
        }
        choices(listOf("Semua Topik", "Curhat Anonim", "Motivasi", "Dukungan")) {
            category = when (it) { "Semua Topik" -> "Semua"; "Curhat Anonim" -> "Curhat"; else -> it }
            render()
        }
        start = content.childCount
        render()
    }

    private fun postCard(post: Post, refresh: () -> Unit) {
        val box = card()
        val heading = LinearLayout(requireContext()).apply { orientation = LinearLayout.HORIZONTAL }
        val avatar = ShapeableImageView(requireContext()).apply {
            background = rounded(R.color.secondary)
            scaleType = ImageView.ScaleType.CENTER_CROP
            shapeAppearanceModel = shapeAppearanceModel.toBuilder()
                .setAllCornerSizes(RelativeCornerSize(0.5f)).build()
            contentDescription = "Avatar " + post.authorName
        }
        heading.addView(avatar, LinearLayout.LayoutParams(dp(38), dp(38)).apply { marginEnd = dp(8) })
        if (post.isAnonymous) {
            avatar.setImageResource(android.R.drawable.ic_menu_help)
            avatar.setColorFilter(color(R.color.primary))
        } else {
            Glide.with(this).load(post.authorAvatarUrl).placeholder(R.drawable.profile_photo)
                .error(R.drawable.profile_photo).into(avatar)
        }
        val author = LinearLayout(requireContext()).apply { orientation = LinearLayout.VERTICAL }
        author.addView(text(post.authorName, 14f, true, R.color.text_heading))
        author.addView(text(post.timestamp, 11f, tint = R.color.text_secondary))
        heading.addView(author, LinearLayout.LayoutParams(0, -2, 1f))
        heading.addView(text(post.category, 11f, true, R.color.primary).apply {
            background = rounded(R.color.secondary)
            setPadding(dp(8), dp(4), dp(8), dp(4))
        })
        box.addView(heading)
        box.addView(text(post.content, 14f), LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(14); bottomMargin = dp(14)
        })
        val actions = LinearLayout(requireContext()).apply { orientation = LinearLayout.HORIZONTAL; gravity = android.view.Gravity.CENTER_VERTICAL }
        actions.addView(text((if (post.isLiked) "♥ " else "♡ ") + post.likeCount + " Peluk Virtual", 11f, true, R.color.primary).apply {
            background = rounded(R.color.secondary)
            setPadding(dp(8), dp(7), dp(8), dp(7))
            setOnClickListener {
                viewLifecycleOwner.lifecycleScope.launch {
                    Stage2UiState.community.toggleLike(post.id)
                    refresh()
                }
            }
        })
        actions.addView(text("▣ " + post.commentCount + " komentar", 11f, tint = R.color.text_secondary).apply {
            setPadding(dp(10), dp(7), dp(8), dp(7))
            setOnClickListener { go(R.id.postDetailFragment, "postId", post.id) }
        })
        box.addView(actions)
        box.setOnClickListener { go(R.id.postDetailFragment, "postId", post.id) }
    }
}
