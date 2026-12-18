package com.example.projectexpo.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.projectexpo.data.model.EmergencyReport
import com.example.projectexpo.data.model.HandlingStatus
import com.example.projectexpo.data.model.ReportCategory
import com.example.projectexpo.data.model.ReportPriority
import com.example.projectexpo.data.model.UserSession
import com.example.projectexpo.domain.triage.TriageRuleEngine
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReportDetailScreen(
    report: EmergencyReport?,
    session: UserSession,
    onBack: () -> Unit,
    onConfirmReport: (String) -> Unit,
    onAdvanceReportStatus: (String, HandlingStatus) -> Unit,
    onRequireVolunteerLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showFirstAidSheet by rememberSaveable { mutableStateOf(false) }
    var showVolunteerOnlyDialog by rememberSaveable { mutableStateOf(false) }

    if (report == null) {
        Scaffold(containerColor = SurfaceBg) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Laporan tidak ditemukan", color = InkDark, fontWeight = FontWeight.SemiBold)
                    Button(
                        onClick = onBack,
                        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                    ) {
                        Text("Kembali ke Peta")
                    }
                }
            }
        }
        return
    }

    val isCritical = report.priority == ReportPriority.KRITIS
    val priorityColor = if (isCritical) TriageRed else TriageAmber
    val alreadyConfirmed = report.isConfirmedBy(session.uid)
    val firstAidGuides = remember(report.categories) {
        TriageRuleEngine.getGuidesForCategories(report.categories)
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
                            onClick = onBack,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Kembali",
                                tint = InkDark
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Detail Laporan #${report.id}",
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkDark
                            )
                            Text(
                                text = "Dilaporkan ${report.reportedTimeAgo} • ${report.distanceLabel}",
                                fontSize = 11.5.sp,
                                color = InkMuted
                            )
                        }

                        Surface(
                            color = priorityColor,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = report.priority.badgeLabel,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showFirstAidSheet = true },
                            modifier = Modifier
                                .weight(0.45f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CardBorder),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MedicalServices,
                                contentDescription = null,
                                tint = TealPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Lihat P3K",
                                color = InkDark,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        val isDone = report.status == HandlingStatus.SELESAI
                        val nextStatus = when (report.status) {
                            HandlingStatus.DILAPORKAN,
                            HandlingStatus.DIVERIFIKASI -> HandlingStatus.RELAWAN_MENUJU
                            HandlingStatus.RELAWAN_MENUJU -> HandlingStatus.SELESAI
                            HandlingStatus.SELESAI -> HandlingStatus.SELESAI
                        }
                        val actionLabel = when {
                            isDone -> "Selesai Ditangani ✓"
                            session.isVolunteer && report.status == HandlingStatus.RELAWAN_MENUJU -> "Tandai Selesai"
                            else -> "Tangani Laporan"
                        }

                        Button(
                            onClick = {
                                if (!session.isVolunteer) {
                                    showVolunteerOnlyDialog = true
                                } else if (!isDone) {
                                    onAdvanceReportStatus(report.id, nextStatus)
                                }
                            },
                            enabled = !isDone,
                            modifier = Modifier
                                .weight(0.55f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDone) TriageGreen else TealPrimary,
                                contentColor = Color.White,
                                disabledContainerColor = TriageGreenSoft,
                                disabledContentColor = TriageGreen
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Icon(
                                imageVector = if (isDone) {
                                    Icons.Rounded.CheckCircle
                                } else {
                                    Icons.Rounded.AssignmentTurnedIn
                                },
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = actionLabel,
                                fontSize = 13.sp,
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
            // 16:9 Photo with Overlay Badge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF1E293B))
            ) {
                // Safe offline fallback backdrop
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = report.locationName,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }

                if (!report.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = report.imageUrl,
                        contentDescription = report.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Overlay Priority Pill
                Surface(
                    color = priorityColor,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "• ${report.priority.badgeLabel}",
                        color = Color.White,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Report Title
            Text(
                text = report.title,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = InkDark,
                lineHeight = 25.sp
            )

            // Category AssistChips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                report.categories.forEach { category ->
                    CategoryPillChip(category = category)
                }
            }

            // Location & Situation Description
            Text(
                text = report.description,
                fontSize = 13.5.sp,
                color = Color(0xFF475569),
                lineHeight = 20.sp
            )

            // Card: Status Penanganan Lapangan (4-Step Horizontal Stepper)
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
                    Text(
                        text = "Status Penanganan Lapangan",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkDark
                    )

                    HandlingStatusStepper(currentStatus = report.status)
                }
            }

            // Card: Validasi Warga (Good Crowd)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CardBorder)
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
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Validasi Warga (Good Crowd)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkDark
                            )
                            Text(
                                text = "${report.confirmationCount} warga mengonfirmasi valid",
                                fontSize = 12.5.sp,
                                color = InkMuted
                            )
                        }

                        Surface(
                            color = TealSoft,
                            shape = CircleShape,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.ThumbUp,
                                    contentDescription = null,
                                    tint = TealPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { onConfirmReport(report.id) },
                        enabled = !alreadyConfirmed,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TealSoft,
                            contentColor = TealPrimary,
                            disabledContainerColor = TriageGreenSoft,
                            disabledContentColor = TriageGreen
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (alreadyConfirmed) {
                                "Sudah Dikonfirmasi ✓"
                            } else {
                                "Konfirmasi Benar (+1)"
                            },
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    // Bottom Sheet: Panduan P3K
    if (showFirstAidSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFirstAidSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Panduan P3K Darurat",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkDark
                )

                firstAidGuides.forEach { guide ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = SurfaceBg,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = guide.title,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = TealPrimary
                            )
                            guide.steps.forEachIndexed { idx, step ->
                                Text(
                                    text = "${idx + 1}. $step",
                                    fontSize = 13.sp,
                                    color = InkDark,
                                    lineHeight = 19.sp
                                )
                            }
                            Surface(
                                color = TriageAmberSoft,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Color(0xFFFDE68A))
                            ) {
                                Text(
                                    text = guide.warningNote,
                                    fontSize = 12.sp,
                                    color = Color(0xFF92400E),
                                    modifier = Modifier.padding(10.dp),
                                    lineHeight = 17.sp
                                )
                            }
                            Text(
                                text = "Sumber: ${guide.source}",
                                fontSize = 11.5.sp,
                                color = InkMuted
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialog: Volunteer-Only Protection
    if (showVolunteerOnlyDialog) {
        AlertDialog(
            onDismissRequest = { showVolunteerOnlyDialog = false },
            containerColor = SurfaceCard,
            title = {
                Text(
                    text = "Akses Khusus Relawan Terverifikasi",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = InkDark
                )
            },
            text = {
                Text(
                    text = "Fitur ini khusus Relawan atau Tenaga Kesehatan terverifikasi (PMI / BPBD / Kemenkes) untuk mengubah status penanganan lapangan.",
                    fontSize = 13.5.sp,
                    color = InkMuted,
                    lineHeight = 19.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showVolunteerOnlyDialog = false
                        onRequireVolunteerLogin()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                ) {
                    Text("Login Relawan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showVolunteerOnlyDialog = false }) {
                    Text("Nanti Saja", color = InkMuted)
                }
            }
        )
    }
}

@Composable
private fun CategoryPillChip(category: ReportCategory) {
    val (bg, fg, icon) = when (category) {
        ReportCategory.MATERNAL_LUKA -> Triple(TriageRedSoft, TriageRed, Icons.Rounded.LocalHospital)
        ReportCategory.AIR_SANITASI -> Triple(InfoBlueSoft, InfoBlue, Icons.Rounded.WaterDrop)
        ReportCategory.WABAH -> Triple(TriageAmberSoft, TriageAmber, Icons.Rounded.Warning)
        ReportCategory.EVAKUASI -> Triple(TealSoft, TealPrimary, Icons.Rounded.Flag)
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = category.label,
                color = fg,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun HandlingStatusStepper(currentStatus: HandlingStatus) {
    val steps = HandlingStatus.entries

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        steps.forEachIndexed { index, step ->
            val isCompleted = index < currentStatus.stepIndex
            val isCurrent = index == currentStatus.stepIndex

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(
                                when {
                                    index == 0 -> Color.Transparent
                                    index <= currentStatus.stepIndex -> TealPrimary
                                    else -> CardBorder
                                }
                            )
                    )

                    val circleBg = when {
                        isCompleted -> TriageGreenSoft
                        isCurrent -> InfoBlue
                        else -> Color(0xFFF1F5F9)
                    }
                    val iconTint = when {
                        isCompleted -> TriageGreen
                        isCurrent -> Color.White
                        else -> Color(0xFF94A3B8)
                    }
                    val stepIcon = when {
                        isCompleted -> Icons.Rounded.Check
                        step == HandlingStatus.DILAPORKAN -> Icons.Rounded.Flag
                        step == HandlingStatus.DIVERIFIKASI -> Icons.Rounded.Verified
                        step == HandlingStatus.RELAWAN_MENUJU -> Icons.AutoMirrored.Rounded.DirectionsRun
                        else -> Icons.Rounded.CheckCircle
                    }

                    Surface(
                        color = circleBg,
                        shape = CircleShape,
                        border = if (isCompleted) BorderStroke(1.dp, TriageGreen) else null,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = stepIcon,
                                contentDescription = step.shortLabel,
                                tint = iconTint,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(
                                when {
                                    index == steps.lastIndex -> Color.Transparent
                                    index < currentStatus.stepIndex -> TealPrimary
                                    else -> CardBorder
                                }
                            )
                    )
                }

                Text(
                    text = step.shortLabel,
                    fontSize = 10.5.sp,
                    fontWeight = if (isCurrent || isCompleted) FontWeight.Bold else FontWeight.Normal,
                    color = when {
                        isCurrent -> InfoBlue
                        isCompleted -> InkDark
                        else -> InkMuted
                    },
                    textAlign = TextAlign.Center,
                    lineHeight = 13.sp
                )
            }
        }
    }
}
