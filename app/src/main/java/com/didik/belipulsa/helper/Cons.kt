package com.didik.belipulsa.helper

import android.app.Application
import android.content.Context
import com.didik.belipulsa.SplashActivity
import com.didik.belipulsa.helper.MyUtil.Companion.getPreferencesUtil


interface Cons {



    companion object {
        val TAG = "BeliPulsa"
        val DEBUG = true









        val status_url_api = "status_url_api"
        val base_url = "base_url"
        val base_url_image = "base_url_image"









        val BASE_URL = "http://belipulsa.purja.web.id/public/api"
        val BASE_URL_IMAGE = "http://belipulsa.purja.web.id/public/"

        val API_STATUS = "api_status"
        val ACTIVE = "active"
        val NONACTIVE = "nonactive"
        val ONLINE = "online"
        val OFFLINE = "offline"
        val SETUJU = "setuju"


        val API_MESSAGE = "api_message"
        val INT_STATUS = 1
        val AUTHORIZATION = "Authorization"
        val Bearer = "Bearer"
        val FORBIDDEN = "Forbidden Access!"
        val SECRET = "28db12cceba6b420e38a1ea7e5b8af62"
        val PARAMSECRET = "secret"
        val DEVICE = "device"
        val STATUS = "status"
        val PENDING = "PENDING"


        val TOKEN = "token"
        val NAMA_PROVIDER = "nama_provider"

        val atasnama = "atasnama"
        val bank = "bank"
        val id = "id"
        val nama_menu = "nama_menu"
        val noadmin= "noadmin"
        val nocenter = "nocenter"
        val nohp= "nohp"
        val nominal = "nominal"
        val norekening= "norekening"
        val provider= "provider"
        val rate= "rate"
        val status= "status"
        val status_menu= "status_menu"
        val tanggal= "tanggal"
        val transfer= "transfer"
        val icon_menu= "icon_menu"
        val upload= "upload"




        val URLprofil_working= "$BASE_URL/profil_working"
        val URLgettoken= "$BASE_URL/get-token"
        val URLrateid= "$BASE_URL/rateid"
        val URLcontac_list = "$BASE_URL/contac_list"
        val URLupload_bukti = "$BASE_URL/upload_bukti"
        val URLpayment_list = "$BASE_URL/payment_list"
        val URLrate_list  = "$BASE_URL/rate_list"
        val UrlTransaksi = "$BASE_URL/transaksi"
        val Urltransaksi_v2 = "$BASE_URL/transaksi_v2"
        val UrlHitungBiayaKirimm_v2 = "$BASE_URL/hitung-biaya-kirim"
        val Urllist_transaksi_v2 = "$BASE_URL/list_transaksi_v2"




    }
}