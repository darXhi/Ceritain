package com.ceritain.app.core.constants

object AppConstants {
    const val APP_FEE = 5000L

    const val METHOD_VIDEO_CALL = "Video Call"
    const val METHOD_VOICE_CALL = "Voice Call"

    const val STATUS_UPCOMING = "Upcoming"
    const val STATUS_WAITING = "Waiting"
    const val STATUS_ONGOING = "Ongoing"
    const val STATUS_COMPLETED = "Completed"
    const val STATUS_CANCELLED = "Cancelled"

    const val PAYMENT_PENDING = "Pending"
    const val PAYMENT_SUCCESS = "Success"
    const val PAYMENT_FAILED = "Failed"

    val DOCTOR_CATEGORIES = listOf(
        "Semua",
        "Kecemasan",
        "Depresi",
        "Stres",
        "Trauma",
        "Relationship",
        "Burnout",
        "Gangguan Tidur"
    )

    val COMMUNITY_CATEGORIES = listOf(
        "Semua",
        "Curhat",
        "Motivasi",
        "Pengalaman",
        "Tips Kesehatan Mental",
        "Dukungan"
    )

    val EMERGENCY_CONTACTS = mapOf(
        "Layanan Sehat Jiwa (Kemenkes)" to "119",
        "Hotline Halo Kemkes" to "1500567"
    )
}
