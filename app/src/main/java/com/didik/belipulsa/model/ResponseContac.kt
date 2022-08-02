package com.didik.belipulsa.model

data class ResponseContac(
    val api_message: String?,
    val api_status: Int?,
    val `data`: List<Data?>?
) {
    data class Data(
        val detail_contact: String?,
        val icon_contact: String?,
        val id: String?,
        val subject_contact: String?
    )
}