package com.ceritain.app.data.repository

import com.ceritain.app.data.model.NotificationItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class DummyNotificationRepositoryImpl : NotificationRepository {

    private val notificationsFlow = MutableStateFlow(
        listOf(
            NotificationItem(
                id = "notif_1",
                title = "Pengingat Konsultasi",
                message = "Konsultasi Anda dengan dr. Amanda Sp.KJ akan dimulai dalam 30 menit. Persiapkan tempat yang tenang.",
                timestamp = "30 mnt yang lalu",
                type = "REMINDER",
                isRead = false
            ),
            NotificationItem(
                id = "notif_2",
                title = "Pembayaran Berhasil",
                message = "Pembayaran konsultasi sebesar Rp155.000 telah dikonfirmasi.",
                timestamp = "1 jam yang lalu",
                type = "PAYMENT",
                isRead = false
            ),
            NotificationItem(
                id = "notif_3",
                title = "Seseorang menyukai postingan Anda",
                message = "Postingan Anda di kategori Motivasi mendapatkan 5 suka baru.",
                timestamp = "2 jam yang lalu",
                type = "COMMUNITY",
                isRead = true
            ),
            NotificationItem(
                id = "notif_4",
                title = "Komentar Baru",
                message = "Siti Rahma mengomentari postingan Anda di komunitas.",
                timestamp = "5 jam yang lalu",
                type = "COMMUNITY",
                isRead = true
            ),
            NotificationItem(
                id = "notif_5",
                title = "Tips Kesehatan Mental Hari Ini",
                message = "Jangan lupa luangkan waktu 10 menit untuk melakukan latihan pernapasan dalam.",
                timestamp = "1 hari yang lalu",
                type = "TIP",
                isRead = true
            )
        )
    )

    override fun getNotifications(): Flow<List<NotificationItem>> = notificationsFlow

    override fun getUnreadCount(): Flow<Int> {
        return notificationsFlow.map { list -> list.count { !it.isRead } }
    }

    override suspend fun markAsRead(id: String) {
        val currentList = notificationsFlow.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == id }
        if (index != -1) {
            currentList[index] = currentList[index].copy(isRead = true)
            notificationsFlow.value = currentList
        }
    }

    override suspend fun markAllAsRead() {
        val updated = notificationsFlow.value.map { it.copy(isRead = true) }
        notificationsFlow.value = updated
    }
}
