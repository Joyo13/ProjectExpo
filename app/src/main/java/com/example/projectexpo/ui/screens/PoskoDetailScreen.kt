package com.example.projectexpo.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.projectexpo.data.model.Posko
import com.example.projectexpo.data.model.SupplyStatus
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

@Composable
fun PoskoDetailScreen(
    posko: Posko?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    if (posko == null) {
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
                    Text("Data posko tidak ditemukan", color = InkDark, fontWeight = FontWeight.SemiBold)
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
                                text = "Detail Posko & Faskes",
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkDark
                            )
                            Text(
                                text = "${posko.updatedTimeAgo} • ${posko.distanceLabel}",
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                openRouteInMaps(
                                    context = context,
                                    lat = posko.latitude,
                                    lng = posko.longitude,
                                    label = posko.name
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TealPrimary,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Directions,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Arahkan Rute via Google Maps",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }

                        Button(
                            onClick = { dialEmergency112(context) },
                            modifier = Modifier.height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TriageRed,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = "Hubungi 112",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "112",
                                fontSize = 14.sp,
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
            // 16:9 Photo with safe offline fallback
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF0F172A))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalHospital,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.75f),
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = posko.shortName,
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 12.5.sp,
                        textAlign = TextAlign.Center
                    )
                }

                if (!posko.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = posko.imageUrl,
                        contentDescription = posko.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Status Badges
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (posko.isActiveSafe) TriageGreenSoft else TriageAmberSoft,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = if (posko.isActiveSafe) "• AKTIF • AMAN" else "• PENUH / TERBATAS",
                        color = if (posko.isActiveSafe) TriageGreen else TriageAmber,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    color = InfoBlueSoft,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = posko.facilityType,
                        color = InfoBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Posko Name & Description
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = posko.name,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkDark,
                    lineHeight = 25.sp
                )
                Text(
                    text = posko.addressAndNote,
                    fontSize = 13.sp,
                    color = InkMuted,
                    lineHeight = 19.sp
                )
            }

            // 2x2 Status Grid
            val waterColors = supplyCardColors(posko.waterStatus)
            val medicineColors = supplyCardColors(posko.medicineStatus)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PoskoMetricCard(
                        icon = Icons.Rounded.Groups,
                        iconTint = TealPrimary,
                        label = "Tenaga Medis",
                        value = posko.medicalStaffLabel,
                        valueColor = InkDark,
                        containerColor = SurfaceCard,
                        borderColor = CardBorder,
                        modifier = Modifier.weight(1f)
                    )
                    PoskoMetricCard(
                        icon = Icons.Rounded.WaterDrop,
                        iconTint = waterColors.accent,
                        label = "Air Bersih",
                        value = posko.waterStatus.label,
                        valueColor = waterColors.valueText,
                        containerColor = if (posko.waterStatus == SupplyStatus.CUKUP) SurfaceCard else waterColors.bg,
                        borderColor = if (posko.waterStatus == SupplyStatus.CUKUP) CardBorder else waterColors.border,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PoskoMetricCard(
                        icon = Icons.Rounded.Medication,
                        iconTint = medicineColors.accent,
                        label = "Stok Obat",
                        value = posko.medicineStatus.label,
                        valueColor = medicineColors.valueText,
                        containerColor = if (posko.medicineStatus == SupplyStatus.CUKUP) SurfaceCard else medicineColors.bg,
                        borderColor = if (posko.medicineStatus == SupplyStatus.CUKUP) CardBorder else medicineColors.border,
                        modifier = Modifier.weight(1f)
                    )
                    PoskoMetricCard(
                        icon = Icons.Rounded.Hotel,
                        iconTint = InfoBlue,
                        label = "Kapasitas",
                        value = posko.capacityLabel,
                        valueColor = InkDark,
                        containerColor = SurfaceCard,
                        borderColor = CardBorder,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 2x2 Emergency Services Card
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
                    Text(
                        text = "Layanan Darurat Tersedia",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkDark
                    )

                    val rows = posko.services.chunked(2)
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { service ->
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    color = SurfaceBg,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, CardBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.MedicalServices,
                                            contentDescription = null,
                                            tint = TealPrimary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = service,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = InkDark,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class SupplyPalette(
    val bg: Color,
    val border: Color,
    val accent: Color,
    val valueText: Color
)

private fun supplyCardColors(status: SupplyStatus): SupplyPalette = when (status) {
    SupplyStatus.CUKUP -> SupplyPalette(
        bg = TriageGreenSoft,
        border = Color(0xFFA7F3D0),
        accent = TriageGreen,
        valueText = TriageGreen
    )
    SupplyStatus.MENIPIS -> SupplyPalette(
        bg = TriageAmberSoft,
        border = Color(0xFFFDE68A),
        accent = TriageAmber,
        valueText = Color(0xFFB45309)
    )
    SupplyStatus.HABIS -> SupplyPalette(
        bg = TriageRedSoft,
        border = Color(0xFFFECACA),
        accent = TriageRed,
        valueText = TriageRed
    )
}

@Composable
private fun PoskoMetricCard(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    valueColor: Color,
    containerColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, borderColor)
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
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = label,
                    fontSize = 12.sp,
                    color = InkMuted,
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
        }
    }
}

private fun openRouteInMaps(context: Context, lat: Double, lng: Double, label: String) {
    val geoUri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(label)})")
    val mapsIntent = Intent(Intent.ACTION_VIEW, geoUri)
    try {
        context.startActivity(mapsIntent)
    } catch (_: Exception) {
        val webUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$lat,$lng")
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
        } catch (_: Exception) {
            Toast.makeText(context, "Tidak ditemukan aplikasi peta atau browser.", Toast.LENGTH_SHORT).show()
        }
    }
}

private fun dialEmergency112(context: Context) {
    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:112"))
    try {
        context.startActivity(dialIntent)
    } catch (_: Exception) {
        Toast.makeText(context, "Tidak dapat membuka aplikasi telepon.", Toast.LENGTH_SHORT).show()
    }
}
