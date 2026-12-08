package com.ceritain.app.presentation.room

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.view.Gravity
import androidx.lifecycle.lifecycleScope
import com.ceritain.app.R
import com.ceritain.app.presentation.common.Stage2PageFragment
import com.ceritain.app.presentation.common.Stage2UiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.navigation.fragment.findNavController

class VideoCallFragment : Stage2PageFragment(R.layout.fragment_video_call) {
    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        val id = arguments?.getString("appointmentId") ?: Stage2UiState.latestAppointmentId
        viewLifecycleOwner.lifecycleScope.launch {
            val appointment = if (id != null) Stage2UiState.schedule.getAppointmentById(id).first()
                else Stage2UiState.schedule.getUpcomingAppointment().first()
            line(appointment?.doctorName ?: "Psikolog", 18f, true, R.color.text_heading)
            line("Sesi video • 12:34", 12f, tint = R.color.primary)
            space()
            val panel = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                background = rounded(R.color.video_surface)
                setPadding(dp(16), dp(16), dp(16), dp(16))
            }
            panel.addView(text("Video dokter", 14f, true, R.color.on_banner))
            val stage = FrameLayout(requireContext()).apply {
                background = rounded(R.color.video_stage)
            }
            stage.addView(text("NK", 56f, true, R.color.video_ink).apply { gravity = Gravity.CENTER },
                FrameLayout.LayoutParams(-1, -1))
            panel.addView(stage, LinearLayout.LayoutParams(-1, dp(350)).apply { topMargin = dp(12) })
            val self = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            self.addView(text("Kamera Anda", 12f, true, R.color.on_banner),
                LinearLayout.LayoutParams(0, -2, 1f))
            val thumbnail = text("Anda", 12f, tint = R.color.video_ink).apply {
                gravity = Gravity.CENTER
                background = rounded(R.color.video_stage)
            }
            self.addView(thumbnail, LinearLayout.LayoutParams(dp(76), dp(94)))
            panel.addView(self, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
            content.addView(panel)
            val bottom = footer ?: content
            val controls = LinearLayout(requireContext()).apply { orientation = LinearLayout.HORIZONTAL }
            var micOn = true
            lateinit var mic: TextView
            mic = actionView("Mikrofon", {
                micOn = !micOn
                mic.text = if (micOn) "Mikrofon" else "Mikrofon mati"
            })
            controls.addView(mic, LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = dp(6) })
            var cameraOn = true
            lateinit var camera: TextView
            camera = actionView("Kamera", {
                cameraOn = !cameraOn
                camera.text = if (cameraOn) "Kamera" else "Kamera mati"
            })
            controls.addView(camera, LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = dp(6) })
            controls.addView(actionView("Buka chat", {
                if (appointment != null) go(R.id.chatConsultationFragment, "appointmentId", appointment.id)
                else go(R.id.chatConsultationFragment)
            }), LinearLayout.LayoutParams(0, -2, 1f))
            bottom.addView(controls, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
            button("Akhiri sesi", bottom) {
                val nav = findNavController()
                if (!nav.popBackStack(R.id.appointmentDetailFragment, false)) {
                    nav.navigate(R.id.scheduleFragment)
                    if (appointment != null) go(R.id.appointmentDetailFragment, "appointmentId", appointment.id)
                }
            }
        }
    }
}
