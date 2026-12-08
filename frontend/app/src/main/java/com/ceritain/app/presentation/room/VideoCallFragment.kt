package com.ceritain.app.presentation.room

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import com.ceritain.app.R
import com.ceritain.app.presentation.common.Stage2PageFragment
import com.ceritain.app.presentation.common.Stage2UiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class VideoCallFragment : Stage2PageFragment(R.layout.fragment_video_call) {
    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        val id = arguments?.getString("appointmentId") ?: Stage2UiState.latestAppointmentId
        viewLifecycleOwner.lifecycleScope.launch {
            val appointment = if (id != null) Stage2UiState.schedule.getAppointmentById(id).first()
                else Stage2UiState.schedule.getUpcomingAppointment().first()
            card(appointment?.doctorName ?: "Psikolog", "Tampilan video • Simulasi UI")
            card("Video dokter", "NK", "Kamera Anda")
            var micOn = true
            lateinit var mic: TextView
            mic = button("Mikrofon aktif") {
                micOn = !micOn
                mic.text = if (micOn) "Mikrofon aktif" else "Mikrofon nonaktif"
            }
            var cameraOn = true
            lateinit var camera: TextView
            camera = button("Kamera aktif") {
                cameraOn = !cameraOn
                camera.text = if (cameraOn) "Kamera aktif" else "Kamera nonaktif"
            }
            button("Buka chat") {
                if (appointment != null) go(R.id.chatConsultationFragment, "appointmentId", appointment.id)
                else go(R.id.chatConsultationFragment)
            }
            button("Akhiri sesi") {
                if (appointment != null) go(R.id.appointmentDetailFragment, "appointmentId", appointment.id)
                else go(R.id.scheduleFragment)
            }
        }
    }
}
