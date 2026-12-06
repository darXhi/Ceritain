package com.ceritain.app.core.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateFormatter {
    private val localeID = Locale.Builder().setLanguage("id").setRegion("ID").build()

    fun getGreetingMessage(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 4..11 -> "Selamat Pagi"
            in 12..14 -> "Selamat Siang"
            in 15..18 -> "Selamat Sore"
            else -> "Selamat Malam"
        }
    }

    fun formatDate(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", localeID)
            val outputFormat = SimpleDateFormat("EEEE, d MMMM yyyy", localeID)
            val date = inputFormat.parse(dateString)
            if (date != null) outputFormat.format(date) else dateString
        } catch (e: Exception) {
            dateString
        }
    }

    fun formatTime(timeString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("HH:mm", localeID)
            val outputFormat = SimpleDateFormat("HH:mm WIB", localeID)
            val time = inputFormat.parse(timeString)
            if (time != null) outputFormat.format(time) else "$timeString WIB"
        } catch (e: Exception) {
            "$timeString WIB"
        }
    }

    fun isRoomOpen(appointmentDate: String, timeSlot: String): Pair<Boolean, String> {
        return try {
            val startTimeStr = timeSlot.split("-").firstOrNull()?.trim() ?: timeSlot
            val dateTimeStr = "$appointmentDate $startTimeStr"
            val format = SimpleDateFormat("yyyy-MM-dd HH:mm", localeID)
            val appointmentTime = format.parse(dateTimeStr)?.time ?: return Pair(false, "Format waktu tidak valid")
            val currentTime = System.currentTimeMillis()
            val timeDiffMinutes = (appointmentTime - currentTime) / (1000 * 60)

            if (timeDiffMinutes <= 30 && timeDiffMinutes >= -60) {
                Pair(true, "Ruangan telah dibuka. Silakan masuk.")
            } else if (timeDiffMinutes > 30) {
                Pair(false, "Ruangan dapat dimasuki 30 menit sebelum jadwal ($startTimeStr WIB).")
            } else {
                Pair(false, "Jadwal konsultasi telah berakhir.")
            }
        } catch (e: Exception) {
            Pair(false, "Ruangan dapat dimasuki 30 menit sebelum jadwal.")
        }
    }

    fun getRemainingTimeText(appointmentDate: String, timeSlot: String): String {
        val (isOpen, msg) = isRoomOpen(appointmentDate, timeSlot)
        return if (isOpen) "Konsultasi Siap Dimulai" else msg
    }
}
