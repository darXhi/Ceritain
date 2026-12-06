package com.ceritain.app.data.model

import java.io.Serializable

data class Doctor(
    val id: String,
    val name: String,
    val title: String,
    val category: String,
    val experienceYears: Int,
    val rating: Double,
    val reviewCount: Int,
    val price: Long,
    val photoUrl: String,
    val bio: String,
    val education: List<String>,
    val certifications: List<String>,
    val languages: List<String>,
    val availableDates: List<String>,
    val availableTimeSlots: List<String>,
    val isAvailable: Boolean = true
) : Serializable
