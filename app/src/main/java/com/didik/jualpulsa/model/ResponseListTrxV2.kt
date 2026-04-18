package com.didik.jualpulsa.model

data class ResponseListTrxV2(
    val api_message: String,
    val api_status: Int,
    val `data`: List<Data>
) {
    data class Data(
        val atasnama: String,
        val user_id: String,
        val bank: String,
        val create_add: String,
        val created_at: String,
        val device: String,
        val icon_menu: String,
        val id: Int,
        val upload : String,
        val nama_menu: String,
        val noadmin: String,
        val nocenter: String,
        val nohp: String,
        val nominal: String,
        val norekening: String,
        val provider: Int,
        val rate: Int,
        val status: String,
        val status_menu: String,
        val tanggal: String,
        val transfer: Int,
        val updated_at: String
    )
}