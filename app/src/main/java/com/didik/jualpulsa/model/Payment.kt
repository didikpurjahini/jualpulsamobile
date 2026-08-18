package com.didik.jualpulsa.model

import com.google.gson.annotations.SerializedName

data class ResponsePayment(
    @SerializedName("api_status") val apiStatus: Int,
    @SerializedName("api_message") val apiMessage: String,
    @SerializedName("data") val data: List<Payment>
)

data class Payment(
    @SerializedName("id") val id: Int,
    @SerializedName("name_pay") val namePay: String,
    @SerializedName("cost_pay") val costPay: String
) {
    override fun toString(): String {
        return namePay
    }
}
