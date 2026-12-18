package com.example.projectexpo.data.model

enum class FactVerdict(val listBadge: String, val detailBadge: String) {
    HOAKS("• HOAKS", "● HOAKS TERKONFIRMASI"),
    FAKTA("✓ FAKTA TERVERIFIKASI", "✓ FAKTA TERVERIFIKASI")
}

data class FactCheckItem(
    val id: String,
    val verdict: FactVerdict,
    val category: String,
    val headline: String,
    val summary: String,
    val medicalExplanation: String,
    val actionStepsTitle: String,
    val actionSteps: List<String>,
    val authority: String,
    val scientificRef: String,
    val verifiedDate: String,
    val updatedAgo: String,
    val sourceUrl: String
)
