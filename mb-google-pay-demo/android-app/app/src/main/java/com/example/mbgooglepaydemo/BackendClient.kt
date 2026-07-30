package com.example.mbgooglepaydemo

import org.json.JSONObject
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.URL

object BackendClient {
    data class AuthorizeRequest(
        val orderId: String,
        val amount: String,
        val currency: String,
        val paymentToken: String,
        val cardNetwork: String?,
        val cardLast4: String?
    )

    fun authorize(request: AuthorizeRequest): JSONObject {
        val url = URL("${BuildConfig.BACKEND_BASE_URL}/api/payments/google-pay/authorize")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 10_000
            readTimeout = 15_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "application/json")
        }

        val body = JSONObject()
            .put("orderId", request.orderId)
            .put("amount", request.amount)
            .put("currency", request.currency)
            .put("paymentToken", request.paymentToken)
            .put("cardNetwork", request.cardNetwork ?: JSONObject.NULL)
            .put("cardLast4", request.cardLast4 ?: JSONObject.NULL)
            .toString()

        connection.outputStream.use { output ->
            output.write(body.toByteArray(Charsets.UTF_8))
        }

        val status = connection.responseCode
        val stream = if (status in 200..299) connection.inputStream else connection.errorStream
        val responseText = stream.bufferedReader().use(BufferedReader::readText)
        connection.disconnect()

        val response = if (responseText.isBlank()) JSONObject() else JSONObject(responseText)
        response.put("httpStatus", status)
        return response
    }
}
