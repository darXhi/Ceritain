package com.ceritain.app.presentation.consultation

import android.os.Bundle
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.ceritain.app.R
import com.ceritain.app.presentation.common.Stage2PageFragment
import com.ceritain.app.presentation.common.Stage2UiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PaymentSuccessFragment : Stage2PageFragment(R.layout.fragment_payment_success) {
    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        viewLifecycleOwner.lifecycleScope.launch {
            val id = Stage2UiState.latestAppointmentId
            val appointment = id?.let { Stage2UiState.schedule.getAppointmentById(it).first() }
            card("Pembayaran terkonfirmasi",
                "Terima kasih! Sesi konsultasimu sudah berhasil dipesan.",
                appointment?.doctorName ?: "Psikolog",
                appointment?.method ?: "Konsultasi",
                "Total dibayar Rp " + (appointment?.totalPrice ?: 0L))
            val bottom = footer ?: content
            button("Lihat jadwal konsultasi", bottom) { go(R.id.scheduleFragment) }
            bottom.addView(text("Kembali ke beranda", 14f, true, R.color.primary).apply {
                setPadding(0, dp(12), 0, dp(4))
                setOnClickListener { go(R.id.homeFragment) }
            })
        }
    }
}
