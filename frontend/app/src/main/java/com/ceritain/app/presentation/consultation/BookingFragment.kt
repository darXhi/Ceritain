package com.ceritain.app.presentation.consultation

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.ceritain.app.R
import com.ceritain.app.core.constants.AppConstants
import com.ceritain.app.presentation.common.Stage2PageFragment
import com.ceritain.app.presentation.common.Stage2UiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class BookingFragment : Stage2PageFragment(R.layout.fragment_booking) {
    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        viewLifecycleOwner.lifecycleScope.launch {
            val id = arguments?.getString("doctorId") ?: Stage2UiState.booking.doctorId
            val doctor = Stage2UiState.consultation.getDoctorById(id).first()
            if (doctor == null) {
                card("Psikolog tidak ditemukan")
                return@launch
            }
            Stage2UiState.booking = Stage2UiState.booking.copy(doctorId = doctor.id)
            val summary = card()
            val top = LinearLayout(requireContext()).apply { orientation = LinearLayout.HORIZONTAL }
            val photo = ImageView(requireContext()).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                background = rounded(R.color.secondary)
                clipToOutline = true
                contentDescription = "Foto " + doctor.name
            }
            top.addView(photo, LinearLayout.LayoutParams(dp(76), dp(76)).apply { marginEnd = dp(12) })
            Glide.with(this@BookingFragment).load(doctor.photoUrl)
                .placeholder(R.drawable.doctor_nadia).error(R.drawable.doctor_nadia).into(photo)
            val info = LinearLayout(requireContext()).apply { orientation = LinearLayout.VERTICAL }
            info.addView(text("● Psikiater Terverifikasi", 11f, true, R.color.primary))
            info.addView(text(doctor.name, 19f, true, R.color.text_heading))
            info.addView(text(doctor.title, 12f))
            info.addView(text("★ " + doctor.rating + "  •  Sesi Rahasia", 12f, tint = R.color.primary))
            top.addView(info, LinearLayout.LayoutParams(0, -2, 1f))
            summary.addView(top)
            summary.addView(text("FOKUS PENDAMPINGAN", 11f, true, R.color.text_secondary),
                LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(14) })
            summary.addView(text(doctor.category + "  •  " + doctor.experienceYears + " tahun pengalaman", 12f))

            line("Metode Konseling", 19f, true, R.color.text_heading); space()
            val video = card("Video Call Konseling", "Tatap muka daring yang privat bersama profesional.")
            val chat = card("Chat Interaktif", "Pendampingan lewat pesan, cocok untukmu yang lebih nyaman menulis.")
            fun selectMethod(value: String) {
                Stage2UiState.booking = Stage2UiState.booking.copy(method = value)
                video.background = rounded(if (value == "Video Call") R.color.secondary else R.color.surface)
                chat.background = rounded(if (value == "Chat Interaktif") R.color.secondary else R.color.surface)
            }
            video.setOnClickListener { selectMethod("Video Call") }
            chat.setOnClickListener { selectMethod("Chat Interaktif") }
            selectMethod(Stage2UiState.booking.method)
            line("Pilih tanggal", 16f, true); space()
            val dates = doctor.availableDates.filter { date ->
                runCatching { !LocalDate.parse(date).isBefore(LocalDate.now()) }.getOrDefault(false)
            }
            if (dates.isNotEmpty()) {
                val labels = dates.associateWith { date ->
                    LocalDate.parse(date).format(DateTimeFormatter.ofPattern("EEE d MMM", Locale("id", "ID")))
                }
                val selected = Stage2UiState.booking.date.takeIf { it in dates } ?: dates.first()
                choices(dates.map { labels.getValue(it) }, labels.getValue(selected)) { label ->
                    Stage2UiState.booking = Stage2UiState.booking.copy(date = dates.first { labels[it] == label })
                }
                Stage2UiState.booking = Stage2UiState.booking.copy(date = selected)
            } else {
                line("Belum ada tanggal tersedia", 13f, tint = R.color.text_secondary)
            }
            line("Waktu Tersedia", 19f, true, R.color.text_heading); space()
            val slots = doctor.availableTimeSlots
            if (slots.isNotEmpty()) {
                val cells = mutableListOf<TextView>()
                slots.chunked(3).forEach { group ->
                    val row = LinearLayout(requireContext()).apply { orientation = LinearLayout.HORIZONTAL }
                    group.forEach { slot ->
                        val cell = text(slot.substringBefore(" - "), 14f, true).apply {
                            gravity = android.view.Gravity.CENTER
                            minHeight = dp(56)
                            setOnClickListener {
                                Stage2UiState.booking = Stage2UiState.booking.copy(timeSlot = slot)
                                cells.forEach { item ->
                                    val active = item === this
                                    item.background = rounded(if (active) R.color.primary else R.color.surface)
                                    item.setTextColor(color(if (active) R.color.on_action else R.color.text_primary))
                                }
                            }
                        }
                        cells.add(cell)
                        row.addView(cell, LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = dp(7) })
                    }
                    content.addView(row)
                    space(8)
                }
                if (Stage2UiState.booking.timeSlot.isBlank()) Stage2UiState.booking =
                    Stage2UiState.booking.copy(timeSlot = slots.first())
                cells.forEachIndexed { index, cell ->
                    val active = slots[index] == Stage2UiState.booking.timeSlot
                    cell.background = rounded(if (active) R.color.primary else R.color.surface)
                    cell.setTextColor(color(if (active) R.color.on_action else R.color.text_primary))
                }
            }
            line("Apa yang Sedang Kamu Rasakan?", 18f, true, R.color.text_heading)
            line("Opsional • Dokter akan membaca catatan ini sebelum sesi dimulai.", 12f, tint = R.color.text_secondary)
            space(8)
            val note = input("Ceritakan secara singkat hal yang sedang membebani pikiranmu...", multiline = true)
            note.setText(Stage2UiState.booking.note)
            val bottom = footer ?: content
            bottom.addView(text("Total akhir  •  Rp " + (doctor.price + AppConstants.APP_FEE), 13f, true, R.color.primary))
            button("Lanjut ke pembayaran", bottom) {
                if (Stage2UiState.booking.date.isBlank() || Stage2UiState.booking.timeSlot.isBlank()) {
                    notice("Jadwal belum tersedia")
                } else {
                    Stage2UiState.booking = Stage2UiState.booking.copy(note = note.text.toString())
                    go(R.id.paymentFragment)
                }
            }
        }
    }
}
