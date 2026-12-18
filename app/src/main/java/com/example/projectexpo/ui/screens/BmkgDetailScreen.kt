package com.example.projectexpo.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.projectexpo.data.model.BmkgQuake
import com.example.projectexpo.ui.theme.CardBorder
import com.example.projectexpo.ui.theme.InfoBlue
import com.example.projectexpo.ui.theme.InfoBlueSoft
import com.example.projectexpo.ui.theme.InkDark
import com.example.projectexpo.ui.theme.InkMuted
import com.example.projectexpo.ui.theme.SurfaceBg
import com.example.projectexpo.ui.theme.SurfaceCard
import com.example.projectexpo.ui.theme.TealPrimary
import com.example.projectexpo.ui.theme.TriageGreen
import com.example.projectexpo.ui.theme.TriageGreenSoft
import com.example.projectexpo.ui.theme.TriageRed
import com.example.projectexpo.ui.theme.TriageRedSoft
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView

@Composable
fun BmkgDetailScreen(
    quake: BmkgQuake,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onOpenSafetyCheck: () -> Unit,
    onOpenPoskoMap: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                        Text(
                            text = "Peringatan Dini BMKG",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkDark,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Segarkan data BMKG",
                                tint = TealPrimary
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
                            onClick = onOpenPoskoMap,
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
                                text = "Buka Peta Posko Aman",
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
            // Hero Earthquake Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = TriageRedSoft,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFFECACA))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = TriageRed,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.MonitorHeart,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Column {
                            Text(
                                text = "Gempa M ${quake.magnitude}",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TriageRed
                            )
                            Text(
                                text = "${quake.date} • ${quake.time}",
                                fontSize = 12.sp,
                                color = InkMuted,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Text(
                        text = "${quake.fullRegion} • Kedalaman ${quake.depth}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkDark
                    )

                    Surface(
                        color = if (quake.isTsunamiPotential) TriageRed else TriageGreenSoft,
                        shape = RoundedCornerShape(999.dp),
                        border = if (quake.isTsunamiPotential) null else BorderStroke(1.dp, Color(0xFFA7F3D0))
                    ) {
                        Text(
                            text = if (quake.isTsunamiPotential) {
                                "⚠ BERPOTENSI TSUNAMI — EVAKUASI SEGERA"
                            } else {
                                "✓ TIDAK BERPOTENSI TSUNAMI"
                            },
                            color = if (quake.isTsunamiPotential) Color.White else TriageGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Epicenter Mini-Map Card (touch-locked so page scroll stays smooth!)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    ) {
                        EpicenterMiniMap(
                            latitude = quake.latitude,
                            longitude = quake.longitude,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Concentric Red Epicenter Rings Overlay
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(TriageRed.copy(alpha = 0.14f))
                                .border(1.dp, TriageRed.copy(alpha = 0.35f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(TriageRed.copy(alpha = 0.24f))
                                    .border(1.dp, TriageRed.copy(alpha = 0.55f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(TriageRed)
                                        .border(2.dp, Color.White, CircleShape)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(TriageRed)
                        )
                        Text(
                            text = "Episentrum • ${quake.coordinates}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = InkDark
                        )
                    }
                }
            }

            // Section: Aksi Cepat Keselamatan
            Text(
                text = "Aksi Cepat Keselamatan",
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = InkDark
            )

            QuickSafetyActionCard(
                icon = Icons.Rounded.Shield,
                iconBg = TriageRedSoft,
                iconTint = TriageRed,
                title = "Lindungi kepala & menjauh dari kaca",
                showChevron = false,
                onClick = null
            )

            QuickSafetyActionCard(
                icon = Icons.Rounded.VerifiedUser,
                iconBg = TriageGreenSoft,
                iconTint = TriageGreen,
                title = "Cek kondisi keluarga lewat Safety Check",
                showChevron = true,
                onClick = onOpenSafetyCheck
            )

            QuickSafetyActionCard(
                icon = Icons.Rounded.LocalHospital,
                iconBg = InfoBlueSoft,
                iconTint = InfoBlue,
                title = "Pantau faskes aktif terdekat",
                showChevron = true,
                onClick = onOpenPoskoMap
            )

            // Official Source Badge
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = TriageGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (quake.isLive) {
                                "Data Real-Time Resmi: BMKG Indonesia"
                            } else {
                                "Data Cadangan Resmi: BMKG Indonesia (Offline)"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkDark
                        )
                    }
                    if (quake.felt.isNotBlank()) {
                        Text(
                            text = "Dirasakan (MMI): ${quake.felt}",
                            fontSize = 11.5.sp,
                            color = InkMuted
                        )
                    }
                }
            }
        }
    }
}

@SuppressLint("ClickableViewAccessibility")
@Composable
private fun EpicenterMiniMap(
    latitude: Double,
    longitude: Double,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember {
        configureOsmDroid(context)
        MapView(context).apply {
            setTileSource(EsriWorldStreetTileSource)
            setMultiTouchControls(false)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            setOnTouchListener { _, _ -> true }
            controller.setZoom(10.5)
            controller.setCenter(GeoPoint(latitude, longitude))
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        mapView.onResume()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onPause()
            mapView.onDetach()
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { map ->
            map.controller.setCenter(GeoPoint(latitude, longitude))
            map.invalidate()
        }
    )
}

@Composable
private fun QuickSafetyActionCard(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    showChevron: Boolean,
    onClick: (() -> Unit)?
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        color = SurfaceCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = iconBg,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = InkDark,
                modifier = Modifier.weight(1f)
            )

            if (showChevron) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = InkMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
