package com.ceritain.app.presentation.schedule

import android.os.Bundle
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.ceritain.app.R
import com.ceritain.app.core.constants.AppConstants
import com.ceritain.app.presentation.common.Stage2PageFragment
import com.ceritain.app.presentation.common.Stage2UiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ScheduleFragment : Stage2PageFragment(R.layout.fragment_schedule) {
    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        var filter = "Mendatang"
        var start = 0
        fun render() {
            if (content.childCount > start) content.removeViews(start, content.childCount - start)
            viewLifecycleOwner.lifecycleScope.launch {
                val appointments = Stage2UiState.schedule.getAppointments().first().filter {
                    if (filter == "Mendatang") it.appointmentStatus in listOf(
                        AppConstants.STATUS_UPCOMING, AppConstants.STATUS_WAITING, AppConstants.STATUS_ONGOING
                    ) else it.appointmentStatus in listOf(
                        AppConstants.STATUS_COMPLETED, AppConstants.STATUS_CANCELLED
                    )
                }
                if (appointments.isEmpty()) card("Belum ada jadwal", "Jadwal konsultasimu akan muncul di sini.")
                appointments.forEach { a ->
                    card(a.doctorName, a.doctorSpecialty, a.date + " • " + a.timeSlot,
                        a.method + " • " + a.appointmentStatus) {
                        go(R.id.appointmentDetailFragment, "appointmentId", a.id)
                    }
                }
            }
        }
        choices(listOf("Mendatang", "Riwayat")) { filter = it; render() }
        start = content.childCount
        render()
    }
}
