package com.example.mbgooglepaydemo

import android.util.Base64
import org.json.JSONObject
import java.util.UUID

/**
 * Bản mock: không gọi Google Wallet API, không cần Google Play Services.
 * Dùng để test luồng "app -> backend -> mock MB gateway" trên thiết bị
 * không có GMS (ví dụ HarmonyOS nội địa).
 *
 * Token sinh ra ở đây KHÔNG phải Google Pay token thật, không dùng được
 * để charge thật. Khi chuyển sang app Google Pay thật, thay hàm này
 * bằng luồng Wallet API gốc (xem lịch sử project trước khi mock hoá).
 */
object PaymentsUtil {
    private const val MOCK_CARD_NETWORK = "VISA"
    private const val MOCK_CARD_LAST4 = "4242"

    data class MockPaymentResult(
        val token: String,
        val cardNetwork: String,
        val cardLast4: String
    )

    fun generateMockPaymentData(orderId: String, amount: String): MockPaymentResult {
        val payload = JSONObject()
            .put("mock", true)
            .put("orderId", orderId)
            .put("amount", amount)
            .put("currency", "VND")
            .put("nonce", UUID.randomUUID().toString())
            .put("note", "Mock token - khong phai Google Pay token that")
            .toString()

        val encoded = Base64.encodeToString(payload.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        return MockPaymentResult(
            token = "MOCK.$encoded",
            cardNetwork = MOCK_CARD_NETWORK,
            cardLast4 = MOCK_CARD_LAST4
        )
    }
}
