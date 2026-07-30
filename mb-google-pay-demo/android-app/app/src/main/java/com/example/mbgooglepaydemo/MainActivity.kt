package com.example.mbgooglepaydemo

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.mbgooglepaydemo.databinding.ActivityMainBinding
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.UUID
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val ioExecutor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.orderIdInput.setText("ORDER-${UUID.randomUUID().toString().take(8).uppercase()}")
        binding.amountInput.setText("10000")
        binding.statusText.text = getString(R.string.checking_google_pay)

        binding.googlePayButton.setOnClickListener { requestPayment() }
    }

    private fun requestPayment() {
        val orderId = binding.orderIdInput.text?.toString()?.trim().orEmpty()
        val rawAmount = binding.amountInput.text?.toString()?.trim().orEmpty()

        if (orderId.isBlank()) {
            binding.orderIdInput.error = "Cần nhập mã đơn hàng"
            return
        }

        val amount = normalizeAmount(rawAmount)
        if (amount == null) {
            binding.amountInput.error = "Số tiền phải lớn hơn 0 và tối đa 2 chữ số thập phân"
            return
        }

        setBusy(true)
        showResult("Đang sinh mock token và gửi backend…")

        val mock = PaymentsUtil.generateMockPaymentData(orderId, amount)

        ioExecutor.execute {
            try {
                val response = BackendClient.authorize(
                    BackendClient.AuthorizeRequest(
                        orderId = orderId,
                        amount = amount,
                        currency = "VND",
                        paymentToken = mock.token,
                        cardNetwork = mock.cardNetwork,
                        cardLast4 = mock.cardLast4
                    )
                )
                runOnUiThread {
                    setBusy(false)
                    showResult(response.toString(2))
                }
            } catch (error: Exception) {
                runOnUiThread {
                    setBusy(false)
                    showResult("Gửi backend thất bại: ${error.message}")
                }
            }
        }
    }

    private fun normalizeAmount(value: String): String? = try {
        val amount = BigDecimal(value)
        if (amount <= BigDecimal.ZERO || amount.scale() > 2) return null
        amount.setScale(0, RoundingMode.UNNECESSARY).toPlainString()
    } catch (_: Exception) {
        null
    }

    private fun setBusy(busy: Boolean) {
        binding.googlePayButton.isEnabled = !busy
        binding.orderIdInput.isEnabled = !busy
        binding.amountInput.isEnabled = !busy
    }

    private fun showResult(message: String) {
        binding.resultText.text = message
    }

    override fun onDestroy() {
        ioExecutor.shutdownNow()
        super.onDestroy()
    }
}
