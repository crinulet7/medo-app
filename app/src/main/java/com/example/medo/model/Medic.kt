package com.example.medo.model

import com.google.gson.annotations.SerializedName

data class Medic(
    @SerializedName("id")                    val id: Int,
    @SerializedName("name")                  val nume: String,
    @SerializedName("specialization")        val specializare: String,
    @SerializedName("clinic_id")             val clinicaId: Int,
    @SerializedName("image_url")             val imageUrl: String?  = null,
    @SerializedName("bio")                   val descriere: String  = "",
    @SerializedName("experience_years")      val aniExperienta: Int = 0,
    @SerializedName("consultation_duration") val durataCons: Int    = 30
)
