package com.ceritain.app.presentation.consultation

import android.os.Bundle
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.ceritain.app.R
import com.ceritain.app.presentation.common.Stage2PageFragment
import com.ceritain.app.presentation.common.Stage2UiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BookingFragment : Stage2PageFragment(R.layout.fragment_booking) {
    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        line("LANGKAH 1 DARI 3", 12f, true, R.color.primary)
        space()
        viewLifecycleOwner.lifecycleScope.launch {
            val id = arguments?.getString("doctorId") ?: Stage2UiState.booking.doctorId
            val doctor = Stage2UiState.consultation.getDoctorById(id).first()
            if (doctor == null) {
                card("Psikolog tidak ditemukan")
                return@launch
            }
            Stage2UiState.booking = Stage2UiState.booking.copy(doctorId = doctor.id)
            card(doctor.name, doctor.title, "Rp " + doctor.price + " / sesi")
            line("Metode konsultasi", 16f, true); space()
            choices(listOf("Chat Interaktif", "Video Call"), Stage2UiState.booking.method) {
                Stage2UiState.booking = Stage2UiState.booking.copy(method = it)
            }
            line("Pilih tanggal", 16f, true); space()
            val dates = doctor.availableDates.take(3)
            if (dates.isNotEmpty()) {
                choices(dates, Stage2UiState.booking.date.ifBlank { dates.first() }) {
                    Stage2UiState.booking = Stage2UiState.booking.copy(date = it)
                }
                if (Stage2UiState.booking.date.isBlank()) Stage2UiState.booking =
                    Stage2UiState.booking.copy(date = dates.first())
            }
            line("Pilih jam", 16f, true); space()
            val slots = doctor.availableTimeSlots.take(3)
            if (slots.isNotEmpty()) {
                choices(slots, Stage2UiState.booking.timeSlot.ifBlank { slots.first() }) {
                    Stage2UiState.booking = Stage2UiState.booking.copy(timeSlot = it)
                }
                if (Stage2UiState.booking.timeSlot.isBlank()) Stage2UiState.booking =
                    Stage2UiState.booking.copy(timeSlot = slots.first())
            }
            card("Ringkasan", "Biaya sesi Rp " + doctor.price)
            button("Lanjut ke pembayaran") {
                if (Stage2UiState.booking.date.isBlank() || Stage2UiState.booking.timeSlot.isBlank()) {
                    notice("Jadwal belum tersedia")
                } else go(R.id.paymentFragment)
            }
        }
    }
}
