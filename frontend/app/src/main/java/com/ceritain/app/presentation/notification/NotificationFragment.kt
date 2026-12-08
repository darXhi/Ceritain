package com.ceritain.app.presentation.notification

import android.os.Bundle
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.ceritain.app.R
import com.ceritain.app.presentation.common.Stage2PageFragment
import com.ceritain.app.presentation.common.Stage2UiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class NotificationFragment : Stage2PageFragment(R.layout.fragment_notification) {
    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        val start = content.childCount
        fun render() {
            if (content.childCount > start) content.removeViews(start, content.childCount - start)
            viewLifecycleOwner.lifecycleScope.launch {
                val items = Stage2UiState.notifications.getNotifications().first()
                if (items.isEmpty()) card("Belum ada notifikasi")
                else {
                    button("Tandai semua dibaca") {
                        viewLifecycleOwner.lifecycleScope.launch {
                            Stage2UiState.notifications.markAllAsRead()
                            render()
                        }
                    }
                    items.forEach { item ->
                        card((if (item.isRead) "" else "● ") + item.title, item.message, item.timestamp) {
                            viewLifecycleOwner.lifecycleScope.launch {
                                Stage2UiState.notifications.markAsRead(item.id)
                                render()
                            }
                        }
                    }
                }
            }
        }
        render()
    }
}
