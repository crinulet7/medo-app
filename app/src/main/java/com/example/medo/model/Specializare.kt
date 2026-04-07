package com.example.medo.model

import com.google.gson.annotations.SerializedName

data class Specializare(
    @SerializedName("id")   val id: Int,
    @SerializedName("name") val nume: String
)
