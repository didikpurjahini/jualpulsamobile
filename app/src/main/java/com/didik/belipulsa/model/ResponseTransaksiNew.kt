package com.didik.belipulsa.model

data class ResponseTransaksiNew(
    val api_message: String,
    val api_status: Int,
    val `data`: Int,
    val format: String,
    val kode: String
)