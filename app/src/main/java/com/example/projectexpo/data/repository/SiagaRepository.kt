package com.example.projectexpo.data.repository

import com.example.projectexpo.data.model.BmkgQuake
import com.example.projectexpo.data.model.EmergencyReport
import com.example.projectexpo.data.model.HandlingStatus
import com.example.projectexpo.data.model.Posko
import com.example.projectexpo.data.model.ReportCategory
import com.example.projectexpo.data.model.ReportPriority
import com.example.projectexpo.data.model.SupplyStatus
import com.example.projectexpo.data.model.UserRole
import com.example.projectexpo.data.model.UserSession
import com.example.projectexpo.data.remote.BmkgRemoteDataSource
import com.example.projectexpo.domain.triage.TriageRuleEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface SiagaRepository {
    val session: StateFlow<UserSession>
    val reports: StateFlow<List<EmergencyReport>>
    val poskos: StateFlow<List<Posko>>
    val latestQuake: StateFlow<BmkgQuake>

    fun loginAsGuest(): UserSession
    fun loginAsVolunteer(emailOrPhone: String, password: String, orgCode: String): Result<UserSession>
    fun loginAsResident(emailOrPhone: String, password: String): Result<UserSession>
    fun loginWithGoogleDemo(): UserSession

    fun getReportById(reportId: String): EmergencyReport?
    fun getPoskoById(poskoId: String): Posko?

    fun confirmReport(reportId: String, uid: String): Boolean
    fun updateReportStatus(reportId: String, newStatus: HandlingStatus, volunteerName: String): Boolean
    fun addReport(
        title: String,
        locationName: String,
        description: String,
        categories: List<ReportCategory>
    ): EmergencyReport

    suspend fun refreshBmkgQuake()
}

class LocalSeederRepository : SiagaRepository {

    private val _session = MutableStateFlow(UserSession())
    override val session: StateFlow<UserSession> = _session.asStateFlow()

    private val _reports = MutableStateFlow(seedReports())
    override val reports: StateFlow<List<EmergencyReport>> = _reports.asStateFlow()

    private val _poskos = MutableStateFlow(seedPoskos())
    override val poskos: StateFlow<List<Posko>> = _poskos.asStateFlow()

    private val _latestQuake = MutableStateFlow(BmkgQuake.FALLBACK)
    override val latestQuake: StateFlow<BmkgQuake> = _latestQuake.asStateFlow()

    override fun loginAsGuest(): UserSession {
        val guest = UserSession(
            uid = "guest-local-device",
            role = UserRole.GUEST_WARGA,
            displayName = "Warga Siaga",
            emailOrPhone = "",
            orgCode = null,
            isAuthenticated = false
        )
        _session.value = guest
        return guest
    }

    override fun loginAsVolunteer(
        emailOrPhone: String,
        password: String,
        orgCode: String
    ): Result<UserSession> {
        val cleanContact = emailOrPhone.trim()
        val cleanCode = orgCode.trim().uppercase()

        if (cleanContact.isBlank()) {
            return Result.failure(IllegalArgumentException("Email atau nomor HP wajib diisi."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Kata sandi minimal 6 karakter."))
        }
        val validPrefix = cleanCode.startsWith("PMI-") ||
            cleanCode.startsWith("BPBD-") ||
            cleanCode.startsWith("KES-")
        if (!validPrefix || cleanCode.length < 6) {
            return Result.failure(
                IllegalArgumentException("Kode instansi harus diawali PMI-, BPBD-, atau KES- (contoh: PMI-DIY-042).")
            )
        }

        val orgTag = cleanCode.substringBefore("-")
        val nameFromEmail = cleanContact.substringBefore("@").ifBlank { "Petugas $orgTag" }
        val volunteer = UserSession(
            uid = "vol-${cleanCode.lowercase()}",
            role = UserRole.RELAWAN,
            displayName = "Relawan $orgTag ($nameFromEmail)",
            emailOrPhone = cleanContact,
            orgCode = cleanCode,
            isAuthenticated = true
        )
        _session.value = volunteer
        return Result.success(volunteer)
    }

    override fun loginAsResident(
        emailOrPhone: String,
        password: String
    ): Result<UserSession> {
        val cleanContact = emailOrPhone.trim()
        if (cleanContact.isBlank()) {
            return Result.failure(IllegalArgumentException("Email atau nomor HP wajib diisi."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Kata sandi minimal 6 karakter."))
        }

        val name = cleanContact.substringBefore("@").ifBlank { "Warga Terdaftar" }
        val resident = UserSession(
            uid = "warga-${cleanContact.hashCode()}",
            role = UserRole.WARGA_TERDAFTAR,
            displayName = name,
            emailOrPhone = cleanContact,
            orgCode = null,
            isAuthenticated = true
        )
        _session.value = resident
        return Result.success(resident)
    }

    override fun loginWithGoogleDemo(): UserSession {
        val resident = UserSession(
            uid = "google-warga-demo",
            role = UserRole.WARGA_TERDAFTAR,
            displayName = "Warga (Akun Google)",
            emailOrPhone = "warga.siaga@gmail.com",
            orgCode = null,
            isAuthenticated = true
        )
        _session.value = resident
        return resident
    }

    override fun getReportById(reportId: String): EmergencyReport? {
        return _reports.value.firstOrNull { it.id == reportId }
    }

    override fun getPoskoById(poskoId: String): Posko? {
        return _poskos.value.firstOrNull { it.id == poskoId }
    }

    override fun confirmReport(reportId: String, uid: String): Boolean {
        var didConfirm = false
        _reports.update { currentList ->
            currentList.map { report ->
                if (report.id != reportId) {
                    report
                } else if (report.isConfirmedBy(uid)) {
                    report
                } else {
                    didConfirm = true
                    val updatedCount = report.confirmationCount + 1
                    val updatedStatus = if (
                        report.status == HandlingStatus.DILAPORKAN && updatedCount >= 3
                    ) {
                        HandlingStatus.DIVERIFIKASI
                    } else {
                        report.status
                    }
                    val updatedNote = if (updatedStatus != report.status) {
                        updatedStatus.summaryText
                    } else {
                        report.statusNote
                    }
                    report.copy(
                        confirmationCount = updatedCount,
                        confirmedByUids = report.confirmedByUids + uid,
                        status = updatedStatus,
                        statusNote = updatedNote
                    )
                }
            }
        }
        return didConfirm
    }

    override fun updateReportStatus(
        reportId: String,
        newStatus: HandlingStatus,
        volunteerName: String
    ): Boolean {
        var didUpdate = false
        _reports.update { currentList ->
            currentList.map { report ->
                if (report.id != reportId) {
                    report
                } else {
                    didUpdate = true
                    val note = when (newStatus) {
                        HandlingStatus.RELAWAN_MENUJU -> "$volunteerName menuju lokasi"
                        HandlingStatus.SELESAI -> "Ditangani selesai oleh $volunteerName"
                        else -> newStatus.summaryText
                    }
                    report.copy(
                        status = newStatus,
                        statusNote = note,
                        assignedVolunteer = volunteerName
                    )
                }
            }
        }
        return didUpdate
    }

    override fun addReport(
        title: String,
        locationName: String,
        description: String,
        categories: List<ReportCategory>
    ): EmergencyReport {
        val assessment = TriageRuleEngine.evaluate(categories, "$title $description")
        val nextNum = 207 + _reports.value.size
        val newReport = EmergencyReport(
            id = "SS-$nextNum",
            title = title.ifBlank { "Laporan Kondisi Darurat Warga" },
            description = "Lokasi: ${locationName.ifBlank { "Sekitar Yogyakarta" }}. ${description.ifBlank { "Membutuhkan bantuan dan pengecekan petugas." }}",
            locationName = locationName.ifBlank { "Yogyakarta" },
            latitude = -7.7956,
            longitude = 110.3695,
            distanceLabel = "150 m",
            reportedTimeAgo = "Baru saja",
            priority = assessment.priority,
            triageScore = assessment.score,
            categories = categories.ifEmpty { listOf(ReportCategory.EVAKUASI) },
            status = HandlingStatus.DILAPORKAN,
            statusNote = HandlingStatus.DILAPORKAN.summaryText,
            imageUrl = null,
            confirmationCount = 1,
            confirmedByUids = setOf(_session.value.uid)
        )
        _reports.update { listOf(newReport) + it }
        return newReport
    }

    override suspend fun refreshBmkgQuake() {
        val fetched = BmkgRemoteDataSource.fetchLatestQuakeSafe(fallback = _latestQuake.value)
        _latestQuake.value = fetched
    }

    companion object {
        const val DEFAULT_YOGYAKARTA_LAT = -7.7956
        const val DEFAULT_YOGYAKARTA_LNG = 110.3695

        private fun seedReports(): List<EmergencyReport> = listOf(
            EmergencyReport(
                id = "SS-204",
                title = "Krisis Air Bersih & Ibu Hamil Kontraksi di Pengungsian",
                description = "Lokasi: Balai RW 04, Desa Trimulyo, Bantul. Akses jalan tergenang setinggi lutut, terdapat 1 ibu hamil usia 38 minggu mengalami kontraksi teratur.",
                locationName = "Balai RW 04, Desa Trimulyo, Bantul",
                latitude = -7.7858,
                longitude = 110.3605,
                distanceLabel = "400 m",
                reportedTimeAgo = "4 menit lalu",
                priority = ReportPriority.KRITIS,
                triageScore = 92,
                categories = listOf(ReportCategory.MATERNAL_LUKA, ReportCategory.AIR_SANITASI),
                status = HandlingStatus.RELAWAN_MENUJU,
                statusNote = "Relawan PMI menuju lokasi",
                imageUrl = "https://images.unsplash.com/photo-1547683905-f686c993aae5?auto=format&fit=crop&w=900&q=80",
                confirmationCount = 12,
                assignedVolunteer = "Relawan PMI"
            ),
            EmergencyReport(
                id = "SS-205",
                title = "Genangan Air & Potensi Diare di Pos Pengungsian",
                description = "Lokasi: Balai RT 03, Mantrijeron, Yogyakarta. Saluran air bersih terganggu sejak pagi dan 4 warga mengeluhkan gejala diare ringan.",
                locationName = "Balai RT 03, Mantrijeron, Yogyakarta",
                latitude = -7.7975,
                longitude = 110.3790,
                distanceLabel = "950 m",
                reportedTimeAgo = "18 menit lalu",
                priority = ReportPriority.SEDANG,
                triageScore = 68,
                categories = listOf(ReportCategory.AIR_SANITASI, ReportCategory.WABAH),
                status = HandlingStatus.DIVERIFIKASI,
                statusNote = "Laporan terverifikasi • Menunggu penugasan",
                imageUrl = "https://images.unsplash.com/photo-1583258292688-d0213dc5a3a8?auto=format&fit=crop&w=900&q=80",
                confirmationCount = 5
            ),
            EmergencyReport(
                id = "SS-206",
                title = "Lonjakan Demam Anak & Kebutuhan Oralit",
                description = "Lokasi: Pendopo Kotagede, Yogyakarta. Beberapa balita mengalami demam dan butuh pemeriksaan nakes serta tambahan stok oralit.",
                locationName = "Pendopo Kotagede, Yogyakarta",
                latitude = -7.8055,
                longitude = 110.3725,
                distanceLabel = "1,4 km",
                reportedTimeAgo = "27 menit lalu",
                priority = ReportPriority.SEDANG,
                triageScore = 62,
                categories = listOf(ReportCategory.WABAH),
                status = HandlingStatus.DILAPORKAN,
                statusNote = "Menunggu verifikasi warga / relawan",
                imageUrl = null,
                confirmationCount = 2
            )
        )

        private fun seedPoskos(): List<Posko> = listOf(
            Posko(
                id = "POSKO-01",
                shortName = "Posko Tegalrejo",
                name = "Puskesmas & Posko Kesehatan Tegalrejo",
                facilityType = "Puskesmas + Tenda Medis",
                isActiveSafe = true,
                addressAndNote = "Jl. Magelang KM 4, Tegalrejo, Yogyakarta. Bangunan lolos inspeksi struktur pascagempa dan listrik cadangan aktif.",
                latitude = -7.7992,
                longitude = 110.3608,
                updatedTimeAgo = "Diperbarui 8 menit lalu",
                distanceLabel = "1,2 km",
                medicalStaffCount = 4,
                waterStatus = SupplyStatus.CUKUP,
                medicineStatus = SupplyStatus.MENIPIS,
                currentOccupancy = 68,
                maxCapacity = 100,
                services = listOf(
                    "Triase 24 Jam",
                    "Persalinan Darurat",
                    "Perawatan Luka",
                    "Oralit & Sanitasi"
                ),
                imageUrl = "https://images.unsplash.com/photo-1587351021759-3e566b6af7cc?auto=format&fit=crop&w=900&q=80"
            ),
            Posko(
                id = "POSKO-02",
                shortName = "Posko Gondokusuman",
                name = "Posko Kesehatan & Tenda Medis Gondokusuman",
                facilityType = "Klinik Pratama + Relawan PMI",
                isActiveSafe = true,
                addressAndNote = "Jl. Solo KM 2, Gondokusuman, Yogyakarta. Akses ambulans lancar, pasokan air bersih dan obat dasar tersedia.",
                latitude = -7.7862,
                longitude = 110.3802,
                updatedTimeAgo = "Diperbarui 15 menit lalu",
                distanceLabel = "1,8 km",
                medicalStaffCount = 6,
                waterStatus = SupplyStatus.CUKUP,
                medicineStatus = SupplyStatus.CUKUP,
                currentOccupancy = 42,
                maxCapacity = 100,
                services = listOf(
                    "Triase 24 Jam",
                    "Pemeriksaan Umum",
                    "Perawatan Luka",
                    "Distribusi Obat Dasar"
                ),
                imageUrl = null
            )
        )
    }
}

object SiagaRepositoryProvider {
    val repository: SiagaRepository by lazy { LocalSeederRepository() }
}
