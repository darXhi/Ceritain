package com.ceritain.app.data.model

import java.io.Serializable

data class Appointment(
    val id: String,
    val doctorId: String,
    val doctorName: String,
    val doctorPhotoUrl: String,
    val doctorSpecialty: String,
    val date: String,
    val timeSlot: String,
    val method: String,
    val doctorPrice: Long,
    val appFee: Long,
    val totalPrice: Long,
    val paymentStatus: String,
    val appointmentStatus: String,
    val createdAt: Long = System.currentTimeMillis()
) : Serializable
