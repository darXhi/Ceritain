package com.ceritain.app.data.repository

import com.ceritain.app.data.model.Appointment
import kotlinx.coroutines.flow.Flow

interface ScheduleRepository {
    fun getAppointments(): Flow<List<Appointment>>
    fun getUpcomingAppointment(): Flow<Appointment?>
    fun getAppointmentById(id: String): Flow<Appointment?>
    suspend fun addAppointment(appointment: Appointment)
    suspend fun cancelAppointment(appointmentId: String): Boolean
}
