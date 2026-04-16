package com.didik.jualpulsa.model

data class ResponseRateId(
    val api_message: String?,
    val api_status: Int?,
    val `data`: Data?
) {
    data class Data(
        val icon_provider: String?,
        val id: String?,
        val nama_provider: String?,
        val nominal_one: String?,
        val nominal_three: String?,
        val nominal_two: String?,
        val rate_one: String?,
        val rate_three: String?,
        val rate_two: String?
    )
}