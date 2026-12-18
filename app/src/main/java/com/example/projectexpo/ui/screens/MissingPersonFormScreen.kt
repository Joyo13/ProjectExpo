package com.example.projectexpo.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.projectexpo.ui.theme.CardBorder
import com.example.projectexpo.ui.theme.InfoBlue
import com.example.projectexpo.ui.theme.InkDark
import com.example.projectexpo.ui.theme.InkMuted
import com.example.projectexpo.ui.theme.SurfaceBg
import com.example.projectexpo.ui.theme.SurfaceCard
import com.example.projectexpo.ui.theme.TealPrimary
import com.example.projectexpo.ui.theme.TealSoft
import com.example.projectexpo.ui.theme.TriageRed
import java.io.File

data class MissingPersonSubmission(
    val name: String,
    val ageGenderLabel: String,
    val lastLocation: String,
    val specialMarksAndMedical: String,
    val reporterPhone: String,
    val photoUri: String?
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MissingPersonFormScreen(
    onBack: () -> Unit,
    onPublish: (MissingPersonSubmission) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var fullName by rememberSaveable { mutableStateOf("") }
    var ageGender by rememberSaveable { mutableStateOf("") }
    var lastLocation by rememberSaveable { mutableStateOf("") }
    var specialMarks by rememberSaveable { mutableStateOf("") }
    var reporterPhone by rememberSaveable { mutableStateOf("") }
    var photoUri by rememberSaveable { mutableStateOf<String?>(null) }

    var nameError by rememberSaveable { mutableStateOf<String?>(null) }
    var ageGenderError by rememberSaveable { mutableStateOf<String?>(null) }
    var locationError by rememberSaveable { mutableStateOf<String?>(null) }
    var phoneError by rememberSaveable { mutableStateOf<String?>(null) }

    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var showPhotoChooserSheet by rememberSaveable { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            photoUri = uri.toString()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && pendingCameraUri != null) {
            photoUri = pendingCameraUri.toString()
        }
    }

    fun launchCameraSafe() {
        try {
            val photoDir = File(context.cacheDir, "camera_photos").apply { mkdirs() }
            val photoFile = File(photoDir, "missing_${System.currentTimeMillis()}.jpg")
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

    fun validateAndPublish() {
        val cleanName = fullName.trim()
        val cleanAgeGender = ageGender.trim()
        val cleanLocation = lastLocation.trim()
        val cleanPhone = reporterPhone.trim()
        val digitsCount = cleanPhone.count { it.isDigit() }

        nameError = if (cleanName.isBlank()) "Nama lengkap wajib diisi." else null
        ageGenderError = if (cleanAgeGender.isBlank()) "Usia & jenis kelamin wajib diisi." else null
        locationError = if (cleanLocation.isBlank()) "Lokasi terakhir terlihat wajib diisi." else null
        phoneError = if (digitsCount < 10) "Masukkan nomor kontak valid minimal 10 digit." else null

        if (nameError == null && ageGenderError == null && locationError == null && phoneError == null) {
            onPublish(
                MissingPersonSubmission(
                    name = cleanName,
                    ageGenderLabel = cleanAgeGender,
                    lastLocation = cleanLocation,
                    specialMarksAndMedical = specialMarks.trim(),
                    reporterPhone = cleanPhone,
                    photoUri = photoUri
                )
            )
        }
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
                            text = "Lapor Orang Hilang",
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkDark
                        )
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
                            onClick = { validateAndPublish() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TealPrimary,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Upload,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Publikasikan ke Papan Pencarian",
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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Dashed Photo Upload Card
            DashedPhotoPickerCard(
                photoUri = photoUri,
                onPickClick = { showPhotoChooserSheet = true },
                onClearClick = { photoUri = null }
            )

            // White Form Input Card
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
                    MissingFormField(
                        label = "Nama Lengkap",
                        value = fullName,
                        onValueChange = {
                            fullName = it
                            nameError = null
                        },
                        placeholder = "Contoh: Siti Aminah",
                        errorText = nameError
                    )

                    MissingFormField(
                        label = "Usia & Jenis Kelamin",
                        value = ageGender,
                        onValueChange = {
                            ageGender = it
                            ageGenderError = null
                        },
                        placeholder = "Contoh: 54 tahun, Perempuan",
                        errorText = ageGenderError
                    )

                    MissingFormField(
                        label = "Lokasi Terakhir Terlihat / Posko",
                        value = lastLocation,
                        onValueChange = {
                            lastLocation = it
                            locationError = null
                        },
                        placeholder = "Contoh: Pasar Trimulyo, Bantul",
                        errorText = locationError
                    )

                    MissingFormField(
                        label = "Ciri Khusus / Kondisi Medis (mis. lansia, butuh obat rutin)",
                        value = specialMarks,
                        onValueChange = { specialMarks = it },
                        placeholder = "Contoh: Mengenakan kerudung cokelat muda, riwayat hipertensi butuh obat rutin",
                        minLines = 3,
                        singleLine = false
                    )

                    MissingFormField(
                        label = "Nomor Kontak Pelapor",
                        value = reporterPhone,
                        onValueChange = {
                            reporterPhone = it
                            phoneError = null
                        },
                        placeholder = "0812-3456-7890",
                        keyboardType = KeyboardType.Phone,
                        errorText = phoneError
                    )
                }
            }

            // Privacy Notice Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = InkMuted,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Data hanya digunakan untuk pencarian pascabencana.",
                    fontSize = 11.5.sp,
                    color = InkMuted
                )
            }
        }
    }

    if (showPhotoChooserSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPhotoChooserSheet = false },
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
                    text = "Unggah Foto Terbaru",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkDark
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            showPhotoChooserSheet = false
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
                            showPhotoChooserSheet = false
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
fun DashedPhotoPickerCard(
    photoUri: String?,
    onPickClick: () -> Unit,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfaceCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFF0FDFA))
                .drawBehind {
                    val strokeWidth = 1.5.dp.toPx()
                    val radius = 12.dp.toPx()
                    drawRoundRect(
                        color = TealPrimary.copy(alpha = 0.55f),
                        cornerRadius = CornerRadius(radius, radius),
                        style = Stroke(
                            width = strokeWidth,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                        )
                    )
                }
                .clickable(onClick = onPickClick)
                .padding(18.dp),
            contentAlignment = Alignment.Center
        ) {
            if (photoUri == null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = TealSoft,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.AddAPhoto,
                                contentDescription = "Unggah foto",
                                tint = TealPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Text(
                        text = "Unggah Foto Terbaru",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealPrimary
                    )

                    Text(
                        text = "Foto wajah jelas membantu petugas posko mengenali lebih cepat",
                        fontSize = 11.5.sp,
                        color = InkMuted,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AsyncImage(
                        model = photoUri,
                        contentDescription = "Preview foto terbaru",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(104.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onPickClick,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, TealPrimary)
                        ) {
                            Text(
                                text = "Ganti Foto",
                                color = TealPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        TextButton(onClick = onClearClick) {
                            Text(
                                text = "Hapus",
                                color = TriageRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MissingFormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    errorText: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            text = label,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = InkDark,
            lineHeight = 17.sp
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    fontSize = 13.sp,
                    color = Color(0xFF94A3B8)
                )
            },
            singleLine = singleLine,
            minLines = minLines,
            maxLines = if (singleLine) 1 else 4,
            isError = errorText != null,
            supportingText = if (errorText != null) {
                { Text(text = errorText, color = TriageRed, fontSize = 11.5.sp) }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = TealPrimary,
                unfocusedBorderColor = CardBorder,
                errorBorderColor = TriageRed,
                focusedContainerColor = SurfaceCard,
                unfocusedContainerColor = SurfaceCard
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
