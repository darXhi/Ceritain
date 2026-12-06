package com.ceritain.app.data.model

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: String,
    val type: String,
    var isRead: Boolean = false
)
