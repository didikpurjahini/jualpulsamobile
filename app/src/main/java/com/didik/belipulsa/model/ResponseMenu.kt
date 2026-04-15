package com.didik.belipulsa.model

data class ResponseMenu(
    val api_message: String,
    val api_status: Int,
    val `data`: List<Data>
) {
    data class Data(
        val icon_menu: String,
        val id: Int,
        val nama_menu: String,
        val status_menu: String
    )
}