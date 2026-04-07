package com.example.medo.model

import com.google.gson.annotations.SerializedName

/** Nested object returned by Supabase join: appointments?select=*,doctors(name,specialization) */
data class DoctorJoin(
    @SerializedName("name")           val name: String           = "",
    @SerializedName("specialization") val specialization: String = ""
)

data class Programare(
    @SerializedName("id")         val id: Int         = 0,
    @SerializedName("patient_id") val patientId: Int  = 0,
    @SerializedName("doctor_id")  val doctorId: Int   = 0,
    @SerializedName("clinic_id")  val clinicId: Int   = 0,
    @SerializedName("date")       val data: String    = "",
    @SerializedName("time")       val ora: String     = "",
    @SerializedName("status")     val status: String  = "În așteptare",
    @SerializedName("doctors")    val doctors: DoctorJoin? = null
) {
    val numeMedic: String    get() = doctors?.name           ?: ""
    val specializare: String get() = doctors?.specialization ?: ""
}

/** Minimal POST body — no id (auto-generated), no join fields */
data class NouaProgramare(
    @SerializedName("patient_id") val patientId: Int,
    @SerializedName("doctor_id")  val doctorId: Int,
    @SerializedName("clinic_id")  val clinicId: Int,
    @SerializedName("date")       val data: String,
    @SerializedName("time")       val ora: String,
    @SerializedName("status")     val status: String = "În așteptare"
)
