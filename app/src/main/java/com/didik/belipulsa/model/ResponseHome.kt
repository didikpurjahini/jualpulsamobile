package com.didik.belipulsa.model

import com.google.gson.annotations.SerializedName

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
            @SerializedName("created_at") var createdAt: String?,
            @SerializedName("icon_menu") var iconMenu: String?,
            @SerializedName("icon_provider") var iconProvider: String?,
            var id: Int?,
            @SerializedName("menu_id") var menuId: Int?,
            @SerializedName("nama_menu") var namaMenu: String?,
            @SerializedName("nama_provider") var namaProvider: String?,
            @SerializedName("nominal_new_one_max") var nominalNewOneMax: Int?,
            @SerializedName("nominal_new_one_min") var nominalNewOneMin: Int?,
            @SerializedName("nominal_new_three_max") var nominalNewThreeMax: Int?,
            @SerializedName("nominal_new_three_min") var nominalNewThreeMin: Int?,
            @SerializedName("nominal_new_two_max") var nominalNewTwoMax: Int?,
            @SerializedName("nominal_new_two_min") var nominalNewTwoMin: Int?,
            @SerializedName("nominal_one") var nominalOne: String?,
            @SerializedName("nominal_three") var nominalThree: String?,
            @SerializedName("nominal_two") var nominalTwo: String?,
            @SerializedName("rate_id") var rateId: Int?,
            @SerializedName("rate_new_one") var rateNewOne: Int?,
            @SerializedName("rate_new_three") var rateNewThree: Int?,
            @SerializedName("rate_new_two") var rateNewTwo: Int?,
            @SerializedName("rate_one") var rateOne: String?,
            @SerializedName("rate_three") var rateThree: String?,
            @SerializedName("rate_two") var rateTwo: String?,
            @SerializedName("status_menu") var statusMenu: String?,
            @SerializedName("updated_at") var updatedAt: String?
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