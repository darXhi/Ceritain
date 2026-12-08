package com.ceritain.app.presentation.consultation

import android.os.Bundle
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.ceritain.app.R
import com.ceritain.app.core.constants.AppConstants
import com.ceritain.app.core.network.NetworkResult
import com.ceritain.app.presentation.common.Stage2PageFragment
import com.ceritain.app.presentation.common.Stage2UiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PaymentFragment : Stage2PageFragment(R.layout.fragment_payment) {
    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        viewLifecycleOwner.lifecycleScope.launch {
            val draft = Stage2UiState.booking
            val doctor = Stage2UiState.consultation.getDoctorById(draft.doctorId).first()
            if (doctor == null) {
                card("Rincian booking tidak tersedia")
                return@launch
            }
            card("Ringkasan booking", doctor.name, doctor.title,
                draft.date + " • " + draft.timeSlot, draft.method)
            card("Rincian pembayaran", "Biaya sesi Rp " + doctor.price,
                "Biaya layanan Rp " + AppConstants.APP_FEE,
                "Total Rp " + (doctor.price + AppConstants.APP_FEE))
            val methods = card("Metode pembayaran")
            val options = listOf("Transfer bank", "E-wallet", "QRIS")
            val rows = mutableListOf<android.widget.TextView>()
            options.forEach { option ->
                val row = text(option, 14f, tint = R.color.text_primary).apply {
                    setPadding(dp(8), dp(11), dp(8), dp(11))
                    setOnClickListener {
                        Stage2UiState.booking = Stage2UiState.booking.copy(paymentMethod = option)
                        rows.forEach { view ->
                            view.background = rounded(if (view === this) R.color.secondary else R.color.surface)
                            view.setTextColor(color(if (view === this) R.color.primary else R.color.text_primary))
                        }
                    }
                }
                row.background = rounded(if (option == draft.paymentMethod) R.color.secondary else R.color.surface)
                rows.add(row)
                methods.addView(row)
            }
            val pay = button("Bayar Rp " + (doctor.price + AppConstants.APP_FEE), footer ?: content) {
                payAction()
            }
            pay.tag = "pay"
        }
    }

    private fun payAction() {
        val pay = (footer ?: content).findViewWithTag<View>("pay") ?: return
        pay.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            val draft = Stage2UiState.booking
            when (val result = Stage2UiState.consultation.bookAppointment(
                draft.doctorId, draft.date, draft.timeSlot, draft.method, draft.paymentMethod
            )) {
                is NetworkResult.Success -> {
                    Stage2UiState.latestAppointmentId = result.data.id
                    go(R.id.paymentSuccessFragment)
                }
                is NetworkResult.Error -> {
                    notice(result.message)
                    pay.isEnabled = true
                }
                else -> pay.isEnabled = true
            }
        }
    }
}
