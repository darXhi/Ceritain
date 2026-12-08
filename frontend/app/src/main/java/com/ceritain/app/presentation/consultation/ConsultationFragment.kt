package com.ceritain.app.presentation.consultation

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.ceritain.app.R
import com.ceritain.app.data.model.Doctor
import com.ceritain.app.presentation.common.Stage2PageFragment
import com.ceritain.app.presentation.common.Stage2UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ConsultationFragment : Stage2PageFragment(R.layout.fragment_consultation) {
    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        val search = view.findViewById<EditText>(R.id.consult_search)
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
                doctors.forEach(::doctorCard)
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
        view.findViewById<View>(R.id.consult_filter).setOnClickListener {
            category = if (category == "Semua") "Kecemasan" else "Semua"
            render()
        }
        render()
    }

    private fun doctorCard(doctor: Doctor) {
        val box = card()
        val top = LinearLayout(requireContext()).apply { orientation = LinearLayout.HORIZONTAL }
        val photo = ImageView(requireContext()).apply {
            background = rounded(R.color.secondary)
            clipToOutline = true
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = "Foto " + doctor.name
        }
        top.addView(photo, LinearLayout.LayoutParams(dp(62), dp(62)).apply { marginEnd = dp(12) })
        Glide.with(this).load(doctor.photoUrl).placeholder(R.drawable.doctor_nadia)
            .error(R.drawable.doctor_nadia).into(photo)
        val info = LinearLayout(requireContext()).apply { orientation = LinearLayout.VERTICAL }
        info.addView(text(doctor.name, 17f, true, R.color.text_heading))
        info.addView(text(doctor.title, 12f, tint = R.color.primary))
        info.addView(text(doctor.experienceYears.toString() + " tahun pengalaman", 12f))
        info.addView(text("★ " + doctor.rating + "  •  " +
            (if (doctor.isAvailable) "Online sekarang" else "Jadwalkan"), 12f, tint = R.color.primary))
        top.addView(info, LinearLayout.LayoutParams(0, -2, 1f))
        box.addView(top)
        val bottom = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            background = rounded(R.color.mood_background)
            setPadding(dp(8), dp(12), dp(8), dp(12))
        }
        val price = LinearLayout(requireContext()).apply { orientation = LinearLayout.VERTICAL }
        price.addView(text("Biaya sesi", 11f, tint = R.color.text_secondary))
        price.addView(text("Rp " + doctor.price, 14f, true, R.color.primary))
        bottom.addView(price, LinearLayout.LayoutParams(0, -2, 1f))
        bottom.addView(actionView("Profil", {
            go(R.id.doctorDetailFragment, "doctorId", doctor.id)
        }, false))
        bottom.addView(actionView("Konsultasi →", {
            Stage2UiState.booking = Stage2UiState.booking.copy(doctorId = doctor.id, date = "", timeSlot = "")
            go(R.id.bookingFragment, "doctorId", doctor.id)
        }), LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(7) })
        box.addView(bottom, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(14) })
    }
}
