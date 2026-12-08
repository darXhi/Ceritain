package com.ceritain.app.presentation.consultation

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.ceritain.app.R
import com.ceritain.app.presentation.common.Stage2PageFragment
import com.ceritain.app.presentation.common.Stage2UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ConsultationFragment : Stage2PageFragment(R.layout.fragment_consultation) {
    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        val search = input("Cari psikiater, psikolog klinis, topik...")
        choices(listOf("Chat Interaktif", "Video Call"), Stage2UiState.booking.method) {
            Stage2UiState.booking = Stage2UiState.booking.copy(method = it)
        }
        var category = "Semua"
        var resultsStart = 0
        var renderJob: Job? = null
        fun render() {
            renderJob?.cancel()
            if (content.childCount > resultsStart) content.removeViews(resultsStart, content.childCount - resultsStart)
            renderJob = viewLifecycleOwner.lifecycleScope.launch {
                val doctors = Stage2UiState.consultation.getDoctors(search.text.toString(), category).first()
                if (doctors.isEmpty()) card("Tidak ada spesialis ditemukan", "Coba kata kunci atau kategori lain.")
                doctors.forEach { doctor ->
                    card(doctor.name, doctor.title,
                        "★ " + doctor.rating + " • " + doctor.experienceYears + " tahun pengalaman",
                        "Rp " + doctor.price + " / sesi") { go(R.id.doctorDetailFragment, "doctorId", doctor.id) }
                    button("Buat janji dengan " + doctor.name) {
                        Stage2UiState.booking = Stage2UiState.booking.copy(doctorId = doctor.id, date = "", timeSlot = "")
                        go(R.id.bookingFragment, "doctorId", doctor.id)
                    }
                }
            }
        }
        choices(listOf("Semua", "Kecemasan", "Depresi")) { category = it; render() }
        line("Temukan pendamping yang tepat", 18f, true)
        space()
        resultsStart = content.childCount
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = render()
            override fun afterTextChanged(s: Editable?) = Unit
        })
        render()
    }
}
