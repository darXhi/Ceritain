package com.ceritain.app.presentation.consultation

import android.os.Bundle
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.ceritain.app.R
import com.ceritain.app.presentation.common.Stage2PageFragment
import com.ceritain.app.presentation.common.Stage2UiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class DoctorDetailFragment : Stage2PageFragment(R.layout.fragment_doctor_detail) {
    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        viewLifecycleOwner.lifecycleScope.launch {
            val id = arguments?.getString("doctorId") ?: Stage2UiState.booking.doctorId
            val doctor = Stage2UiState.consultation.getDoctorById(id).first()
            if (doctor == null) {
                card("Psikolog tidak ditemukan", "Kembali ke daftar Konsultasi.")
                return@launch
            }
            card(doctor.name, doctor.title,
                "★ " + doctor.rating + " • " + doctor.reviewCount + " ulasan",
                doctor.experienceYears.toString() + " tahun pengalaman")
            card("Tentang", doctor.bio)
            card("Pendidikan", doctor.education.joinToString("\n"))
            card("Sertifikasi", doctor.certifications.joinToString("\n"))
            card("Bahasa", doctor.languages.joinToString(", "))
            button("Buat Janji • Rp " + doctor.price) {
                Stage2UiState.booking = Stage2UiState.booking.copy(doctorId = doctor.id, date = "", timeSlot = "")
                go(R.id.bookingFragment, "doctorId", doctor.id)
            }
        }
    }
}
