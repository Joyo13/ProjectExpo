package com.example.projectexpo.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
import com.example.projectexpo.ui.theme.TriageGreen
import com.example.projectexpo.ui.theme.TriageGreenSoft

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilePlaceholderScreen(
    session: UserSession,
    onBack: () -> Unit,
    onSwitchToLogin: () -> Unit,
    onBackToOnboarding: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = SurfaceBg,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = "Profil & Mode Akses",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Kembali"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = SurfaceCard,
                        titleContentColor = InkDark,
                        navigationIconContentColor = InkDark
                    )
                )
                HorizontalDivider(color = CardBorder)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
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
                            modifier = Modifier.size(50.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (session.isVolunteer) {
                                        Icons.Rounded.VerifiedUser
                                    } else {
                                        Icons.Rounded.Person
                                    },
                                    contentDescription = "Profil",
                                    tint = if (session.isVolunteer) InfoBlue else TealPrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = session.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = InkDark
                            )
                            Surface(
                                color = if (session.isVolunteer) TriageGreenSoft else TealSoft,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = session.role.displayLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (session.isVolunteer) TriageGreen else TealPrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    if (!session.orgCode.isNullOrBlank()) {
                        Surface(
                            color = InfoBlueSoft,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "Kode Instansi Terverifikasi: ${session.orgCode}",
                                style = MaterialTheme.typography.labelMedium,
                                color = InfoBlue,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = CardBorder)

                    Text(
                        text = "Ringkasan Hak Akses",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = InkDark
                    )

                    Text(
                        text = if (session.isVolunteer) {
                            "Anda aktif sebagai Relawan / Tenaga Kesehatan terverifikasi. Anda dapat mengonfirmasi laporan, mengubah status penanganan lapangan, dan menandai laporan selesai di layar Detail Laporan."
                        } else {
                            "Anda menggunakan mode warga. Anda dapat memantau Peta Siaga, mengirim laporan darurat, mengonfirmasi laporan warga (Good Crowd), melihat panduan P3K, dan mengakses posko kesehatan."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                }
            }

            if (!session.isVolunteer) {
                Button(
                    onClick = onSwitchToLogin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TealPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Masuk sebagai Relawan / Nakes",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            OutlinedButton(
                onClick = onBackToOnboarding,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CardBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = InkDark
                )
            ) {
                Text("Ganti Mode Akses (Onboarding)")
            }

            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, TealPrimary),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = TealPrimary
                )
            ) {
                Text(
                    text = "Kembali",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
