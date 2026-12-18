package com.example.projectexpo.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.projectexpo.data.model.BmkgQuake
import com.example.projectexpo.data.model.EmergencyReport
import com.example.projectexpo.data.model.Posko
import com.example.projectexpo.data.model.ReportCategory
import com.example.projectexpo.data.model.ReportPriority
import com.example.projectexpo.data.model.UserSession
import com.example.projectexpo.data.repository.LocalSeederRepository
import com.example.projectexpo.ui.theme.CardBorder
import com.example.projectexpo.ui.theme.InfoBlue
import com.example.projectexpo.ui.theme.InfoBlueSoft
import com.example.projectexpo.ui.theme.InkDark
import com.example.projectexpo.ui.theme.InkMuted
import com.example.projectexpo.ui.theme.SurfaceCard
import com.example.projectexpo.ui.theme.TealPrimary
import com.example.projectexpo.ui.theme.TealSoft
import com.example.projectexpo.ui.theme.TriageAmber
import com.example.projectexpo.ui.theme.TriageAmberSoft
import com.example.projectexpo.ui.theme.TriageGreen
import com.example.projectexpo.ui.theme.TriageGreenSoft
import com.example.projectexpo.ui.theme.TriageRed
import com.example.projectexpo.ui.theme.TriageRedSoft
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.util.GeoPoint
import org.osmdroid.util.MapTileIndex
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.io.File

enum class MapFilter(val label: String, val dotColor: Color?) {
    SEMUA("Semua", null),
    KRITIS("Kritis", TriageRed),
    POSKO("Posko/Faskes", InfoBlue),
    AIR_SANITASI("Air & Sanitasi", null),
    WABAH("Wabah", null)
}

@Composable
fun PetaSiagaScreen(
    reports: List<EmergencyReport>,
    poskos: List<Posko>,
    quake: BmkgQuake,
    session: UserSession,
    highlightedReportId: String? = null,
    requestedFilter: MapFilter? = null,
    onFilterConsumed: () -> Unit = {},
    onBmkgBannerClick: () -> Unit,
    onReportClick: (String) -> Unit,
    onPoskoClick: (String) -> Unit,
    onProfileClick: () -> Unit,
    onLaporDaruratClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by rememberSaveable { mutableStateOf(MapFilter.SEMUA) }
    var selectedReportId by rememberSaveable { mutableStateOf(reports.firstOrNull()?.id.orEmpty()) }

    LaunchedEffect(highlightedReportId) {
        if (!highlightedReportId.isNullOrBlank()) {
            selectedFilter = MapFilter.SEMUA
            selectedReportId = highlightedReportId
        }
    }

    LaunchedEffect(requestedFilter) {
        if (requestedFilter != null) {
            selectedFilter = requestedFilter
            onFilterConsumed()
        }
    }

    val filteredReports = remember(reports, selectedFilter) {
        when (selectedFilter) {
            MapFilter.SEMUA -> reports
            MapFilter.KRITIS -> reports.filter { it.priority == ReportPriority.KRITIS }
            MapFilter.POSKO -> emptyList()
            MapFilter.AIR_SANITASI -> reports.filter { ReportCategory.AIR_SANITASI in it.categories }
            MapFilter.WABAH -> reports.filter { ReportCategory.WABAH in it.categories }
        }
    }

    val filteredPoskos = remember(poskos, selectedFilter) {
        when (selectedFilter) {
            MapFilter.SEMUA, MapFilter.POSKO -> poskos
            else -> emptyList()
        }
    }

    LaunchedEffect(filteredReports) {
        if (filteredReports.isNotEmpty() && filteredReports.none { it.id == selectedReportId }) {
            selectedReportId = filteredReports.first().id
        }
    }

    val activeReport = filteredReports.firstOrNull { it.id == selectedReportId }
        ?: filteredReports.firstOrNull()
    val nearestPosko = filteredPoskos.firstOrNull()

    Box(modifier = modifier.fillMaxSize()) {
        // Full-bleed OSMDroid Map
        SiagaOsmMapView(
            reports = filteredReports,
            poskos = filteredPoskos,
            selectedReportId = selectedReportId,
            onSelectReport = { report ->
                if (selectedReportId == report.id) {
                    onReportClick(report.id)
                } else {
                    selectedReportId = report.id
                }
            },
            onSelectPosko = { posko ->
                onPoskoClick(posko.id)
            },
            modifier = Modifier.fillMaxSize()
        )

        // Top Floating Overlays: Red BMKG Banner + FilterChips + Profile Avatar
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Red BMKG Banner
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onBmkgBannerClick),
                color = TriageRed,
                shape = RoundedCornerShape(12.dp),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = "Peringatan BMKG",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = quake.bannerText,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Detail BMKG",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Horizontal Scrollable FilterChips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MapFilter.entries.forEach { filter ->
                    MapFilterPill(
                        filter = filter,
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter }
                    )
                }
            }

            // Floating Profile Avatar Button (top-right below chips)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 12.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onProfileClick),
                    color = SurfaceCard,
                    shape = CircleShape,
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = "Profil & Mode Akses",
                            tint = if (session.isVolunteer) TealPrimary else InkDark,
                            modifier = Modifier.size(22.dp)
                        )
                        if (session.isVolunteer) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(TriageGreen)
                            )
                        }
                    }
                }
            }
        }

        // Bottom Area: Floating Red FAB "Lapor Darurat" + Bottom Preview Card
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            ) {
                ExtendedFloatingActionButton(
                    onClick = onLaporDaruratClick,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .height(44.dp),
                    shape = RoundedCornerShape(999.dp),
                    containerColor = TriageRed,
                    contentColor = Color.White
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Lapor Darurat",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Bottom Preview Card
            if (activeReport != null) {
                NearestReportBottomCard(
                    report = activeReport,
                    onClick = { onReportClick(activeReport.id) },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            } else if (nearestPosko != null) {
                NearestPoskoBottomCard(
                    posko = nearestPosko,
                    onClick = { onPoskoClick(nearestPosko.id) },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun SiagaOsmMapView(
    reports: List<EmergencyReport>,
    poskos: List<Posko>,
    selectedReportId: String,
    onSelectReport: (EmergencyReport) -> Unit,
    onSelectPosko: (Posko) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember {
        configureOsmDroid(context)
        MapView(context).apply {
            setTileSource(EsriWorldStreetTileSource)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            controller.setZoom(14.2)
            controller.setCenter(
                GeoPoint(
                    LocalSeederRepository.DEFAULT_YOGYAKARTA_LAT,
                    LocalSeederRepository.DEFAULT_YOGYAKARTA_LNG
                )
            )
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
            map.overlays.clear()

            reports.forEach { report ->
                val marker = Marker(map).apply {
                    position = GeoPoint(report.latitude, report.longitude)
                    title = report.title
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    val pinHex = when (report.priority) {
                        ReportPriority.KRITIS -> "#DC2626"
                        ReportPriority.SEDANG -> "#D97706"
                        ReportPriority.RENDAH -> "#0F766E"
                    }
                    val showLabel = report.priority == ReportPriority.KRITIS || report.id == selectedReportId
                    icon = createPinDrawable(
                        context = context,
                        circleColor = android.graphics.Color.parseColor(pinHex),
                        pillLabel = if (showLabel) {
                            "${report.priority.label} • #${report.id}"
                        } else {
                            null
                        },
                        pillBgColor = android.graphics.Color.parseColor(pinHex),
                        symbol = "!"
                    )
                    setOnMarkerClickListener { _, _ ->
                        onSelectReport(report)
                        true
                    }
                }
                map.overlays.add(marker)
            }

            poskos.forEach { posko ->
                val marker = Marker(map).apply {
                    position = GeoPoint(posko.latitude, posko.longitude)
                    title = posko.name
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    icon = createPinDrawable(
                        context = context,
                        circleColor = android.graphics.Color.parseColor("#0284C7"),
                        pillLabel = posko.shortName,
                        pillBgColor = android.graphics.Color.parseColor("#0284C7"),
                        symbol = "+"
                    )
                    setOnMarkerClickListener { _, _ ->
                        onSelectPosko(posko)
                        true
                    }
                }
                map.overlays.add(marker)
            }

            map.invalidate()
        }
    )
}

internal val EsriWorldStreetTileSource = object : OnlineTileSourceBase(
    "EsriWorldStreet",
    0,
    18,
    256,
    "",
    arrayOf(
        "https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/"
    )
) {
    override fun getTileURLString(pMapTileIndex: Long): String {
        val z = MapTileIndex.getZoom(pMapTileIndex)
        val x = MapTileIndex.getX(pMapTileIndex)
        val y = MapTileIndex.getY(pMapTileIndex)
        // ArcGIS REST tile URL order is /{z}/{y}/{x}
        return "$baseUrl$z/$y/$x"
    }
}

internal fun configureOsmDroid(context: Context) {
    val config = Configuration.getInstance()
    config.userAgentValue = "SiagaSehat/1.0 (Android; Emergency Health Map)"
    val basePath = File(context.cacheDir, "osmdroid")
    val tileCache = File(basePath, "tiles_esri")
    basePath.mkdirs()
    tileCache.mkdirs()
    config.osmdroidBasePath = basePath
    config.osmdroidTileCache = tileCache
}

private fun createPinDrawable(
    context: Context,
    circleColor: Int,
    pillLabel: String?,
    pillBgColor: Int,
    symbol: String
): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val circleDiameter = (34f * density)
    val circleRadius = circleDiameter / 2f

    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textSize = 11f * density
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    val pillPaddingH = 8f * density
    val pillHeight = if (pillLabel != null) 22f * density else 0f
    val pillGap = if (pillLabel != null) 4f * density else 0f
    val pillWidth = if (pillLabel != null) {
        textPaint.measureText(pillLabel) + pillPaddingH * 2
    } else {
        0f
    }

    val bitmapWidth = maxOf(circleDiameter + 8f * density, pillWidth + 4f * density).toInt()
    val bitmapHeight = (pillHeight + pillGap + circleDiameter + 6f * density).toInt()

    val bitmap = Bitmap.createBitmap(bitmapWidth, bitmapHeight, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val centerX = bitmapWidth / 2f

    if (pillLabel != null) {
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pillBgColor
            style = Paint.Style.FILL
        }
        val pillRect = RectF(
            centerX - pillWidth / 2f,
            0f,
            centerX + pillWidth / 2f,
            pillHeight
        )
        canvas.drawRoundRect(pillRect, pillHeight / 2f, pillHeight / 2f, pillPaint)
        val textY = pillHeight / 2f - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(pillLabel, centerX - textPaint.measureText(pillLabel) / 2f, textY, textPaint)
    }

    val circleCenterY = pillHeight + pillGap + circleRadius + 2f * density

    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
    }
    canvas.drawCircle(centerX, circleCenterY, circleRadius + 2f * density, borderPaint)

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = circleColor
        style = Paint.Style.FILL
    }
    canvas.drawCircle(centerX, circleCenterY, circleRadius, fillPaint)

    val symbolPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textSize = 18f * density
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val symbolY = circleCenterY - (symbolPaint.descent() + symbolPaint.ascent()) / 2f
    canvas.drawText(symbol, centerX - symbolPaint.measureText(symbol) / 2f, symbolY, symbolPaint)

    return BitmapDrawable(context.resources, bitmap)
}

@Composable
private fun MapFilterPill(
    filter: MapFilter,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = when {
        !selected -> SurfaceCard
        filter == MapFilter.KRITIS -> TriageRedSoft
        filter == MapFilter.POSKO -> InfoBlueSoft
        filter == MapFilter.WABAH -> TriageAmberSoft
        else -> TealSoft
    }
    val borderColor = when {
        !selected -> CardBorder
        filter == MapFilter.KRITIS -> TriageRed
        filter == MapFilter.POSKO -> InfoBlue
        filter == MapFilter.WABAH -> TriageAmber
        else -> TealPrimary
    }
    val textColor = when {
        !selected -> InkDark
        filter == MapFilter.KRITIS -> TriageRed
        filter == MapFilter.POSKO -> InfoBlue
        filter == MapFilter.WABAH -> TriageAmber
        else -> TealPrimary
    }

    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick),
        color = bgColor,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (filter.dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(filter.dotColor)
                )
            }
            Text(
                text = filter.label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = textColor
            )
        }
    }
}

@Composable
private fun NearestReportBottomCard(
    report: EmergencyReport,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCritical = report.priority == ReportPriority.KRITIS
    val accentColor = if (isCritical) TriageRed else TriageAmber
    val accentSoft = if (isCritical) TriageRedSoft else TriageAmberSoft

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        color = SurfaceCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, CardBorder),
        shadowElevation = 6.dp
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
                Text(
                    text = if (isCritical) {
                        "Laporan Kritis Terdekat (${report.distanceLabel})"
                    } else {
                        "Laporan Terdekat (${report.distanceLabel})"
                    },
                    fontSize = 11.5.sp,
                    color = InkMuted,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "#${report.id}",
                    fontSize = 12.sp,
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    color = accentSoft,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = accentColor,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "${report.priority.label.uppercase()} • ${report.triageScore}/100",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = report.reportedTimeAgo,
                            fontSize = 11.sp,
                            color = InkMuted
                        )
                    }

                    Text(
                        text = report.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkDark,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 19.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = report.statusNote,
                            fontSize = 11.5.sp,
                            color = InfoBlue,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Detail",
                                fontSize = 12.sp,
                                color = TealPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = TealPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NearestPoskoBottomCard(
    posko: Posko,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        color = SurfaceCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, CardBorder),
        shadowElevation = 6.dp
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
                Text(
                    text = "Posko Kesehatan Terdekat (${posko.distanceLabel})",
                    fontSize = 11.5.sp,
                    color = InkMuted,
                    fontWeight = FontWeight.Medium
                )
                Surface(
                    color = TriageGreenSoft,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = "AKTIF • AMAN",
                        fontSize = 10.sp,
                        color = TriageGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = InfoBlueSoft,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.LocalHospital,
                            contentDescription = null,
                            tint = InfoBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = posko.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${posko.medicalStaffLabel} • Kapasitas ${posko.capacityLabel}",
                        fontSize = 12.sp,
                        color = InkMuted
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Detail",
                        fontSize = 12.sp,
                        color = TealPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = TealPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BmkgDetailDialog(
    quake: BmkgQuake,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = TriageRed
                )
                Text(
                    text = "Info Gempa BMKG",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkDark
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    color = if (quake.isLive) TriageGreenSoft else TriageAmberSoft,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (quake.isLive) "Data Live BMKG TEWS" else "Mode Cadangan (Offline / Fallback)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (quake.isLive) TriageGreen else TriageAmber,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text("Magnitudo: M ${quake.magnitude}", fontWeight = FontWeight.Bold, color = InkDark)
                Text("Wilayah: ${quake.fullRegion}", fontSize = 13.sp, color = InkDark)
                Text("Waktu: ${quake.date} • ${quake.time}", fontSize = 12.5.sp, color = InkMuted)
                Text("Kedalaman: ${quake.depth}", fontSize = 12.5.sp, color = InkMuted)
                Text("Koordinat: ${quake.coordinates}", fontSize = 12.5.sp, color = InkMuted)
                Text("Potensi: ${quake.potential}", fontSize = 12.5.sp, color = InkDark)
                Text("Dirasakan: ${quake.felt}", fontSize = 12.5.sp, color = InkMuted)
            }
        },
        confirmButton = {
            Button(
                onClick = onRefresh,
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Segarkan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = InkMuted)
            }
        }
    )
}
