package com.didik.jualpulsa.model

data class ResponseToken(
    val api_message: String?,
    val api_status: Int?,
    val `data`: Data?
) {
    data class Data(
        val access_token: String?
    )
}