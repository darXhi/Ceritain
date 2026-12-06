package com.ceritain.app.data.repository

import com.ceritain.app.core.network.NetworkResult
import com.ceritain.app.data.model.Appointment
import com.ceritain.app.data.model.Doctor
import kotlinx.coroutines.flow.Flow

interface ConsultationRepository {
    fun getDoctors(query: String? = null, category: String? = null): Flow<List<Doctor>>
    fun getDoctorById(doctorId: String): Flow<Doctor?>
    suspend fun bookAppointment(
        doctorId: String,
        date: String,
        timeSlot: String,
        method: String,
        paymentMethod: String
    ): NetworkResult<Appointment>
}
