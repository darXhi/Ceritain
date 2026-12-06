package com.ceritain.app.data.repository

import com.ceritain.app.core.constants.AppConstants
import com.ceritain.app.data.model.Appointment
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DummyScheduleRepositoryImpl : ScheduleRepository {

    private val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    private val appointmentsFlow = MutableStateFlow(
        listOf(
            Appointment(
                id = "apt_101",
                doctorId = "doc_1",
                doctorName = "dr. Amanda Sp.KJ",
                doctorPhotoUrl = "https://images.unsplash.com/photo-1559839734-2b71ea197ec2?w=500",
                doctorSpecialty = "Spesialis Kedokteran Jiwa",
                date = todayStr,
                timeSlot = "19:00 - 20:00",
                method = AppConstants.METHOD_VIDEO_CALL,
                doctorPrice = 150000L,
                appFee = AppConstants.APP_FEE,
                totalPrice = 155000L,
                paymentStatus = AppConstants.PAYMENT_SUCCESS,
                appointmentStatus = AppConstants.STATUS_UPCOMING
            ),
            Appointment(
                id = "apt_102",
                doctorId = "doc_2",
                doctorName = "dr. Budi Santoso M.Psi",
                doctorPhotoUrl = "https://images.unsplash.com/photo-1622253692010-333f2da6031d?w=500",
                doctorSpecialty = "Psikolog Klinis Utama",
                date = "2026-12-08",
                timeSlot = "10:00 - 11:00",
                method = AppConstants.METHOD_VOICE_CALL,
                doctorPrice = 175000L,
                appFee = AppConstants.APP_FEE,
                totalPrice = 180000L,
                paymentStatus = AppConstants.PAYMENT_SUCCESS,
                appointmentStatus = AppConstants.STATUS_WAITING
            ),
            Appointment(
                id = "apt_103",
                doctorId = "doc_3",
                doctorName = "dr. Citra Lestari Sp.KJ",
                doctorPhotoUrl = "https://images.unsplash.com/photo-1594824813572-c866d925d30c?w=500",
                doctorSpecialty = "Psikiater & Konsultan Konseling",
                date = "2026-12-01",
                timeSlot = "15:00 - 16:00",
                method = AppConstants.METHOD_VIDEO_CALL,
                doctorPrice = 160000L,
                appFee = AppConstants.APP_FEE,
                totalPrice = 165000L,
                paymentStatus = AppConstants.PAYMENT_SUCCESS,
                appointmentStatus = AppConstants.STATUS_COMPLETED
            )
        )
    )

    override fun getAppointments(): Flow<List<Appointment>> {
        return appointmentsFlow
    }

    override fun getUpcomingAppointment(): Flow<Appointment?> {
        return appointmentsFlow.map { list ->
            list.filter { it.appointmentStatus == AppConstants.STATUS_UPCOMING || it.appointmentStatus == AppConstants.STATUS_WAITING }
                .minByOrNull { it.date + it.timeSlot }
        }
    }

    override fun getAppointmentById(id: String): Flow<Appointment?> {
        return appointmentsFlow.map { list -> list.find { it.id == id } }
    }

    override suspend fun addAppointment(appointment: Appointment) {
        val currentList = appointmentsFlow.value.toMutableList()
        currentList.add(0, appointment)
        appointmentsFlow.value = currentList
    }

    override suspend fun cancelAppointment(appointmentId: String): Boolean {
        val currentList = appointmentsFlow.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == appointmentId }
        if (index != -1) {
            val updated = currentList[index].copy(appointmentStatus = AppConstants.STATUS_CANCELLED)
            currentList[index] = updated
            appointmentsFlow.value = currentList
            return true
        }
        return false
    }
}
