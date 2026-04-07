package com.example.medo.model

import com.google.gson.annotations.SerializedName

data class Clinica(
    @SerializedName("id")           val id: Int,
    @SerializedName("name")         val nume: String,
    @SerializedName("address")      val adresa: String,
    @SerializedName("rating")       val rating: Float,
    @SerializedName("description")  val descriere: String,
    @SerializedName("image_url")    val imageUrl: String?       = null,
    @SerializedName("specialties")  val specialitati: List<String> = emptyList(),
    @SerializedName("review_count") val numarRecenzii: Int      = 0
)
