package com.ceritain.app.presentation.schedule

import android.os.Bundle
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.ceritain.app.R
import com.ceritain.app.presentation.common.Stage2PageFragment
import com.ceritain.app.presentation.common.Stage2UiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AppointmentDetailFragment : Stage2PageFragment(R.layout.fragment_appointment_detail) {
    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        viewLifecycleOwner.lifecycleScope.launch {
            val id = arguments?.getString("appointmentId") ?: Stage2UiState.latestAppointmentId
            val appointment = if (id != null) Stage2UiState.schedule.getAppointmentById(id).first()
                else Stage2UiState.schedule.getUpcomingAppointment().first()
            if (appointment == null) {
                card("Janji tidak ditemukan", "Lihat Jadwal untuk memilih janji konsultasi.")
                button("Lihat Jadwal") { go(R.id.scheduleFragment) }
                return@launch
            }
            card("Konsultasi " + appointment.appointmentStatus,
                appointment.doctorName, appointment.doctorSpecialty)
            card("Waktu dan metode", appointment.date + " • " + appointment.timeSlot,
                appointment.method)
            card("Pembayaran", appointment.paymentStatus,
                "Total Rp " + appointment.totalPrice)
            button("Masuk ruang konsultasi") {
                go(R.id.consultationRoomFragment, "appointmentId", appointment.id)
            }
        }
    }
}
