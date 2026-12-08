package com.ceritain.app.presentation.room

import android.os.Bundle
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.ceritain.app.R
import com.ceritain.app.presentation.common.Stage2PageFragment
import com.ceritain.app.presentation.common.Stage2UiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ConsultationRoomFragment : Stage2PageFragment(R.layout.fragment_consultation_room) {
    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        viewLifecycleOwner.lifecycleScope.launch {
            val id = arguments?.getString("appointmentId") ?: Stage2UiState.latestAppointmentId
            val appointment = if (id != null) Stage2UiState.schedule.getAppointmentById(id).first()
                else Stage2UiState.schedule.getUpcomingAppointment().first()
            if (appointment == null) {
                card("Belum ada sesi konsultasi", "Pilih janji dari halaman Jadwal.")
                return@launch
            }
            card(appointment.doctorName, appointment.doctorSpecialty,
                appointment.date + " • " + appointment.timeSlot)
            card("Ruang aman", "Pilih cara berkomunikasi yang nyaman untukmu.")
            button("Mulai chat") { go(R.id.chatConsultationFragment, "appointmentId", appointment.id) }
            button("Buka tampilan video") { go(R.id.videoCallFragment, "appointmentId", appointment.id) }
        }
    }
}
