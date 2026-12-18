package com.example.projectexpo.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projectexpo.data.model.EmergencyReport
import com.example.projectexpo.data.model.HandlingStatus
import com.example.projectexpo.data.model.ReportPriority
import com.example.projectexpo.data.model.UserSession
import com.example.projectexpo.ui.theme.CardBorder
import com.example.projectexpo.ui.theme.InfoBlue
import com.example.projectexpo.ui.theme.InfoBlueSoft
import com.example.projectexpo.ui.theme.InkDark
import com.example.projectexpo.ui.theme.InkMuted
import com.example.projectexpo.ui.theme.SurfaceBg
import com.example.projectexpo.ui.theme.SurfaceCard
import com.example.projectexpo.ui.theme.TealPrimary
import com.example.projectexpo.ui.theme.TriageAmber
import com.example.projectexpo.ui.theme.TriageAmberSoft
import com.example.projectexpo.ui.theme.TriageGreen
import com.example.projectexpo.ui.theme.TriageGreenSoft
import com.example.projectexpo.ui.theme.TriageRed
import com.example.projectexpo.ui.theme.TriageRedSoft
import kotlinx.coroutines.launch

@Composable
fun VolunteerDashboardScreen(
    reports: List<EmergencyReport>,
    session: UserSession,
    isAvailable: Boolean,
    onToggleAvailability: () -> Boolean,
    onViewReportDetail: (String) -> Unit,
    onTakeTask: (String) -> Unit,
    onCompleteTask: (String) -> Unit,
    onCreateFieldReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val criticalCount = remember(reports) {
        reports.count {
            it.priority == ReportPriority.KRITIS && it.status != HandlingStatus.SELESAI
        }
    }
    val handlingCount = remember(reports) {
        reports.count { it.status == HandlingStatus.RELAWAN_MENUJU }
    }
    val completedCount = remember(reports) {
        reports.count { it.status == HandlingStatus.SELESAI }
    }

    val sortedQueue = remember(reports) {
        reports.sortedWith(
            compareBy<EmergencyReport> {
                when (it.status) {
                    HandlingStatus.DILAPORKAN, HandlingStatus.DIVERIFIKASI -> 0
                    HandlingStatus.RELAWAN_MENUJU -> 1
                    HandlingStatus.SELESAI -> 2
                }
            }.thenByDescending { it.triageScore }
        )
    }

    val volunteerSublabel = remember(session) {
        val code = session.orgCode?.ifBlank { null } ?: "PMI DIY"
        "$code • ${session.displayName}"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceBg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar matching Screenshot #10
            Surface(color = SurfaceCard) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp)
                        ) {
                            Text(
                                text = "Panel Relawan Medis",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkDark
                            )
                            Text(
                                text = volunteerSublabel,
                                fontSize = 11.5.sp,
                                color = InkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable {
                                    val nowActive = onToggleAvailability()
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (nowActive) {
                                                "Status diubah menjadi Siaga Aktif."
                                            } else {
                                                "Status diubah menjadi Nonaktif sementara."
                                            }
                                        )
                                    }
                                },
                            color = if (isAvailable) TriageGreenSoft else Color(0xFFF1F5F9),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isAvailable) Color(0xFFA7F3D0) else Color(0xFFCBD5E1)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(if (isAvailable) TriageGreen else InkMuted)
                                )
                                Text(
                                    text = if (isAvailable) "Siaga Aktif" else "Nonaktif",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isAvailable) TriageGreen else InkMuted
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = CardBorder)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 3 Stat Cards Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VolunteerStatCard(
                            count = criticalCount,
                            label = "Kritis: $criticalCount",
                            bg = TriageRedSoft,
                            border = Color(0xFFFECACA),
                            accent = TriageRed,
                            modifier = Modifier.weight(1f)
                        )
                        VolunteerStatCard(
                            count = handlingCount,
                            label = "Ditangani: $handlingCount",
                            bg = InfoBlueSoft,
                            border = Color(0xFFBAE6FD),
                            accent = InfoBlue,
                            modifier = Modifier.weight(1f)
                        )
                        VolunteerStatCard(
                            count = completedCount,
                            label = "Selesai: $completedCount",
                            bg = TriageGreenSoft,
                            border = Color(0xFFA7F3D0),
                            accent = TriageGreen,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Queue Header + Compact + Lapor action
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Antrean Prioritas Triase",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkDark
                            )
                            Text(
                                text = "Urut urgensi tertinggi",
                                fontSize = 11.5.sp,
                                color = InkMuted
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(onClick = onCreateFieldReport),
                            color = SurfaceCard,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, TealPrimary)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = TealPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Lapor Lapangan",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TealPrimary
                                )
                            }
                        }
                    }
                }

                // Priority Ticket List
                items(sortedQueue, key = { it.id }) { report ->
                    VolunteerTicketCard(
                        report = report,
                        onViewDetail = { onViewReportDetail(report.id) },
                        onTakeTask = {
                            onTakeTask(report.id)
                            scope.launch {
                                snackbarHostState.showSnackbar("Tugas #${report.id} diambil. Status diperbarui ke Relawan Menuju.")
                            }
                        },
                        onCompleteTask = {
                            onCompleteTask(report.id)
                            scope.launch {
                                snackbarHostState.showSnackbar("Laporan #${report.id} ditandai Selesai.")
                            }
                        }
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(12.dp)
        )
    }
}

@Composable
private fun VolunteerStatCard(
    count: Int,
    label: String,
    bg: Color,
    border: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, border)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = count.toString(),
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun VolunteerTicketCard(
    report: EmergencyReport,
    onViewDetail: () -> Unit,
    onTakeTask: () -> Unit,
    onCompleteTask: () -> Unit
) {
    val isDone = report.status == HandlingStatus.SELESAI
    val isHandling = report.status == HandlingStatus.RELAWAN_MENUJU

    val (badgeText, badgeBg, badgeFg) = when {
        isDone -> Triple("SELESAI • ${report.triageScore}/100", TriageGreenSoft, TriageGreen)
        isHandling -> Triple("DITANGANI • ${report.triageScore}/100", InfoBlueSoft, InfoBlue)
        report.priority == ReportPriority.KRITIS -> Triple("KRITIS • ${report.triageScore}/100", TriageRed, Color.White)
        else -> Triple("${report.priority.label.uppercase()} • ${report.triageScore}/100", TriageAmberSoft, TriageAmber)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = badgeText,
                        color = badgeFg,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = "#${report.id} • ${report.distanceLabel}",
                    fontSize = 11.5.sp,
                    color = InkMuted,
                    fontWeight = FontWeight.Medium
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = report.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkDark,
                    lineHeight = 19.sp
                )
                Text(
                    text = "${report.locationName} • ${report.confirmationCount} warga konfirmasi valid",
                    fontSize = 12.sp,
                    color = InkMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onViewDetail,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text(
                        text = "Lihat Detail",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkDark
                    )
                }

                when {
                    isDone -> {
                        Button(
                            onClick = {},
                            enabled = false,
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                disabledContainerColor = TriageGreenSoft,
                                disabledContentColor = TriageGreen
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text(
                                text = "Selesai ✓",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    isHandling -> {
                        Button(
                            onClick = onCompleteTask,
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TriageGreen,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text(
                                text = "Tandai Selesai",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    else -> {
                        Button(
                            onClick = onTakeTask,
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TealPrimary,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text(
                                text = "Ambil Tugas",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
