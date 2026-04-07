package com.example.medo.network

import com.example.medo.model.Clinica
import com.example.medo.model.Medic
import com.example.medo.model.NouPacient
import com.example.medo.model.NouaProgramare
import com.example.medo.model.Pacient
import com.example.medo.model.Programare
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface SupabaseApi {

    // ── Clinics ──────────────────────────────────────────────────────────────────

    @GET("rest/v1/clinics")
    suspend fun getClinici(): List<Clinica>

    @GET("rest/v1/clinics")
    suspend fun getClinicaById(
        @Query("id") id: String          // pass "eq.{id}"
    ): List<Clinica>

    // ── Doctors ──────────────────────────────────────────────────────────────────

    @GET("rest/v1/doctors")
    suspend fun getMedici(): List<Medic>

    @GET("rest/v1/doctors")
    suspend fun getMediciByClinica(
        @Query("clinic_id") clinicId: String   // pass "eq.{id}"
    ): List<Medic>

    @GET("rest/v1/doctors")
    suspend fun getMedicById(
        @Query("id") id: String                // pass "eq.{id}"
    ): List<Medic>

    // ── Appointments ─────────────────────────────────────────────────────────────

    @GET("rest/v1/appointments")
    suspend fun getProgramari(
        @Query("patient_id") patientId: String,              // pass "eq.{id}"
        @Query("select", encoded = true) select: String = "*,doctors(name,specialization)"
    ): List<Programare>

    @POST("rest/v1/appointments")
    suspend fun addProgramare(@Body body: NouaProgramare): Response<ResponseBody>

    // ── Auth ─────────────────────────────────────────────────────────────────────

    @GET("rest/v1/patients")
    suspend fun login(
        @Query("email")    email:    String,   // pass "eq.{email}"
        @Query("password") password: String    // pass "eq.{password}"
    ): List<Pacient>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/patients")
    suspend fun register(@Body body: NouPacient): List<Pacient>
}
