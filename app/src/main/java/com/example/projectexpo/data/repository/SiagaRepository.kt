package com.example.projectexpo.data.repository

import com.example.projectexpo.data.model.BmkgQuake
import com.example.projectexpo.data.model.EmergencyReport
import com.example.projectexpo.data.model.FactCheckItem
import com.example.projectexpo.data.model.FactVerdict
import com.example.projectexpo.data.model.HandlingStatus
import com.example.projectexpo.data.model.Posko
import com.example.projectexpo.data.model.ReportCategory
import com.example.projectexpo.data.model.ReportPriority
import com.example.projectexpo.data.model.SafetyReport
import com.example.projectexpo.data.model.SafetyReportType
import com.example.projectexpo.data.model.SafetyStatus
import com.example.projectexpo.data.model.SupplyStatus
import com.example.projectexpo.data.model.UserRole
import com.example.projectexpo.data.model.UserSession
import com.example.projectexpo.data.remote.BmkgRemoteDataSource
import com.example.projectexpo.domain.triage.TriageRuleEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicInteger

interface SiagaRepository {
    val session: StateFlow<UserSession>
    val reports: StateFlow<List<EmergencyReport>>
    val poskos: StateFlow<List<Posko>>
    val latestQuake: StateFlow<BmkgQuake>
    val safetyReports: StateFlow<List<SafetyReport>>
    val userSafePosko: StateFlow<String?>
    val factCheckItems: StateFlow<List<FactCheckItem>>
    val isVolunteerAvailable: StateFlow<Boolean>

    fun toggleVolunteerAvailability(): Boolean

    fun loginAsGuest(): UserSession
    fun loginAsVolunteer(emailOrPhone: String, password: String, orgCode: String): Result<UserSession>
    fun loginAsResident(emailOrPhone: String, password: String): Result<UserSession>
    fun loginWithGoogleDemo(): UserSession

    fun getReportById(reportId: String): EmergencyReport?
    fun getPoskoById(poskoId: String): Posko?

    fun confirmReport(reportId: String, uid: String): Boolean
    fun updateReportStatus(reportId: String, newStatus: HandlingStatus, volunteerName: String): Boolean
    fun addReport(
        category: String,
        hasSevereInjury: Boolean,
        hasVulnerableGroup: Boolean,
        isAccessCutOff: Boolean,
        victimsMoreThanFive: Boolean,
        photoUri: String?,
        latitude: Double,
        longitude: Double,
        address: String,
        notes: String
    ): EmergencyReport

    fun markUserSafe(name: String, poskoName: String, note: String): SafetyReport
    fun addMissingPerson(
        name: String,
        age: Int?,
        ageGenderLabel: String? = null,
        lastLocation: String,
        description: String,
        reporterPhone: String? = null,
        photoUri: String?
    ): SafetyReport
    fun markPersonFound(reportId: String, foundLocation: String): Boolean

    suspend fun refreshBmkgQuake()
}

class LocalSeederRepository : SiagaRepository {

    private val nextTicketCounter = AtomicInteger(205)
    private val nextSafetyCounter = AtomicInteger(100)

    private val _session = MutableStateFlow(UserSession())
    override val session: StateFlow<UserSession> = _session.asStateFlow()

    private val _reports = MutableStateFlow(seedReports())
    override val reports: StateFlow<List<EmergencyReport>> = _reports.asStateFlow()

    private val _poskos = MutableStateFlow(seedPoskos())
    override val poskos: StateFlow<List<Posko>> = _poskos.asStateFlow()

    private val _latestQuake = MutableStateFlow(BmkgQuake.FALLBACK)
    override val latestQuake: StateFlow<BmkgQuake> = _latestQuake.asStateFlow()

    private val _safetyReports = MutableStateFlow(seedSafetyReports())
    override val safetyReports: StateFlow<List<SafetyReport>> = _safetyReports.asStateFlow()

    private val _userSafePosko = MutableStateFlow<String?>(null)
    override val userSafePosko: StateFlow<String?> = _userSafePosko.asStateFlow()

    private val _factCheckItems = MutableStateFlow(seedFactChecks())
    override val factCheckItems: StateFlow<List<FactCheckItem>> = _factCheckItems.asStateFlow()

    private val _isVolunteerAvailable = MutableStateFlow(true)
    override val isVolunteerAvailable: StateFlow<Boolean> = _isVolunteerAvailable.asStateFlow()

    override fun toggleVolunteerAvailability(): Boolean {
        val next = !_isVolunteerAvailable.value
        _isVolunteerAvailable.value = next
        return next
    }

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
        category: String,
        hasSevereInjury: Boolean,
        hasVulnerableGroup: Boolean,
        isAccessCutOff: Boolean,
        victimsMoreThanFive: Boolean,
        photoUri: String?,
        latitude: Double,
        longitude: Double,
        address: String,
        notes: String
    ): EmergencyReport {
        val evaluation = TriageRuleEngine.evaluate(
            category = category,
            hasSevereInjury = hasSevereInjury,
            hasVulnerableGroup = hasVulnerableGroup,
            isAccessCutOff = isAccessCutOff,
            victimsMoreThanFive = victimsMoreThanFive
        )
        val ticketNumber = nextTicketCounter.getAndIncrement()
        val mappedCategories = TriageRuleEngine.mapFormCategoryToReportCategories(
            category = category,
            isAccessCutOff = isAccessCutOff
        )
        val cleanNotes = notes.trim()
        val title = if (cleanNotes.isNotBlank()) {
            "$category — ${cleanNotes.take(48)}"
        } else {
            "$category di ${address.substringBefore(",")}"
        }
        val fullDescription = buildString {
            append("Lokasi: $address.")
            if (cleanNotes.isNotBlank()) {
                append(" $cleanNotes")
            } else {
                append(" Dilaporkan melalui Form Lapor Darurat dengan skor triase ${evaluation.totalScore}/100.")
            }
        }

        // Keep map pin visible near Yogyakarta viewport if GPS fallback was Bantul
        val pinLat = if (latitude in -7.83..-7.76) latitude else -7.7932
        val pinLng = if (longitude in 110.33..110.41) longitude else 110.3698

        val newReport = EmergencyReport(
            id = "SS-$ticketNumber",
            title = title,
            description = fullDescription,
            locationName = address,
            latitude = pinLat,
            longitude = pinLng,
            distanceLabel = "120 m",
            reportedTimeAgo = "Baru saja",
            priority = evaluation.toReportPriority(),
            triageScore = evaluation.totalScore,
            categories = mappedCategories,
            status = HandlingStatus.DILAPORKAN,
            statusNote = "Laporan baru terkirim • Menunggu respons relawan",
            imageUrl = photoUri,
            confirmationCount = 1,
            confirmedByUids = setOf(_session.value.uid),
            triageEvaluation = evaluation
        )

        _reports.update { listOf(newReport) + it }
        return newReport
    }

    override fun markUserSafe(name: String, poskoName: String, note: String): SafetyReport {
        val cleanName = name.trim().ifBlank { _session.value.displayName }
        val cleanPosko = poskoName.trim().ifBlank { "Posko Kesehatan Tegalrejo" }
        val cleanNote = note.trim()
        val entry = SafetyReport(
            id = "SAFE-${nextSafetyCounter.getAndIncrement()}",
            type = SafetyReportType.SAFE,
            name = cleanName,
            age = null,
            photoUri = null,
            lastLocation = cleanPosko,
            description = if (cleanNote.isNotBlank()) {
                "Terdata aman di $cleanPosko. $cleanNote"
            } else {
                "Terdata selamat di $cleanPosko dalam kondisi stabil."
            },
            status = SafetyStatus.TERDATA_SELAMAT,
            reportedBy = "Konfirmasi Mandiri",
            timestampText = "Baru saja"
        )
        _userSafePosko.value = cleanPosko
        _safetyReports.update { listOf(entry) + it }
        return entry
    }

    override fun addMissingPerson(
        name: String,
        age: Int?,
        ageGenderLabel: String?,
        lastLocation: String,
        description: String,
        reporterPhone: String?,
        photoUri: String?
    ): SafetyReport {
        val cleanName = name.trim().ifBlank { "Warga Tanpa Nama" }
        val cleanLocation = lastLocation.trim().ifBlank { "Area pengungsian sekitar Yogyakarta" }
        val cleanDesc = description.trim()
        val parsedAge = age ?: Regex("\\d+").find(ageGenderLabel.orEmpty())?.value?.toIntOrNull()
        val entry = SafetyReport(
            id = "MISS-${nextSafetyCounter.getAndIncrement()}",
            type = SafetyReportType.MISSING,
            name = cleanName,
            age = parsedAge,
            ageGenderLabel = ageGenderLabel?.trim()?.ifBlank { null },
            reporterPhone = reporterPhone?.trim()?.ifBlank { null },
            photoUri = photoUri,
            lastLocation = cleanLocation,
            description = if (cleanDesc.isNotBlank()) {
                "Terakhir terlihat di $cleanLocation. $cleanDesc"
            } else {
                "Terakhir terlihat di $cleanLocation. Mohon hubungi posko jika melihat."
            },
            status = SafetyStatus.BELUM_DITEMUKAN,
            reportedBy = "Dilaporkan keluarga",
            timestampText = "Baru saja"
        )
        _safetyReports.update { listOf(entry) + it }
        return entry
    }

    override fun markPersonFound(reportId: String, foundLocation: String): Boolean {
        var updated = false
        val cleanLoc = foundLocation.trim().ifBlank { "Posko Kesehatan Tegalrejo" }
        _safetyReports.update { list ->
            list.map { item ->
                if (item.id != reportId) {
                    item
                } else {
                    updated = true
                    item.copy(
                        status = SafetyStatus.DITEMUKAN_AMAN,
                        lastLocation = cleanLoc,
                        description = "Terdata aman di $cleanLoc berdasarkan laporan warga/relawan.",
                        reportedBy = "Terverifikasi Warga",
                        timestampText = "Baru saja"
                    )
                }
            }
        }
        return updated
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
                assignedVolunteer = "Relawan PMI",
                triageEvaluation = TriageRuleEngine.evaluate(
                    category = "Korban Luka / Maternal",
                    hasSevereInjury = false,
                    hasVulnerableGroup = true,
                    isAccessCutOff = true,
                    victimsMoreThanFive = false
                )
            ),
            EmergencyReport(
                id = "SS-203",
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
                id = "SS-202",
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

        private fun seedSafetyReports(): List<SafetyReport> = listOf(
            SafetyReport(
                id = "MISS-01",
                type = SafetyReportType.MISSING,
                name = "Siti Aminah",
                age = 54,
                photoUri = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&w=300&q=80",
                lastLocation = "Pasar Trimulyo, Bantul",
                description = "Terakhir terlihat di Pasar Trimulyo, mengenakan kerudung cokelat muda.",
                status = SafetyStatus.BELUM_DITEMUKAN,
                reportedBy = "Dilaporkan keluarga",
                timestampText = "25 menit lalu"
            ),
            SafetyReport(
                id = "MISS-02",
                type = SafetyReportType.MISSING,
                name = "Budi Santoso",
                age = 42,
                photoUri = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=300&q=80",
                lastLocation = "Posko Kesehatan Tegalrejo",
                description = "Terdata di Posko Kesehatan Tegalrejo dalam kondisi stabil dan sadar.",
                status = SafetyStatus.DITEMUKAN_AMAN,
                reportedBy = "Terverifikasi Nakes",
                timestampText = "10 menit lalu"
            ),
            SafetyReport(
                id = "MISS-03",
                type = SafetyReportType.MISSING,
                name = "Rina Kusuma",
                age = 8,
                photoUri = "https://images.unsplash.com/photo-1503454537195-1dcabb73ffb9?auto=format&fit=crop&w=300&q=80",
                lastLocation = "Tenda Ramah Anak Lapangan Bantul",
                description = "Bersama petugas PMI di Tenda Ramah Anak Lapangan Bantul, kondisi baik.",
                status = SafetyStatus.DITEMUKAN_AMAN,
                reportedBy = "Terverifikasi PMI",
                timestampText = "14 menit lalu"
            ),
            SafetyReport(
                id = "SAFE-01",
                type = SafetyReportType.SAFE,
                name = "Ahmad Fauzi",
                age = 34,
                photoUri = null,
                lastLocation = "Posko Kesehatan Tegalrejo",
                description = "Berada bersama istri dan 2 anak di Posko Kesehatan Tegalrejo dalam keadaan aman.",
                status = SafetyStatus.TERDATA_SELAMAT,
                reportedBy = "Konfirmasi Mandiri",
                timestampText = "12 menit lalu"
            ),
            SafetyReport(
                id = "SAFE-02",
                type = SafetyReportType.SAFE,
                name = "Dewi Lestari",
                age = 29,
                photoUri = null,
                lastLocation = "Posko Gondokusuman",
                description = "Sudah terevakuasi ke Posko Gondokusuman, kebutuhan air minum dan tenda terpenuhi.",
                status = SafetyStatus.TERDATA_SELAMAT,
                reportedBy = "Terverifikasi PMI",
                timestampText = "22 menit lalu"
            ),
            SafetyReport(
                id = "SAFE-03",
                type = SafetyReportType.SAFE,
                name = "Hendra Wijaya",
                age = 61,
                photoUri = null,
                lastLocation = "Posko Kesehatan Tegalrejo",
                description = "Telah mendapat pemeriksaan tekanan darah oleh nakes di Posko Tegalrejo, kondisi stabil.",
                status = SafetyStatus.TERDATA_SELAMAT,
                reportedBy = "Terverifikasi Nakes",
                timestampText = "35 menit lalu"
            )
        )

        private fun seedFactChecks(): List<FactCheckItem> = listOf(
            FactCheckItem(
                id = "FACT-01",
                verdict = FactVerdict.HOAKS,
                category = "Cek Obat/Air",
                headline = "Air Sumur Banjir Aman Diminum Jika Hanya Disaring Kain atau Diberi Garam",
                summary = "Faktanya: Menyaring kain atau menambahkan garam dapur tidak membunuh bakteri maupun parasit penyebab diare akut.",
                medicalExplanation = "Menyaring air banjir menggunakan kain hanya menahan kotoran kasat mata seperti lumpur dan daun, tetapi tidak dapat menyaring bakteri patogen seperti E. coli, Salmonella, maupun parasit penyebab diare akut dan kolera. Penambahan garam dapur juga tidak mensterilkan air.",
                actionStepsTitle = "Langkah Pengolahan Air Aman:",
                actionSteps = listOf(
                    "Endapkan dan saring kekeruhan kasar terlebih dahulu menggunakan wadah bersih.",
                    "Rebus air hingga mendidih penuh minimal 1–3 menit sebelum diminum.",
                    "Atau gunakan tablet klorin / penjernih air sesuai dosis anjuran petugas posko kesehatan."
                ),
                authority = "Kemenkes RI & BNPB",
                scientificRef = "Pedoman Air Bersih Darurat WHO",
                verifiedDate = "18 Des 2026",
                updatedAgo = "Diperbarui 1 jam lalu",
                sourceUrl = "https://www.kemkes.go.id/"
            ),
            FactCheckItem(
                id = "FACT-02",
                verdict = FactVerdict.FAKTA,
                category = "Hoaks Bencana",
                headline = "Luka terbuka yang terkena air banjir berisiko infeksi tetanus dan leptospirosis",
                summary = "Segera bersihkan luka dengan air bersih mengalir dan sabun, tutup dengan kasa steril, lalu periksakan ke posko medis untuk evaluasi vaksin tetanus.",
                medicalExplanation = "Air banjir sering terkontaminasi lumpur, limbah sanitasi, dan urine hewan pengerat yang membawa bakteri Clostridium tetani (tetanus) serta Leptospira (leptospirosis). Luka kecil sekalipun dapat menjadi pintu masuk infeksi serius bila dibiarkan lembap dan kotor.",
                actionStepsTitle = "Langkah Perawatan Luka Saat Banjir:",
                actionSteps = listOf(
                    "Bilas luka segera menggunakan air bersih mengalir dan sabun lembut.",
                    "Keringkan tepi luka, oleskan antiseptik, dan tutup dengan kasa steril tahan air.",
                    "Kunjungi Posko Kesehatan terdekat bila luka dalam, bernanah, atau muncul demam tinggi."
                ),
                authority = "WHO & Kemenkes RI",
                scientificRef = "Pedoman Pencegahan Tetanus & Leptospirosis Pascabanjir",
                verifiedDate = "18 Des 2026",
                updatedAgo = "Diperbarui 2 jam lalu",
                sourceUrl = "https://www.who.int/"
            ),
            FactCheckItem(
                id = "FACT-03",
                verdict = FactVerdict.HOAKS,
                category = "Cek Obat/Air",
                headline = "Antibiotik Sisa di Rumah Boleh Diminum untuk Mencegah Demam dan Diare Pengungsian",
                summary = "Faktanya: Minum antibiotik tanpa resep dokter tidak mencegah infeksi virus dan justru memicu resistensi obat.",
                medicalExplanation = "Sebagian besar diare akut dan infeksi saluran napas ringan di pengungsian disebabkan oleh virus atau dehidrasi, bukan bakteri yang memerlukan antibiotik. Konsumsi antibiotik sembarangan dapat memperparah gangguan pencernaan dan membuat bakteri kebal obat.",
                actionStepsTitle = "Langkah Aman Mengatasi Diare & Demam:",
                actionSteps = listOf(
                    "Berikan oralit dan air matang sesering mungkin untuk mencegah dehidrasi.",
                    "Gunakan parasetamol sesuai dosis usia bila demam menimbulkan ketidaknyamanan.",
                    "Periksakan ke tenaga kesehatan di Posko Medis sebelum mengonsumsi antibiotik."
                ),
                authority = "Kemenkes RI & BPOM",
                scientificRef = "Panduan Penggunaan Obat Rasional Kemenkes RI",
                verifiedDate = "18 Des 2026",
                updatedAgo = "Diperbarui 3 jam lalu",
                sourceUrl = "https://www.pom.go.id/"
            ),
            FactCheckItem(
                id = "FACT-04",
                verdict = FactVerdict.FAKTA,
                category = "Hoaks Bencana",
                headline = "Masker medis atau N95 dianjurkan saat membersihkan debu reruntuhan dan abu vulkanik",
                summary = "Partikel halus pascagempa dan abu vulkanik dapat mengiritasi saluran napas, terutama bagi anak-anak, lansia, dan penderita asma.",
                medicalExplanation = "Debu beton dari bangunan retak maupun abu vulkanik mengandung partikel halus (PM2.5/PM10) yang mudah terhirup jauh ke paru-paru dan memicu serangan ISPA atau asma akut di area pengungsian.",
                actionStepsTitle = "Perlindungan Pernapasan Darurat:",
                actionSteps = listOf(
                    "Gunakan masker medis berlapis atau N95 yang menutup rapat hidung dan dagu.",
                    "Basahi permukaan berdebu sebelum menyapu agar partikel tidak beterbangan.",
                    "Segera cari layanan medis bila muncul sesak napas, mengi, atau batuk berkepanjangan."
                ),
                authority = "BNPB & Kemenkes RI",
                scientificRef = "Pedoman Kesehatan Pernapasan Darurat Bencana",
                verifiedDate = "18 Des 2026",
                updatedAgo = "Diperbarui 4 jam lalu",
                sourceUrl = "https://www.bnpb.go.id/"
            )
        )
    }
}

object SiagaRepositoryProvider {
    val repository: SiagaRepository by lazy { LocalSeederRepository() }
}
