package com.didik.jualpulsa.model

data class ResponseHitungAturanKirim(
    val api_message: String,
    val api_status: Int,
    val biaya_kirim: Int,
    val nominal: String,
    val sisa_pulsa: Int,
    val total: Int
)