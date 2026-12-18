package com.example.projectexpo.data.model

import com.example.projectexpo.domain.triage.TriageEvaluation

enum class ReportPriority(val label: String, val badgeLabel: String) {
    KRITIS("Kritis", "PRIORITAS KRITIS"),
    SEDANG("Sedang", "PRIORITAS SEDANG"),
    RENDAH("Rendah", "PRIORITAS RENDAH")
}

enum class ReportCategory(val label: String) {
    MATERNAL_LUKA("Korban Luka / Maternal"),
    AIR_SANITASI("Air & Sanitasi"),
    WABAH("Wabah"),
    EVAKUASI("Evakuasi & Akses")
}

enum class HandlingStatus(val stepIndex: Int, val shortLabel: String, val summaryText: String) {
    DILAPORKAN(0, "Dilaporkan", "Menunggu verifikasi warga / relawan"),
    DIVERIFIKASI(1, "Diverifikasi", "Laporan terverifikasi • Menunggu penugasan"),
    RELAWAN_MENUJU(2, "Relawan Menuju", "Relawan PMI menuju lokasi"),
    SELESAI(3, "Selesai", "Penanganan lapangan selesai")
}

data class EmergencyReport(
    val id: String,
    val title: String,
    val description: String,
    val locationName: String,
    val latitude: Double,
    val longitude: Double,
    val distanceLabel: String,
    val reportedTimeAgo: String,
    val priority: ReportPriority,
    val triageScore: Int,
    val categories: List<ReportCategory>,
    val status: HandlingStatus,
    val statusNote: String,
    val imageUrl: String?,
    val confirmationCount: Int,
    val confirmedByUids: Set<String> = emptySet(),
    val assignedVolunteer: String? = null,
    val triageEvaluation: TriageEvaluation? = null
) {
    fun isConfirmedBy(uid: String): Boolean = confirmedByUids.contains(uid)
}
