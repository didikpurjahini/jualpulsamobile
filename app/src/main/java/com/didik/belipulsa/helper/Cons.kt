package com.didik.belipulsa.helper

interface Cons {
    companion object {
        val TAG = "BeliPulsa"



        val BASE_URL = "https://belipulsabeta.purja.web.id/public/api"
        val BASE_URL_IMAGE = "https://belipulsabeta.purja.web.id/public/"

        val API_STATUS = "api_status"
        val ACTIVE = "active"
        val NONACTIVE = "nonactive"
        val ONLINE = "online"
        val OFFLINE = "offline"
        val SETUJU = "setuju"


        val API_MESSAGE = "api_message"
        val INT_STATUS = 1
        val AUTHORIZATION = "Authorization"
        val FORBIDDEN = "Forbidden Access!"
        val SECRET = "28db12cceba6b420e38a1ea7e5b8af62"
        val PARAMSECRET = "secret"


        val TOKEN = "token"
        val NAMA_PROVIDER = "nama_provider"



        val URLprofil_working= "$BASE_URL/profil_working"
        val URLgettoken= "$BASE_URL/get-token"
        val URLrateid= "$BASE_URL/rateid"
        val URLcontac_list= "$BASE_URL/contac_list"
        val URLpayment_list = "$BASE_URL/payment_list"
        val URLrate_list  = "$BASE_URL/rate_list"
        val UrlTransaksi = "$BASE_URL/transaksi"




    }
}