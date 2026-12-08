package com.ceritain.app.presentation.consultation

import android.os.Bundle
import android.view.View
import com.ceritain.app.R
import com.ceritain.app.presentation.common.Stage2PageFragment
import com.ceritain.app.presentation.common.Stage2UiState

class PaymentSuccessFragment : Stage2PageFragment(R.layout.fragment_payment_success) {
    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        line("LANGKAH 3 DARI 3", 12f, true, R.color.primary)
        space()
        card("Janji konsultasi dikonfirmasi",
            "Pembayaran dummy berhasil. Detail janji dapat dilihat di Jadwal.")
        button("Lihat detail janji") {
            val id = Stage2UiState.latestAppointmentId
            if (id != null) go(R.id.appointmentDetailFragment, "appointmentId", id)
            else go(R.id.scheduleFragment)
        }
        button("Lihat jadwal") { go(R.id.scheduleFragment) }
    }
}
