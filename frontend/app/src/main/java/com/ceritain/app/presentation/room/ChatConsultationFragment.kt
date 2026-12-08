package com.ceritain.app.presentation.room

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.ceritain.app.R
import com.ceritain.app.presentation.common.Stage2PageFragment
import com.ceritain.app.presentation.common.Stage2UiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ChatConsultationFragment : Stage2PageFragment(R.layout.fragment_chat_consultation) {
    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        val id = arguments?.getString("appointmentId") ?: Stage2UiState.latestAppointmentId
        viewLifecycleOwner.lifecycleScope.launch {
            val appointment = if (id != null) Stage2UiState.schedule.getAppointmentById(id).first()
                else Stage2UiState.schedule.getUpcomingAppointment().first()
            card(appointment?.doctorName ?: "Psikolog", "Percakapan privat • Simulasi chat")
            line("Hari ini", 12f, tint = R.color.text_secondary)
            space()
            val messages = LinearLayout(requireContext()).apply { orientation = LinearLayout.VERTICAL }
            content.addView(messages)
            val key = appointment?.id ?: "preview"
            val sent = Stage2UiState.chatMessages.getOrPut(key) { mutableListOf() }
            fun render() {
                messages.removeAllViews()
                listOf(
                    "Psikolog: Halo, bagaimana perasaanmu hari ini?",
                    "Psikolog: Terima kasih sudah mau bercerita. Kita bisa membahasnya pelan-pelan."
                ).plus(sent.map { "Anda: " + it }).forEach {
                    val bubble = text(it)
                    bubble.setPadding(16, 14, 16, 14)
                    bubble.setBackgroundColor(color(R.color.surface))
                    messages.addView(bubble, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 12 })
                }
            }
            render()
            space()
            val input = input("Tulis pesanmu...")
            button("Kirim pesan") {
                val value = input.text.toString().trim()
                if (value.isBlank()) notice("Tulis pesan terlebih dahulu")
                else {
                    sent.add(value)
                    input.text.clear()
                    render()
                }
            }
            button("Kembali ke sesi") { findNavController().navigateUp() }
        }
    }
}
