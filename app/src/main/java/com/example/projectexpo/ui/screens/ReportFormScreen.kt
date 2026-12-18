package com.example.projectexpo.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.LocationManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DomainDisabled
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Sick
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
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
import com.example.projectexpo.ui.theme.TriageGreen
import com.example.projectexpo.ui.theme.TriageGreenSoft
import com.example.projectexpo.ui.theme.TriageRed
import com.example.projectexpo.ui.theme.TriageRedSoft
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

data class ReportFormSubmission(
    val category: String,
    val hasSevereInjury: Boolean,
    val hasVulnerableGroup: Boolean,
    val isAccessCutOff: Boolean,
    val victimsMoreThanFive: Boolean,
    val photoUri: String?,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val notes: String
)

private data class PrimaryIssueOption(
    val title: String,
    val icon: ImageVector,
    val isCriticalTone: Boolean
)

private val primaryIssueOptions = listOf(
    PrimaryIssueOption("Wabah / Diare / ISPA", Icons.Rounded.Sick, false),
    PrimaryIssueOption("Krisis Air & Sanitasi", Icons.Rounded.WaterDrop, false),
    PrimaryIssueOption("Butuh Obat / Pangan", Icons.Rounded.Medication, false),
    PrimaryIssueOption("Korban Luka / Maternal", Icons.Rounded.Emergency, true),
    PrimaryIssueOption("Faskes Rusak", Icons.Rounded.DomainDisabled, true),
    PrimaryIssueOption("Dukungan Mental", Icons.Rounded.Psychology, false)
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReportFormScreen(
    session: UserSession,
    onBack: () -> Unit,
    onSubmitReport: (ReportFormSubmission) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedCategory by rememberSaveable { mutableStateOf("Korban Luka / Maternal") }
    var hasSevereInjury by rememberSaveable { mutableStateOf(false) }
    var hasVulnerableGroup by rememberSaveable { mutableStateOf(true) }
    var isAccessCutOff by rememberSaveable { mutableStateOf(true) }
    var victimsMoreThanFive by rememberSaveable { mutableStateOf(false) }
    var notes by rememberSaveable { mutableStateOf("") }

    var selectedPhotoUri by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var showPhotoPickerSheet by rememberSaveable { mutableStateOf(false) }

    var latitude by rememberSaveable { mutableDoubleStateOf(-7.8872) }
    var longitude by rememberSaveable { mutableDoubleStateOf(110.3284) }
    var addressLabel by rememberSaveable { mutableStateOf("Trimulyo, Bantul") }
    var isRefreshingGps by rememberSaveable { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedPhotoUri = uri.toString()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && pendingCameraUri != null) {
            selectedPhotoUri = pendingCameraUri.toString()
        }
    }

    fun launchCameraSafe() {
        try {
            val photoDir = File(context.cacheDir, "camera_photos").apply { mkdirs() }
            val photoFile = File(photoDir, "report_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                photoFile
            )
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "Kamera tidak tersedia di perangkat ini. Silakan pilih dari Galeri.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun refreshLocationSafe() {
        if (isRefreshingGps) return
        scope.launch {
            isRefreshingGps = true
            val result = fetchLocationWithFallback(context)
            latitude = result.first
            longitude = result.second
            addressLabel = result.third
            isRefreshingGps = false
        }
    }

    val (rolePillText, rolePillBg, rolePillFg) = when (session.role) {
        UserRole.RELAWAN -> Triple("Relawan", InfoBlueSoft, InfoBlue)
        UserRole.WARGA_TERDAFTAR -> Triple("Warga", TealSoft, TealPrimary)
        UserRole.GUEST_WARGA -> Triple("Tanpa Login", TriageGreenSoft, TriageGreen)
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
                                text = "Form Lapor Darurat",
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkDark
                            )
                            Text(
                                text = "Isi cepat tanpa panik • Triase otomatis",
                                fontSize = 11.5.sp,
                                color = InkMuted
                            )
                        }

                        Surface(
                            color = rolePillBg,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = rolePillText,
                                color = rolePillFg,
                                fontSize = 11.sp,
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
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Button(
                            onClick = {
                                if (selectedCategory.isBlank()) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            "Pilih minimal 1 masalah kesehatan utama terlebih dahulu."
                                        )
                                    }
                                } else {
                                    onSubmitReport(
                                        ReportFormSubmission(
                                            category = selectedCategory,
                                            hasSevereInjury = hasSevereInjury,
                                            hasVulnerableGroup = hasVulnerableGroup,
                                            isAccessCutOff = isAccessCutOff,
                                            victimsMoreThanFive = victimsMoreThanFive,
                                            photoUri = selectedPhotoUri,
                                            latitude = latitude,
                                            longitude = longitude,
                                            address = addressLabel,
                                            notes = notes
                                        )
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TriageRed,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Kirim & Analisis Prioritas",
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
            // Photo Upload Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { showPhotoPickerSheet = true },
                color = SurfaceCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                if (selectedPhotoUri == null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = TealSoft,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.CameraAlt,
                                    contentDescription = "Foto kondisi",
                                    tint = TealPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ambil / Unggah Foto Kondisi",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkDark
                            )
                            Text(
                                text = "Membantu relawan menilai situasi lapangan (opsional)",
                                fontSize = 11.5.sp,
                                color = InkMuted
                            )
                        }

                        Icon(
                            imageVector = Icons.Outlined.AddCircleOutline,
                            contentDescription = "Tambah foto",
                            tint = InkMuted,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AsyncImage(
                            model = selectedPhotoUri,
                            contentDescription = "Preview foto laporan",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Foto Kondisi Terlampir",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = TealPrimary
                            )
                            Text(
                                text = "Ketuk kartu ini untuk mengganti foto",
                                fontSize = 11.5.sp,
                                color = InkMuted
                            )
                        }
                        IconButton(onClick = { selectedPhotoUri = null }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Hapus foto",
                                tint = InkMuted
                            )
                        }
                    }
                }
            }

            // GPS Locked Banner
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { refreshLocationSafe() },
                color = InfoBlueSoft,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFBAE6FD))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MyLocation,
                        contentDescription = "Lokasi GPS",
                        tint = InfoBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isRefreshingGps) "Memperbarui GPS..." else "Lokasi GPS Terkunci",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0369A1)
                        )
                        val coordText = String.format(
                            Locale.US,
                            "%.4f, %.4f • %s",
                            latitude,
                            longitude,
                            addressLabel
                        )
                        Text(
                            text = coordText,
                            fontSize = 11.5.sp,
                            color = InfoBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        color = SurfaceCard,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "Akurat 8m",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = InfoBlue,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Section 1: 2x3 Grid Masalah Kesehatan Utama
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "1. Pilih Masalah Kesehatan Utama",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkDark
                )

                primaryIssueOptions.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { option ->
                            val isSelected = selectedCategory == option.title
                            val selectedBg = if (option.isCriticalTone) TriageRedSoft else TealSoft
                            val selectedBorder = if (option.isCriticalTone) TriageRed else TealPrimary
                            val selectedFg = if (option.isCriticalTone) TriageRed else TealPrimary

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { selectedCategory = option.title },
                                color = if (isSelected) selectedBg else SurfaceCard,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) selectedBorder else CardBorder
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = option.icon,
                                        contentDescription = null,
                                        tint = if (isSelected) selectedFg else InkMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = option.title,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (isSelected) selectedFg else InkDark,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section 2: Kondisi Pemberat (FlowRow multi-select chips)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "2. Kondisi Pemberat (Pilih yang Sesuai)",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkDark
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AggravatingChip(
                        label = "Ada luka berat",
                        selected = hasSevereInjury,
                        onClick = { hasSevereInjury = !hasSevereInjury }
                    )
                    AggravatingChip(
                        label = "Ada ibu hamil/balita/lansia",
                        selected = hasVulnerableGroup,
                        onClick = { hasVulnerableGroup = !hasVulnerableGroup }
                    )
                    AggravatingChip(
                        label = "Akses jalan terputus",
                        selected = isAccessCutOff,
                        onClick = { isAccessCutOff = !isAccessCutOff }
                    )
                    AggravatingChip(
                        label = "Korban > 5 orang",
                        selected = victimsMoreThanFive,
                        onClick = { victimsMoreThanFive = !victimsMoreThanFive }
                    )
                }
            }

            // Section 3: Keterangan Singkat (Opsional)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Keterangan Singkat (Opsional)",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkDark
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    placeholder = {
                        Text(
                            text = "Contoh: Ibu hamil kontraksi tiap 5 menit di Balai RW 04...",
                            fontSize = 13.sp,
                            color = Color(0xFF94A3B8)
                        )
                    },
                    minLines = 3,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TealPrimary,
                        unfocusedBorderColor = CardBorder,
                        focusedContainerColor = SurfaceCard,
                        unfocusedContainerColor = SurfaceCard
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showPhotoPickerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPhotoPickerSheet = false },
            containerColor = SurfaceCard
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Lampiran Foto Kondisi",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkDark
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            showPhotoPickerSheet = false
                            launchCameraSafe()
                        },
                    color = SurfaceBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CameraAlt,
                            contentDescription = null,
                            tint = TealPrimary
                        )
                        Text(
                            text = "Ambil Foto (Kamera)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = InkDark
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            showPhotoPickerSheet = false
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    color = SurfaceBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoLibrary,
                            contentDescription = null,
                            tint = InfoBlue
                        )
                        Text(
                            text = "Pilih dari Galeri",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = InkDark
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AggravatingChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick),
        color = if (selected) TealSoft else SurfaceCard,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, if (selected) TealPrimary else CardBorder)
    ) {
        Text(
            text = label,
            color = if (selected) TealPrimary else InkDark,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Suppress("DEPRECATION")
private suspend fun fetchLocationWithFallback(context: Context): Triple<Double, Double, String> =
    withContext(Dispatchers.IO) {
        val fallback = Triple(-7.8872, 110.3284, "Trimulyo, Bantul")
        try {
            val hasFine = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            val hasCoarse = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            if (!hasFine && !hasCoarse) {
                return@withContext fallback
            }

            val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                ?: return@withContext fallback
            val location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                ?: return@withContext fallback

            val lat = location.latitude
            val lng = location.longitude
            val address = try {
                val geocoder = Geocoder(context, Locale("id", "ID"))
                val results = geocoder.getFromLocation(lat, lng, 1)
                val first = results?.firstOrNull()
                listOfNotNull(first?.subLocality, first?.subAdminArea ?: first?.locality)
                    .joinToString(", ")
                    .ifBlank { "Yogyakarta" }
            } catch (_: Exception) {
                "Yogyakarta"
            }
            Triple(lat, lng, address)
        } catch (_: Exception) {
            fallback
        }
    }
