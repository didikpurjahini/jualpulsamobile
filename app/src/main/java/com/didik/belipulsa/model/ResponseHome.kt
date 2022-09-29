package com.didik.belipulsa.model

data class ResponseHome(
    val api_message: String?,
    val api_status: Int?,
    val `data`: Data?
) {
    data class Data(
        val bilboard: List<Bilboard?>?,
        val menu: List<Menu?>?,
        val profil_working: List<ProfilWorking?>?
    ) {
        data class Bilboard(
            val created_at: String?,
            val icon_bilboard: String?,
            val id: String?,
            val link: String?,
            val status: String?,
            val updated_at: String?
        )

        data class Menu(
            val created_at: String?,
            val icon_menu: String?,
            val id: String?,
            val nama_menu: String?,
            val status_menu: String?,
            val updated_at: String?
        )

        data class ProfilWorking(
            val created_at: String?,
            val id: String?,
            val status_working: String?,
            val updated_at: String?,
            val warning: String?,
            val versi : String?,
            val working_close: String?,
            val working_start: String?
        )
    }
}