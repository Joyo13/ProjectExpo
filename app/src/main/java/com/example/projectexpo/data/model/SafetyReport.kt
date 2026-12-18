package com.example.projectexpo.data.model

enum class SafetyReportType {
    MISSING,
    SAFE
}

enum class SafetyStatus(val badgeLabel: String) {
    BELUM_DITEMUKAN("BELUM DITEMUKAN"),
    DITEMUKAN_AMAN("DITEMUKAN AMAN"),
    TERDATA_SELAMAT("TERDATA SELAMAT")
}

data class SafetyReport(
    val id: String,
    val type: SafetyReportType,
    val name: String,
    val age: Int?,
    val ageGenderLabel: String? = null,
    val reporterPhone: String? = null,
    val photoUri: String?,
    val lastLocation: String,
    val description: String,
    val status: SafetyStatus,
    val reportedBy: String,
    val timestampText: String
) {
    val displayNameWithAge: String
        get() = when {
            age != null && age > 0 -> "$name ($age th)"
            !ageGenderLabel.isNullOrBlank() -> "$name ($ageGenderLabel)"
            else -> name
        }
}
