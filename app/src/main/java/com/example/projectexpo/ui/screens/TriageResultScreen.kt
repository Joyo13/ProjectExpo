package com.example.projectexpo.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projectexpo.data.model.EmergencyReport
import com.example.projectexpo.domain.triage.TriageLevel
import com.example.projectexpo.domain.triage.TriageRuleEngine
import com.example.projectexpo.ui.theme.CardBorder
import com.example.projectexpo.ui.theme.InkDark
import com.example.projectexpo.ui.theme.InkMuted
import com.example.projectexpo.ui.theme.SurfaceBg
import com.example.projectexpo.ui.theme.SurfaceCard
import com.example.projectexpo.ui.theme.TealPrimary
import com.example.projectexpo.ui.theme.TealSoft
import com.example.projectexpo.ui.theme.TriageAmber
import com.example.projectexpo.ui.theme.TriageGreen
import com.example.projectexpo.ui.theme.TriageGreenSoft
import com.example.projectexpo.ui.theme.TriageRed

@Composable
fun TriageResultScreen(
    report: EmergencyReport?,
    onBackToMap: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val evaluation = remember(report) {
        report?.triageEvaluation ?: TriageRuleEngine.evaluate(
            category = "Korban Luka / Maternal",
            hasSevereInjury = false,
            hasVulnerableGroup = true,
            isAccessCutOff = true,
            victimsMoreThanFive = false
        )
    }

    val reportCode = report?.id ?: "SS-205"

    val heroColor = when (evaluation.level) {
        TriageLevel.KRITIS -> TriageRed
        TriageLevel.SEDANG -> TriageAmber
        TriageLevel.RINGAN -> TriageGreen
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = SurfaceBg,
        topBar = {
            Surface(color = SurfaceCard) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = { onBackToMap(report?.id) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Kembali ke Peta",
                                tint = InkDark
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Hasil Triase & Panduan P3K",
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkDark
                            )
                            Text(
                                text = "Laporan #$reportCode • Triase Berbasis Aturan",
                                fontSize = 11.5.sp,
                                color = InkMuted
                            )
                        }
                    }
                    HorizontalDivider(color = CardBorder)
                }
            }
        },
        bottomBar = {
            Surface(
                color = SurfaceCard,
                shadowElevation = 6.dp
            ) {
                Column {
                    HorizontalDivider(color = CardBorder)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Button(
                            onClick = { onBackToMap(report?.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TealPrimary,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Map,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Pantau Status di Peta",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Green Confirmation Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = TriageGreenSoft,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFA7F3D0))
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
                            .padding(top = 1.dp)
                            .size(18.dp)
                    )
                    Text(
                        text = "Laporan #$reportCode terkirim! Relawan & Posko terdekat telah menerima notifikasi darurat.",
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = Color(0xFF065F46),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Dynamic Hero Triage Card (Red / Amber / Green)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = heroColor,
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "* ${evaluation.level.badgeText}",
                                color = heroColor,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Text(
                            text = "${evaluation.totalScore}/100",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Text(
                        text = "Skor Urgensi: ${evaluation.totalScore}/100 — ${evaluation.level.actionHeadline}",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 23.sp
                    )

                    // Inner White Card: Analisis Sistem Pakar
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = SurfaceCard,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Analytics,
                                    contentDescription = null,
                                    tint = InkDark,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Analisis Sistem Pakar",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkDark
                                )
                            }

                            evaluation.factors.forEach { factor ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = "• ${factor.description}",
                                        fontSize = 12.sp,
                                        color = Color(0xFF475569),
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 8.dp),
                                        lineHeight = 16.sp
                                    )
                                    Text(
                                        text = "+${factor.points} poin",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = heroColor
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section: Panduan P3K Sambil Menunggu Relawan
            Text(
                text = "Panduan P3K Sambil Menunggu Relawan",
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = InkDark
            )

            evaluation.firstAidSteps.forEach { step ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Surface(
                            color = TealSoft,
                            shape = CircleShape,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = step.number.toString(),
                                    color = TealPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = step.title,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkDark
                            )
                            Text(
                                text = step.description,
                                fontSize = 12.5.sp,
                                color = InkMuted,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            // E-Health Credibility & Medical Disclaimer Box
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = TriageGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = evaluation.sourceCitation,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkDark
                        )
                    }
                    Text(
                        text = "Panduan ini merupakan langkah pertolongan pertama darurat dan bukan pengganti penanganan dokter atau bidan di fasilitas kesehatan.",
                        fontSize = 11.5.sp,
                        color = InkMuted,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}
