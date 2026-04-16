package com.didik.jualpulsa.model

data class ResponseTransaksiNew(
    val api_message: String,
    val api_status: Int,
    val `data`: Int,
    val format: String,
    val kode: String
)