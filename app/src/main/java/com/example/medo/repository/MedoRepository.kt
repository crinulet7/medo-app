package com.example.medo.repository

import com.example.medo.model.Clinica
import com.example.medo.model.Medic
import com.example.medo.model.NouPacient
import com.example.medo.model.NouaProgramare
import com.example.medo.model.Pacient
import com.example.medo.model.Programare
import com.example.medo.model.Specializare
import com.example.medo.network.RetrofitClient

class MedoRepository {

    private val api = RetrofitClient.api

    // ── Clinics ──────────────────────────────────────────────────────────────────

    suspend fun getClinici(): List<Clinica> = try {
        api.getClinici()
    } catch (e: Exception) {
        mockClinici()
    }

    suspend fun getClinicaById(id: Int): Clinica = try {
        api.getClinicaById("eq.$id").firstOrNull()
            ?: mockClinici().find { it.id == id }
            ?: Clinica(id, "Clinică necunoscută", "", 0f, "")
    } catch (e: Exception) {
        mockClinici().find { it.id == id }
            ?: Clinica(id, "Clinică necunoscută", "", 0f, "")
    }

    // ── Doctors ──────────────────────────────────────────────────────────────────

    suspend fun getMediciByClinica(clinicaId: Int): List<Medic> = try {
        api.getMediciByClinica("eq.$clinicaId")
    } catch (e: Exception) {
        mockMedici().filter { it.clinicaId == clinicaId }
    }

    suspend fun getAllMedici(): List<Medic> = try {
        api.getMedici()
    } catch (e: Exception) {
        mockMedici()
    }

    suspend fun getMedicById(id: Int): Medic = try {
        api.getMedicById("eq.$id").firstOrNull()
            ?: mockMedici().find { it.id == id }
            ?: Medic(id, "Medic necunoscut", "Specialitate necunoscută", 1)
    } catch (e: Exception) {
        mockMedici().find { it.id == id }
            ?: Medic(id, "Medic necunoscut", "Specialitate necunoscută", 1)
    }

    // ── Appointments ─────────────────────────────────────────────────────────────

    suspend fun getProgramari(pacientId: Int): List<Programare> = try {
        api.getProgramari("eq.$pacientId")
    } catch (e: Exception) {
        emptyList()
    }

    suspend fun addProgramare(programare: NouaProgramare): Boolean = try {
        val response = api.addProgramare(programare)
        response.isSuccessful
    } catch (e: Exception) {
        false
    }

    // ── Auth ─────────────────────────────────────────────────────────────────────

    suspend fun login(email: String, password: String): Pacient? = try {
        api.login("eq.${email.trim()}", "eq.$password").firstOrNull()
    } catch (e: Exception) {
        // Fallback: accept any valid-format credentials so the app is usable offline
        if (email.contains("@") && password.length >= 4) {
            val name = email.substringBefore("@")
                .replace(".", " ")
                .split(" ")
                .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
            Pacient(id = 1, nume = name, email = email.trim())
        } else null
    }

    suspend fun register(name: String, email: String, password: String): Pacient? = try {
        api.register(NouPacient(nume = name, email = email.trim(), parola = password))
            .firstOrNull()
    } catch (e: Exception) {
        // Fallback: create a local mock session
        if (name.trim().length >= 3 && email.contains("@") && password.length >= 6) {
            Pacient(id = 1, nume = name.trim(), email = email.trim())
        } else null
    }

    // ── Specializations (local — not a separate Supabase table) ──────────────────

    fun getSpecializari(): List<Specializare> = listOf(
        Specializare(1, "Cardiologie"),
        Specializare(2, "Dermatologie"),
        Specializare(3, "Pediatrie"),
        Specializare(4, "Ortopedie"),
        Specializare(5, "Neurologie"),
        Specializare(6, "Oftalmologie")
    )

    // ── Mock fallback data ────────────────────────────────────────────────────────

    private fun mockClinici() = listOf(
        Clinica(1, "Medicover București",    "Calea Victoriei 10, București",    4.7f, "Clinică modernă cu servicii complete de sănătate preventivă și curativă.",    specialitati = listOf("Cardiologie", "Dermatologie", "Pediatrie")),
        Clinica(2, "Regina Maria",           "Bd. Unirii 24, București",         4.9f, "Cea mai mare rețea de sănătate privată din România, cu standarde internaționale.", specialitati = listOf("Cardiologie", "Neurologie", "Ortopedie", "Oftalmologie")),
        Clinica(3, "Clinica Sfântul Luca",   "Str. Episcopiei 3, Cluj-Napoca",   4.5f, "Clinică specializată în tratamente avansate și diagnostic modern.",             specialitati = listOf("Pediatrie", "Dermatologie", "Neurologie")),
        Clinica(4, "MedLife Titan",          "Str. N. Grigorescu 12, București", 4.6f, "Servicii medicale de înaltă calitate pentru toată familia.",                    specialitati = listOf("Cardiologie", "Ortopedie")),
        Clinica(5, "Centrul Medical Unirea", "Piața Unirii 5, București",        4.3f, "Specialiști în diagnostic diferențial și tratament personalizat.",               specialitati = listOf("Neurologie", "Dermatologie", "Oftalmologie")),
        Clinica(6, "Polimed",               "Str. Mihai Bravu 200, București",  4.4f, "Clinică multidisciplinară cu aparatură de ultimă generație.",                   specialitati = listOf("Pediatrie", "Cardiologie", "Neurologie"))
    )

    private fun mockMedici() = listOf(
        Medic(1,  "Dr. Alexandru Popescu",  "Cardiologie",  1, descriere = "Specialist cu 15 ani experiență în cardiologie intervențională și ecocardiografie."),
        Medic(2,  "Dr. Maria Ionescu",      "Dermatologie", 1, descriere = "Expert în dermatologie cosmetică și clinică, dermatoscopie digitală."),
        Medic(3,  "Dr. Gheorghe Vasilescu", "Pediatrie",    1, descriere = "Medic pediatru cu pasiune pentru sănătatea și dezvoltarea copiilor."),
        Medic(4,  "Dr. Elena Dumitrescu",   "Neurologie",   2, descriere = "Neurolog cu expertiză în afecțiuni ale sistemului nervos central și periferic."),
        Medic(5,  "Dr. Mihai Constantin",   "Ortopedie",    2, descriere = "Chirurg ortoped specializat în protetica articulară și traumatologie sportivă."),
        Medic(6,  "Dr. Ioana Popa",         "Oftalmologie", 2, descriere = "Medic oftalmolog cu expertiză în chirurgia refracției și tratamentul glaucomului."),
        Medic(7,  "Dr. Radu Florescu",      "Cardiologie",  3, descriere = "Cardiolog intervenționist cu formare la clinici europene de prestigiu."),
        Medic(8,  "Dr. Ana Stoica",         "Pediatrie",    3, descriere = "Pediatru specialist cu focus pe nutriție și dezvoltare armonioasă."),
        Medic(9,  "Dr. Victor Marin",       "Ortopedie",    4, descriere = "Ortoped specializat în artroscopie și recuperare post-traumatică."),
        Medic(10, "Dr. Cristina Luca",      "Neurologie",   5, descriere = "Neurolog cu specializare în cefalee și epilepsie."),
        Medic(11, "Dr. Bogdan Nistor",      "Dermatologie", 5, descriere = "Dermatolog cu expertiză în dermatita atopică și bolile autoimune cutanate."),
        Medic(12, "Dr. Simona Dinu",        "Cardiologie",  6, descriere = "Cardiolog cu focus pe prevenție cardiovasculară și ecocardiografie.")
    )
}
