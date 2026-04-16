package com.didik.jualpulsa.model

data class ResponseRatePayAdmin(
    val api_message: String?,
    val api_status: Int?,
    val `data`: Data?
) {
    data class Data(
        val admin_active: Int?,
        val no_admin: String?,
        val payment: List<Payment?>?,
        val rate_id: List<RateId?>?,
        val trx_today: Int?
    ) {
        data class Payment(
            val cost_pay: String?,
            val created_at: String?,
            val id: Int?,
            val name_pay: String?,
            val updated_at: String?
        )

        data class RateId(
            val created_at: String?,
            val icon_provider: String?,
            val id: Int?,
            val nama_provider: String?,
            val nominal_new_one_max: Int?,
            val nominal_new_one_min: Int?,
            val nominal_new_three_max: Int?,
            val nominal_new_three_min: Int?,
            val nominal_new_two_max: Int?,
            val nominal_new_two_min: Int?,
            val nominal_one: String?,
            val nominal_three: String?,
            val nominal_two: String?,
            val rate_new_one: Int?,
            val rate_new_three: Int?,
            val rate_new_two: Int?,
            val rate_one: String?,
            val rate_three: String?,
            val rate_two: String?,
            val updated_at: Any?
        )
    }
}