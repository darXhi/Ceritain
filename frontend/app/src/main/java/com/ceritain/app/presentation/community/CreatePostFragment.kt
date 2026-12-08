package com.ceritain.app.presentation.community

import android.os.Bundle
import android.view.View
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.ceritain.app.R
import com.ceritain.app.core.network.NetworkResult
import com.ceritain.app.presentation.common.Stage2PageFragment
import com.ceritain.app.presentation.common.Stage2UiState
import kotlinx.coroutines.launch

class CreatePostFragment : Stage2PageFragment(R.layout.fragment_create_post) {
    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        line("Bagikan ceritamu di ruang yang aman")
        space()
        val message = input("Apa yang ingin kamu ceritakan?", multiline = true)
        line("Kategori", 16f, true)
        space()
        var category = "Curhat"
        choices(listOf("Curhat", "Motivasi", "Dukungan")) { category = it }
        var anonymous = Stage2UiState.createAnonymous
        choices(listOf("Nama saya", "Anonim"), if (anonymous) "Anonim" else "Nama saya") {
            anonymous = it == "Anonim"
            Stage2UiState.createAnonymous = anonymous
        }
        button("Publikasikan") {
            val value = message.text.toString().trim()
            if (value.isBlank()) {
                message.error = "Tulis ceritamu terlebih dahulu"
                return@button
            }
            viewLifecycleOwner.lifecycleScope.launch {
                when (val result = Stage2UiState.community.createPost(value, category, anonymous)) {
                    is NetworkResult.Success -> {
                        notice("Cerita berhasil ditambahkan")
                        findNavController().navigateUp()
                    }
                    is NetworkResult.Error -> notice(result.message)
                    else -> Unit
                }
            }
        }
    }
}
