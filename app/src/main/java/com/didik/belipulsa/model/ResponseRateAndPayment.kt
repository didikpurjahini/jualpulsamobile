package com.didik.belipulsa.model

data class ResponseRateAndPayment(
    val api_message: String?,
    val api_status: Int?,
    val `data`: Data?
) {
    data class Data(
        val payment: List<Payment?>?,
        val rate_id: List<RateId?>?
    ) {
        data class Payment(
            val cost_pay: String?,
            val created_at: String?,
            val id: String?,
            val name_pay: String?,
            val updated_at: String?
        )

        data class RateId(
            val created_at: String?,
            val icon_provider: String?,
            val id: String?,
            val nama_provider: String?,
            val nominal_one: String?,
            val nominal_three: String?,
            val nominal_two: String?,
            val rate_one: String?,
            val rate_three: String?,
            val rate_two: String?,
            val updated_at: Any?
        )
    }
}