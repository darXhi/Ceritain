package com.ceritain.app.presentation.common

import com.ceritain.app.data.repository.DummyCommunityRepositoryImpl
import com.ceritain.app.data.repository.DummyConsultationRepositoryImpl
import com.ceritain.app.data.repository.DummyNotificationRepositoryImpl
import com.ceritain.app.data.repository.DummyScheduleRepositoryImpl

/** In-memory dummy sources shared by Stage 2 screens. */
object Stage2UiState {
    val schedule = DummyScheduleRepositoryImpl()
    val consultation = DummyConsultationRepositoryImpl(schedule)
    val community = DummyCommunityRepositoryImpl()
    val notifications = DummyNotificationRepositoryImpl()
    var booking = BookingDraft()
    var latestAppointmentId: String? = null
    val chatMessages = mutableMapOf<String, MutableList<String>>()
    var profilePreview: ProfilePreview? = null
    var createAnonymous = false
}

data class BookingDraft(
    val doctorId: String = "doc_1",
    val date: String = "",
    val timeSlot: String = "",
    val method: String = "Chat Interaktif",
    val paymentMethod: String = "Transfer bank",
    val note: String = ""
)

data class ProfilePreview(val name: String, val phone: String, val email: String)
