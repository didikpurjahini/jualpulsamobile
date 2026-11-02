package com.didik.jualpulsa.helper


interface Cons {



    companion object {

        val TAG = "JualPulsaDigital"
        val DEBUG = true

        val status_url_api = "status_url_api"
        val base_url = "base_url"
        val base_url_image = "base_url_image"

        val BASE_URL = "http://jualpulsadigital.com/public/api"
        val BASE_URL_IMAGE = "http://jualpulsadigital.com/public/"

        val API_STATUS = "api_status"
        val data = "data"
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
        val FIREBASE_TOKEN = "firebase_token"
        val STATUS = "status"
        val PENDING = "PENDING"


        val TOKEN = "token"
        val NAMA_PROVIDER = "nama_provider"

        val atasnama = "atasnama"
        val bank = "bank"
        val id = "id"
        val user_id = "user_id"
        val nama_menu = "nama_menu"
        val noadmin= "noadmin"
        val nocenter = "nocenter"
        val nohp= "nohp"
        val nominal = "nominal"
        val norekening= "norekening"
        val provider= "provider"
        val email = "email"
        val telp = "telp"
        val foto = "foto"
        val name = "name"
        val rate= "rate"
        val status= "status"
        val status_menu= "status_menu"
        val tanggal= "tanggal"
        val transfer= "transfer"
        val icon_menu= "icon_menu"
        val upload= "upload"


        val URLgettoken= "/get-token"

        val URLregister = "/register"

        val URLAuthGoogle = "/mobile/auth/google"
        val URLupdate_profil = "/update_profil"
        val URLget_profil = "/get_profil"
        val URLprofil_working= "/profil_working"
        val URLmenu_sheet= "/menu_list"

        val URLrateid= "/rateid"
        val URLcontac_list = "/contac_list"
        val URLupload_bukti = "/upload_bukti"
        val URLpayment_list = "/payment_list"
        val URLrate_list  = "/rate_list"
        val UrlTransaksi = "/transaksi"
        val Urltransaksi_v2 = "/transaksi_v2"
        val UrlHitungBiayaKirimm_v2 = "/hitung-biaya-kirim"
        val Urllist_transaksi_v2 = "/list_transaksi_v2"
        val URLlogout = "/delete-token"
        val URLadd_rekening = "/add_rekening"
        val URLlist_rekening = "/list_rekening"
        val URLdelete_rekening = "/delete_rekening"
        val URLupdate_rekening = "/update_rekening"




    }
}