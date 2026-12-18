package com.example.projectexpo.domain.triage

import com.example.projectexpo.data.model.ReportCategory
import com.example.projectexpo.data.model.ReportPriority

data class TriageAssessment(
    val priority: ReportPriority,
    val score: Int,
    val reason: String
)

data class FirstAidGuide(
    val title: String,
    val category: ReportCategory,
    val steps: List<String>,
    val warningNote: String,
    val source: String
)

object TriageRuleEngine {

    fun evaluate(
        categories: List<ReportCategory>,
        description: String
    ): TriageAssessment {
        val text = description.lowercase()
        var score = 40

        if (ReportCategory.MATERNAL_LUKA in categories) score += 35
        if (ReportCategory.AIR_SANITASI in categories) score += 15
        if (ReportCategory.WABAH in categories) score += 20
        if (ReportCategory.EVAKUASI in categories) score += 20

        val criticalKeywords = listOf(
            "hamil", "kontraksi", "melahirkan", "pendarahan",
            "pingsan", "sesak", "luka berat", "terjebak", "lansia"
        )
        if (criticalKeywords.any { it in text }) {
            score += 20
        }

        val clamped = score.coerceIn(20, 99)
        return when {
            clamped >= 80 -> TriageAssessment(
                priority = ReportPriority.KRITIS,
                score = clamped,
                reason = "Terdapat indikator medis darurat atau kelompok rentan yang membutuhkan respons segera."
            )
            clamped >= 55 -> TriageAssessment(
                priority = ReportPriority.SEDANG,
                score = clamped,
                reason = "Membutuhkan koordinasi relawan dan pemantauan kondisi lapangan."
            )
            else -> TriageAssessment(
                priority = ReportPriority.RENDAH,
                score = clamped,
                reason = "Laporan informasi umum untuk pemetaan kebutuhan wilayah."
            )
        }
    }

    fun getGuidesForCategories(categories: List<ReportCategory>): List<FirstAidGuide> {
        val targets = categories.ifEmpty { listOf(ReportCategory.MATERNAL_LUKA) }
        return targets.distinct().map { getGuide(it) }
    }

    fun getGuide(category: ReportCategory): FirstAidGuide = when (category) {
        ReportCategory.MATERNAL_LUKA -> FirstAidGuide(
            title = "P3K Maternal Darurat & Korban Luka",
            category = ReportCategory.MATERNAL_LUKA,
            steps = listOf(
                "Baringkan ibu hamil miring ke kiri di tempat kering, bersih, dan hangat agar aliran darah tetap lancar.",
                "Catat jarak waktu antar kontraksi dan siapkan kain bersih, handuk kering, serta air matang.",
                "Jika ada luka terbuka, cuci tangan terlebih dahulu, bilas luka dengan air bersih, lalu tekan lembut dengan kasa/kain bersih untuk menghentikan perdarahan.",
                "Jangan memberi obat minum tanpa arahan bidan, dokter, atau tenaga kesehatan."
            ),
            warningNote = "Segera hubungi 112 / 119 jika terjadi perdarahan hebat, ketuban pecah berwarna kehijauan, kejang, atau penurunan kesadaran.",
            source = "Pedoman Krisis Kesehatan Kemenkes RI & PMI"
        )

        ReportCategory.AIR_SANITASI -> FirstAidGuide(
            title = "Penanganan Krisis Air Bersih & Sanitasi Darurat",
            category = ReportCategory.AIR_SANITASI,
            steps = listOf(
                "Gunakan hanya air kemasan tersegel atau air yang telah direbus hingga mendidih penuh minimal 1–3 menit untuk minum.",
                "Simpan air bersih di wadah tertutup rapat dan hindari mencelupkan tangan langsung ke wadah air.",
                "Jika muncul diare pada anak atau dewasa, segera berikan larutan oralit secara bertahap untuk mencegah dehidrasi.",
                "Cuci tangan dengan sabun atau cairan antiseptik setelah kontak dengan air banjir dan sebelum makan."
            ),
            warningNote = "Waspadai tanda dehidrasi berat (lemas ekstrem, mata cekung, tidak buang air kecil > 6 jam) dan segera bawa ke Posko Kesehatan.",
            source = "Kemenkes RI — Sanitasi Darurat Bencana"
        )

        ReportCategory.WABAH -> FirstAidGuide(
            title = "Pencegahan Penularan & Penanganan Awal Wabah",
            category = ReportCategory.WABAH,
            steps = listOf(
                "Pisahkan sementara warga dengan demam tinggi, diare akut, atau batuk berat di area pengungsian yang berventilasi baik.",
                "Pastikan asupan cairan cukup (air matang/oralit) dan kompres hangat jika terjadi demam.",
                "Gunakan masker medis atau kain bersih bagi penderita gejala pernapasan dan pendampingnya.",
                "Laporkan segera ke nakes posko jika ditemukan 2 atau lebih warga dengan gejala serupa dalam satu tenda."
            ),
            warningNote = "Jangan menunda rujukan medis jika demam disertai ruam, kejang, muntah terus-menerus, atau sesak napas.",
            source = "Panduan Surveilans & Respons Cepat Kemenkes RI"
        )

        ReportCategory.EVAKUASI -> FirstAidGuide(
            title = "Keselamatan Evakuasi & Pertolongan Awal",
            category = ReportCategory.EVAKUASI,
            steps = listOf(
                "Prioritaskan evakuasi kelompok rentan: ibu hamil, balita, lansia, dan penyandang disabilitas.",
                "Hindari melewati genangan air berarus deras atau area dekat tiang listrik dan bangunan retak.",
                "Bawa obat rutin pribadi, air minum, senter, serta identitas diri dalam tas tahan air.",
                "Tandai lokasi aman dan laporkan jumlah anggota kelompok kepada petugas posko terdekat."
            ),
            warningNote = "Utamakan keselamatan penolong. Hubungi 112 / SAR 115 jika akses tertutup total atau berarus deras.",
            source = "PMI & BNPB — Panduan Kesiapsiagaan"
        )
    }
}
