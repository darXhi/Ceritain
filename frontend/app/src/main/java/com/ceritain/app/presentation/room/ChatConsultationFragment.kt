package com.ceritain.app.presentation.room

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.view.Gravity
import androidx.appcompat.widget.AppCompatEditText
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
            line(appointment?.doctorName ?: "Psikolog", 18f, true, R.color.text_heading)
            line("Online • Percakapan privat", 12f, tint = R.color.primary)
            space()
            button("Video call") {
                if (!findNavController().popBackStack(R.id.videoCallFragment, false)) {
                    if (appointment != null) go(R.id.videoCallFragment, "appointmentId", appointment.id)
                    else go(R.id.videoCallFragment)
                }
            }
            line("Hari ini • 10.00", 12f, tint = R.color.text_secondary)
            space()
            val messages = LinearLayout(requireContext()).apply { orientation = LinearLayout.VERTICAL }
            content.addView(messages)
            val key = appointment?.id ?: "preview"
            val sent = Stage2UiState.chatMessages.getOrPut(key) { mutableListOf() }
            fun render() {
                messages.removeAllViews()
                val conversation = listOf(
                    false to "Halo, bagaimana perasaanmu hari ini?",
                    true to "Akhir-akhir ini aku sering merasa cemas, Dok.",
                    false to "Terima kasih sudah mau bercerita. Kita bisa membahasnya pelan-pelan."
                ).plus(sent.map { true to it })
                conversation.forEach { (mine, value) ->
                    val row = LinearLayout(requireContext()).apply {
                        gravity = if (mine) Gravity.END else Gravity.START
                    }
                    val bubble = text(value, 14f, tint = if (mine) R.color.on_action else R.color.text_primary)
                    bubble.maxWidth = dp(270)
                    bubble.setPadding(dp(14), dp(14), dp(14), dp(14))
                    bubble.background = rounded(if (mine) R.color.primary else R.color.surface)
                    row.addView(bubble)
                    messages.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) })
                }
            }
            render()
            val bottom = footer ?: content
            fun renderFooter() {
                bottom.removeAllViews()
                if (sent.isEmpty()) {
                    bottom.addView(text("Contoh balasan", 12f, true, R.color.primary))
                    val row = LinearLayout(requireContext()).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                    }
                    val entry = AppCompatEditText(requireContext()).apply {
                        hint = "Aku ingin cerita lebih lanjut."
                        textSize = 13f
                        setSingleLine(true)
                        setTextColor(color(R.color.text_primary))
                        setHintTextColor(color(R.color.text_secondary))
                        background = rounded(R.color.surface)
                        setPadding(dp(12), dp(9), dp(12), dp(9))
                    }
                    row.addView(entry, LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginEnd = dp(8) })
                    row.addView(actionView("Kirim", {
                        val value = entry.text.toString().trim().ifEmpty { "Aku ingin cerita lebih lanjut." }
                        sent.add(value)
                        render()
                        renderFooter()
                    }))
                    bottom.addView(row)
                } else {
                    bottom.addView(text("Terkirim", 11f, tint = R.color.primary))
                    button("Kembali ke sesi", bottom) { findNavController().navigateUp() }
                }
            }
            renderFooter()
        }
    }
}
