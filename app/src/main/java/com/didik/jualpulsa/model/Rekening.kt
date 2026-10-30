package com.didik.jualpulsa.model

import com.google.gson.annotations.SerializedName

data class ResponseRekening(
    @SerializedName("api_status") val apiStatus: Int,
    @SerializedName("api_message") val apiMessage: String,
    @SerializedName("data") val data: List<Rekening>
)

data class Rekening(
    @SerializedName("id") val id: Int,
    @SerializedName("id_users_tb") val idUsersTb: Int,
    @SerializedName("users_tb_name") val usersTbName: String,
    @SerializedName("id_payment_tb") val idPaymentTb: Int,
    @SerializedName("payment_tb_name_pay") val paymentTbNamePay: String,
    @SerializedName("payment_tb_cost_pay") val paymentTbCostPay: String,
    @SerializedName("no_rekening") val noRekening: String,
    @SerializedName("nama_rekening") val namaRekening: String
) {
    override fun toString(): String {
        return "$paymentTbNamePay - $noRekening - $namaRekening"
    }
}
