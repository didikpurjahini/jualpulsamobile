package com.didik.jualpulsa.model

data class ResponseRateNew(
    val api_message: String?,
    val api_status: Int?,
    val `data`: List<Data?>?
) {
    data class Data(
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
        val rate_two: String?
    )
}