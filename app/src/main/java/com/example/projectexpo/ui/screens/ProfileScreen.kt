package com.example.projectexpo.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projectexpo.data.model.EmergencyReport
import com.example.projectexpo.data.model.ReportPriority
import com.example.projectexpo.data.model.UserRole
import com.example.projectexpo.data.model.UserSession
import com.example.projectexpo.ui.theme.CardBorder
import com.example.projectexpo.ui.theme.InfoBlue
import com.example.projectexpo.ui.theme.InfoBlueSoft
import com.example.projectexpo.ui.theme.InkDark
import com.example.projectexpo.ui.theme.InkMuted
import com.example.projectexpo.ui.theme.SurfaceBg
import com.example.projectexpo.ui.theme.SurfaceCard
import com.example.projectexpo.ui.theme.TealPrimary
import com.example.projectexpo.ui.theme.TealSoft
import com.example.projectexpo.ui.theme.TriageAmber
import com.example.projectexpo.ui.theme.TriageAmberSoft
import com.example.projectexpo.ui.theme.TriageGreen
import com.example.projectexpo.ui.theme.TriageGreenSoft
import com.example.projectexpo.ui.theme.TriageRed
import com.example.projectexpo.ui.theme.TriageRedSoft
import kotlinx.coroutines.launch

private enum class ProfileSheetType {
    REPORT_HISTORY,
    EMERGENCY_CONTACTS,
    HONCODE_CREDIBILITY,
    MEDICAL_DISCLAIMER,
    HELP_GUIDE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    session: UserSession,
    reports: List<EmergencyReport>,
    userSafePosko: String?,
    onBack: () -> Unit,
    onOpenVolunteerLogin: () -> Unit,
    onLogoutToGuest: () -> Unit,
    onOpenReportDetail: (String) -> Unit,
    onOpenSafetyCheck: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeSheet by rememberSaveable { mutableStateOf<ProfileSheetType?>(null) }

    fun dialNumberSafe(number: String) {
        val ok = try {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
            true
        } catch (_: Exception) {
            false
        }
        if (!ok) {
            scope.launch {
                snackbarHostState.showSnackbar("Tidak dapat membuka aplikasi telepon untuk nomor $number.")
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = SurfaceBg,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Surface(color = SurfaceCard) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onBack),
                            color = Color(0xFFF1F5F9),
                            shape = CircleShape
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Kembali",
                                    tint = InkDark,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Text(
                            text = "Profil & Mode Akses",
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkDark
                        )
                    }
                    HorizontalDivider(color = CardBorder)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hybrid Identity & Access Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = if (session.isVolunteer) InfoBlueSoft else TealSoft,
                            shape = CircleShape,
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (session.isVolunteer) {
                                        Icons.Rounded.VerifiedUser
                                    } else {
                                        Icons.Rounded.Person
                                    },
                                    contentDescription = "Avatar Profil",
                                    tint = if (session.isVolunteer) InfoBlue else TealPrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            val titleText = when (session.role) {
                                UserRole.GUEST_WARGA -> "Mode Tamu (Warga)"
                                UserRole.WARGA_TERDAFTAR -> session.displayName
                                UserRole.RELAWAN -> session.displayName
                            }
                            Text(
                                text = titleText,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkDark
                            )

                            val (pillText, pillBg, pillFg) = when (session.role) {
                                UserRole.GUEST_WARGA -> Triple(
                                    "• Akses Darurat Aktif",
                                    TealSoft,
                                    TealPrimary
                                )
                                UserRole.WARGA_TERDAFTAR -> Triple(
                                    "• Akun Warga Terdaftar",
                                    TriageGreenSoft,
                                    TriageGreen
                                )
                                UserRole.RELAWAN -> Triple(
                                    "• Relawan Terverifikasi • ${session.orgCode ?: "PMI"}",
                                    InfoBlueSoft,
                                    InfoBlue
                                )
                            }

                            Surface(
                                color = pillBg,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = pillText,
                                    color = pillFg,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    if (!session.isVolunteer) {
                        Button(
                            onClick = onOpenVolunteerLogin,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TealPrimary,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Masuk / Verifikasi sebagai Relawan",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                onLogoutToGuest()
                                scope.launch {
                                    snackbarHostState.showSnackbar("Berhasil beralih ke Mode Tamu (Warga).")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, TealPrimary),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TealPrimary)
                        ) {
                            Text(
                                text = "Keluar ke Mode Tamu (Warga)",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Section 1: Aktivitas Saya
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Aktivitas Saya",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkDark
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column {
                        ProfileMenuRow(
                            icon = Icons.Rounded.History,
                            iconTint = TealPrimary,
                            title = "Riwayat Laporan Darurat (${reports.size})",
                            onClick = { activeSheet = ProfileSheetType.REPORT_HISTORY }
                        )
                        HorizontalDivider(
                            color = CardBorder,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )
                        ProfileMenuRow(
                            icon = Icons.Rounded.VerifiedUser,
                            iconTint = TriageGreen,
                            title = if (userSafePosko != null) {
                                "Status Selamat Saya (Aman • $userSafePosko)"
                            } else {
                                "Status Selamat Saya"
                            },
                            onClick = onOpenSafetyCheck
                        )
                        HorizontalDivider(
                            color = CardBorder,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )
                        ProfileMenuRow(
                            icon = Icons.Rounded.Call,
                            iconTint = TriageRed,
                            title = "Kontak Darurat Keluarga (112 / PMI)",
                            onClick = { activeSheet = ProfileSheetType.EMERGENCY_CONTACTS }
                        )
                    }
                }
            }

            // Section 2: Tentang & Kredibilitas
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Tentang & Kredibilitas",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkDark
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column {
                        ProfileMenuRow(
                            icon = Icons.Rounded.VerifiedUser,
                            iconTint = TealPrimary,
                            title = "Standar Kredibilitas Informasi (HONcode/Kemenkes)",
                            onClick = { activeSheet = ProfileSheetType.HONCODE_CREDIBILITY }
                        )
                        HorizontalDivider(
                            color = CardBorder,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )
                        ProfileMenuRow(
                            icon = Icons.Rounded.Info,
                            iconTint = TriageAmber,
                            title = "Disclaimer Medis",
                            onClick = { activeSheet = ProfileSheetType.MEDICAL_DISCLAIMER }
                        )
                        HorizontalDivider(
                            color = CardBorder,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )
                        ProfileMenuRow(
                            icon = Icons.AutoMirrored.Rounded.HelpOutline,
                            iconTint = InkMuted,
                            title = "Bantuan",
                            onClick = { activeSheet = ProfileSheetType.HELP_GUIDE }
                        )
                    }
                }
            }
        }
    }

    // Bottom Sheets for All 5 Modal Menu Items
    if (activeSheet != null) {
        ModalBottomSheet(
            onDismissRequest = { activeSheet = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard
        ) {
            when (activeSheet) {
                ProfileSheetType.REPORT_HISTORY -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Riwayat Laporan Darurat (${reports.size})",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkDark
                        )
                        Text(
                            text = "Ketuk salah satu laporan untuk membuka detail status penanganan lapangan.",
                            fontSize = 12.sp,
                            color = InkMuted
                        )
                        reports.forEach { report ->
                            val isCritical = report.priority == ReportPriority.KRITIS
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        activeSheet = null
                                        onOpenReportDetail(report.id)
                                    },
                                color = SurfaceBg,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CardBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "#${report.id} • ${report.priority.label.uppercase()} (${report.triageScore}/100)",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isCritical) TriageRed else TriageAmber
                                        )
                                        Text(
                                            text = report.reportedTimeAgo,
                                            fontSize = 11.sp,
                                            color = InkMuted
                                        )
                                    }
                                    Text(
                                        text = report.title,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InkDark,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = report.statusNote,
                                        fontSize = 11.5.sp,
                                        color = InfoBlue
                                    )
                                }
                            }
                        }
                    }
                }

                ProfileSheetType.EMERGENCY_CONTACTS -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Kontak Darurat Cepat",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkDark
                        )
                        Text(
                            text = "Ketuk nomor di bawah untuk membuka aplikasi panggilan telepon (tanpa panggilan otomatis).",
                            fontSize = 12.sp,
                            color = InkMuted
                        )
                        EmergencyContactRow(
                            number = "112",
                            label = "Layanan Darurat Nasional",
                            badgeColor = TriageRed,
                            onCall = { dialNumberSafe("112") }
                        )
                        EmergencyContactRow(
                            number = "119",
                            label = "Ambulans / PSC Kemenkes RI",
                            badgeColor = TealPrimary,
                            onCall = { dialNumberSafe("119") }
                        )
                        EmergencyContactRow(
                            number = "0274-372176",
                            label = "Markas PMI DIY Yogyakarta",
                            badgeColor = InfoBlue,
                            onCall = { dialNumberSafe("0274372176") }
                        )
                    }
                }

                ProfileSheetType.HONCODE_CREDIBILITY -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Standar Kredibilitas Informasi (HONcode / Kemenkes)",
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkDark
                        )
                        CredibilityPillarCard(
                            title = "1. Otoritas Sumber Resmi",
                            detail = "Seluruh panduan P3K, peringatan gempa, dan klarifikasi cek fakta merujuk langsung ke Kemenkes RI, BNPB, PMI, BMKG, dan WHO."
                        )
                        CredibilityPillarCard(
                            title = "2. Komplementaritas Medis",
                            detail = "Informasi kesehatan di SiagaSehat berfungsi sebagai dukungan pertolongan pertama dan koordinasi lapangan, bukan pengganti diagnosis dokter."
                        )
                        CredibilityPillarCard(
                            title = "3. Privasi Data Bencana",
                            detail = "Warga dapat melapor tanpa login; data lokasi dan pencarian keluarga hanya dipakai untuk koordinasi penanganan pascabencana."
                        )
                        CredibilityPillarCard(
                            title = "4. Transparansi Sistem Pakar",
                            detail = "Setiap skor prioritas triase (0–100) menampilkan rincian bobot poin secara terbuka agar warga dan relawan memahami dasar penentuan urgensi."
                        )
                    }
                }

                ProfileSheetType.MEDICAL_DISCLAIMER -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Disclaimer Medis",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkDark
                        )
                        Surface(
                            color = TriageAmberSoft,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFFDE68A))
                        ) {
                            Text(
                                text = "SiagaSehat adalah aplikasi skrining awal berbasis aturan (rule-based triage), pemetaan posko, dan koordinasi darurat pascabencana. Aplikasi ini BUKAN pengganti diagnosis dokter, bidan, fasilitas layanan kesehatan, maupun panggilan darurat 112 / 119.",
                                fontSize = 13.sp,
                                color = Color(0xFF92400E),
                                lineHeight = 19.sp,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                        Text(
                            text = "Pada kondisi mengancam nyawa (perdarahan hebat, henti napas, penurunan kesadaran, atau persalinan darurat), segera hubungi 112 / 119 atau menuju Posko Kesehatan / IGD terdekat.",
                            fontSize = 12.5.sp,
                            color = InkMuted,
                            lineHeight = 18.sp
                        )
                    }
                }

                ProfileSheetType.HELP_GUIDE -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Panduan Singkat SiagaSehat",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkDark
                        )
                        CredibilityPillarCard(
                            title = "Mode Warga (Tanpa Login)",
                            detail = "Pantau Peta Siaga & gempa BMKG, kirim laporan darurat (foto + GPS), dapatkan skor triase & P3K otomatis, validasi laporan warga (+1), kabari selamat, lapor orang hilang, serta cek fakta & Tas Siaga."
                        )
                        CredibilityPillarCard(
                            title = "Mode Relawan / Nakes Terverifikasi",
                            detail = "Masuk memakai kode instansi (mis. PMI-DIY-042) untuk membuka Panel Relawan Medis di Tab Lapor, mengambil tugas prioritas tertinggi, dan memperbarui status penanganan hingga Selesai."
                        )
                    }
                }

                null -> Unit
            }
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Medium,
            color = InkDark,
            modifier = Modifier.weight(1f),
            lineHeight = 18.sp
        )
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = InkMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun EmergencyContactRow(
    number: String,
    label: String,
    badgeColor: Color,
    onCall: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onCall),
        color = SurfaceBg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = number,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor
                )
                Text(
                    text = label,
                    fontSize = 12.sp,
                    color = InkMuted
                )
            }
            Surface(
                color = badgeColor,
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = "Panggil",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Panggil",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun CredibilityPillarCard(
    title: String,
    detail: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceBg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = TriageGreen,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(16.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkDark
                )
                Text(
                    text = detail,
                    fontSize = 12.sp,
                    color = Color(0xFF475569),
                    lineHeight = 17.sp
                )
            }
        }
    }
}
