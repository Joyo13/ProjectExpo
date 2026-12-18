package com.example.projectexpo.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.projectexpo.ui.theme.CardBorder
import com.example.projectexpo.ui.theme.InfoBlue
import com.example.projectexpo.ui.theme.InfoBlueSoft
import com.example.projectexpo.ui.theme.InkDark
import com.example.projectexpo.ui.theme.InkMuted
import com.example.projectexpo.ui.theme.ProjectExpoTheme
import com.example.projectexpo.ui.theme.SurfaceCard
import com.example.projectexpo.ui.theme.TriageAmber
import com.example.projectexpo.ui.theme.TriageAmberSoft
import com.example.projectexpo.ui.theme.TriageGreen
import com.example.projectexpo.ui.theme.TriageGreenSoft
import com.example.projectexpo.ui.theme.TriageRed
import com.example.projectexpo.ui.theme.TriageRedSoft

private data class DummyFactItem(
    val title: String,
    val summary: String,
    val badge: String,
    val badgeTextColor: Color,
    val badgeBgColor: Color,
    val source: String
)

private data class DummyGuideItem(
    val title: String,
    val detail: String
)

private val dummyFactItems = listOf(
    DummyFactItem(
        title = "Kabar Bendungan Utama Jebol Hari Ini",
        summary = "Informasi yang beredar tidak benar. Pintu air dalam kondisi terkendali sesuai pemantauan resmi.",
        badge = "HOAKS",
        badgeTextColor = TriageRed,
        badgeBgColor = TriageRedSoft,
        source = "Klarifikasi BPBD • Dummy"
    ),
    DummyFactItem(
        title = "Posko Kesehatan Puskesmas Buka 24 Jam",
        summary = "Layanan darurat dan distribusi obat dasar tersedia tanpa dipungut biaya bagi warga terdampak.",
        badge = "TERVERIFIKASI",
        badgeTextColor = TriageGreen,
        badgeBgColor = TriageGreenSoft,
        source = "Dinas Kesehatan • Dummy"
    ),
    DummyFactItem(
        title = "Jadwal Pengalihan Arus Jalan Protokol",
        summary = "Masih menunggu pembaruan resmi dari petugas lapangan terkait pembukaan kembali jalur.",
        badge = "PERLU CEK",
        badgeTextColor = TriageAmber,
        badgeBgColor = TriageAmberSoft,
        source = "Info Lapangan • Dummy"
    )
)

private val dummyGuides = listOf(
    DummyGuideItem(
        title = "Checklist Tas Siaga Darurat",
        detail = "Air minum, obat pribadi, senter, dokumen penting, dan powerbank dalam wadah kedap air."
    ),
    DummyGuideItem(
        title = "Pertolongan Pertama Luka Ringan",
        detail = "Cuci tangan, bersihkan luka dengan air mengalir, tekan lembut jika berdarah, lalu tutup dengan kasa bersih."
    ),
    DummyGuideItem(
        title = "Nomor Darurat Nasional",
        detail = "Layanan Darurat Terpadu: 112 • Ambulans/Medis: 119 • SAR: 115."
    )
)

@Composable
fun CekFaktaScreen(
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Cek Fakta & Klarifikasi",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = InkDark
                )
                Text(
                    text = "Daftar informasi terverifikasi dan klarifikasi isu lapangan (data dummy).",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
        }

        items(dummyFactItems) { item ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = item.badgeBgColor,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = item.badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = item.badgeTextColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = item.source,
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted
                        )
                    }

                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = InkDark
                    )
                    Text(
                        text = item.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                }
            }
        }

        item {
            Text(
                text = "Panduan Siaga Singkat",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = InkDark,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(dummyGuides) { guide ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = InfoBlueSoft,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = guide.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = InfoBlue
                    )
                    Text(
                        text = guide.detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkDark
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CekFaktaScreenPreview() {
    ProjectExpoTheme {
        CekFaktaScreen()
    }
}
