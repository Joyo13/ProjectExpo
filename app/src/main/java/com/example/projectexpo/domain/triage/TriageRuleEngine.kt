package com.example.projectexpo.domain.triage

import com.example.projectexpo.data.model.ReportCategory
import com.example.projectexpo.data.model.ReportPriority

enum class TriageLevel(val badgeText: String, val actionHeadline: String) {
    KRITIS("PRIORITAS KRITIS", "Evakuasi Medis Segera"),
    SEDANG("PRIORITAS SEDANG", "Penanganan Medis Prioritas"),
    RINGAN("PRIORITAS RINGAN", "Pemantauan & Bantuan Dasar")
}

data class TriageFactor(
    val description: String,
    val points: Int
)

data class FirstAidStep(
    val number: Int,
    val title: String,
    val description: String
)

data class TriageEvaluation(
    val level: TriageLevel,
    val totalScore: Int,
    val factors: List<TriageFactor>,
    val firstAidSteps: List<FirstAidStep>,
    val sourceCitation: String = "Sumber Resmi: Kemenkes RI & PMI (2025)"
) {
    fun toReportPriority(): ReportPriority = when (level) {
        TriageLevel.KRITIS -> ReportPriority.KRITIS
        TriageLevel.SEDANG -> ReportPriority.SEDANG
        TriageLevel.RINGAN -> ReportPriority.RENDAH
    }
}

data class FirstAidGuide(
    val title: String,
    val category: ReportCategory,
    val steps: List<String>,
    val warningNote: String,
    val source: String
)

object TriageRuleEngine {

    fun evaluate(
        category: String,
        hasSevereInjury: Boolean,
        hasVulnerableGroup: Boolean,
        isAccessCutOff: Boolean,
        victimsMoreThanFive: Boolean
    ): TriageEvaluation {
        val factors = mutableListOf<TriageFactor>()

        // Bobot kondisi pemberat (Rule-Based)
        if (hasVulnerableGroup) {
            factors += TriageFactor("Kelompok rentan (Ibu hamil/balita/lansia)", 40)
        }
        if (hasSevereInjury) {
            factors += TriageFactor("Indikasi luka berat / perdarahan aktif", 35)
        }
        if (isAccessCutOff) {
            factors += TriageFactor("Akses jalan terputus banjir / longsor", 30)
        }
        if (victimsMoreThanFive) {
            factors += TriageFactor("Jumlah warga terdampak lebih dari 5 orang", 20)
        }

        // Bobot kategori utama
        when (category) {
            "Korban Luka / Maternal" ->
                factors += TriageFactor("Kategori darurat luka / maternal", 22)
            "Wabah / Diare / ISPA" ->
                factors += TriageFactor("Potensi penularan wabah di pengungsian", 20)
            "Krisis Air & Sanitasi" ->
                factors += TriageFactor("Krisis air bersih & sanitasi darurat", 22)
            "Faskes Rusak" ->
                factors += TriageFactor("Gangguan operasional fasilitas kesehatan", 20)
            "Butuh Obat / Pangan" ->
                factors += TriageFactor("Kebutuhan obat dasar / nutrisi mendesak", 16)
            else ->
                factors += TriageFactor("Kebutuhan dukungan psikososial pascabencana", 12)
        }

        val totalScore = factors.sumOf { it.points }.coerceAtMost(100)
        val level = when {
            totalScore >= 75 || (hasSevereInjury && hasVulnerableGroup) -> TriageLevel.KRITIS
            totalScore >= 45 -> TriageLevel.SEDANG
            else -> TriageLevel.RINGAN
        }

        val steps = when (category) {
            "Korban Luka / Maternal" -> listOf(
                FirstAidStep(
                    number = 1,
                    title = "Posisikan Ibu / Korban Miring ke Kiri",
                    description = "Bantu ibu atau korban berbaring miring ke sisi kiri di tempat kering dan hangat untuk menjaga aliran oksigen ke janin dan organ vital."
                ),
                FirstAidStep(
                    number = 2,
                    title = "Siapkan Kain Bersih & Air Matang",
                    description = "Gunakan kain bersih yang kering sebagai alas dan hindari penggunaan air banjir untuk membersihkan luka atau area tubuh."
                ),
                FirstAidStep(
                    number = 3,
                    title = "Catat Jarak Kontraksi & Tanda Bahaya",
                    description = "Jika terjadi perdarahan hebat, sesak napas, atau ketuban pecah, segera hubungi 112 atau sampaikan kepada relawan yang sedang menuju lokasi."
                )
            )

            "Wabah / Diare / ISPA", "Krisis Air & Sanitasi" -> listOf(
                FirstAidStep(
                    number = 1,
                    title = "Berikan Cairan / Oralit Segera",
                    description = "Berikan oralit atau larutan air matang + garam & gula sedikit demi sedikit untuk mencegah dehidrasi pada anak maupun dewasa."
                ),
                FirstAidStep(
                    number = 2,
                    title = "Sterilisasi Air Minum Darurat",
                    description = "Rebus air hingga mendidih penuh minimal 1–3 menit sebelum diminum atau digunakan mencuci peralatan makan."
                ),
                FirstAidStep(
                    number = 3,
                    title = "Isolasi Sanitasi & Cuci Tangan",
                    description = "Jauhkan area buang air dari sumber air bersih, cuci tangan dengan sabun, dan gunakan masker bila muncul gejala batuk/sesak."
                )
            )

            "Faskes Rusak", "Butuh Obat / Pangan" -> listOf(
                FirstAidStep(
                    number = 1,
                    title = "Prioritaskan Kelompok Rentan",
                    description = "Dahulukan akses obat rutin (hipertensi, diabetes, asma), makanan bayi, dan air minum bersih bagi balita, ibu hamil, serta lansia."
                ),
                FirstAidStep(
                    number = 2,
                    title = "Catat Daftar Obat & Alergi",
                    description = "Siapkan catatan dosis obat rutin atau riwayat alergi obat agar relawan medis dapat menyalurkan pengganti yang aman."
                ),
                FirstAidStep(
                    number = 3,
                    title = "Arahkan Rujukan ke Posko Aktif",
                    description = "Gunakan Peta Siaga untuk melihat posko atau puskesmas aktif terdekat yang memiliki stok obat dan tenaga kesehatan."
                )
            )

            else -> listOf(
                FirstAidStep(
                    number = 1,
                    title = "Amankan Penyintas ke Area Tenang",
                    description = "Dampingi penyintas menuju titik kumpul atau tenda aman yang kering, terang, dan jauh dari potensi bahaya susulan."
                ),
                FirstAidStep(
                    number = 2,
                    title = "Dengarkan Tanpa Memaksa",
                    description = "Berikan dukungan emosional dasar (Psychological First Aid): dengarkan keluhan dengan tenang, bantu atur napas, dan jaga privasi."
                ),
                FirstAidStep(
                    number = 3,
                    title = "Hubungkan dengan Keluarga & Posko",
                    description = "Gunakan menu Selamat & Cari Keluarga untuk memberi kabar aman serta berkoordinasi dengan tim dukungan psikososial PMI."
                )
            )
        }

        return TriageEvaluation(
            level = level,
            totalScore = totalScore,
            factors = factors,
            firstAidSteps = steps
        )
    }

    fun mapFormCategoryToReportCategories(
        category: String,
        isAccessCutOff: Boolean
    ): List<ReportCategory> {
        val list = mutableListOf<ReportCategory>()
        when (category) {
            "Korban Luka / Maternal" -> list += ReportCategory.MATERNAL_LUKA
            "Krisis Air & Sanitasi" -> list += ReportCategory.AIR_SANITASI
            "Wabah / Diare / ISPA" -> list += ReportCategory.WABAH
            "Faskes Rusak", "Butuh Obat / Pangan" -> list += ReportCategory.EVAKUASI
            else -> list += ReportCategory.EVAKUASI
        }
        if (isAccessCutOff && ReportCategory.EVAKUASI !in list) {
            list += ReportCategory.EVAKUASI
        }
        return list.distinct()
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
