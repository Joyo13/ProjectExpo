package com.example.projectexpo.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.projectexpo.data.model.Posko
import com.example.projectexpo.data.model.SafetyReport
import com.example.projectexpo.data.model.SafetyReportType
import com.example.projectexpo.data.model.SafetyStatus
import com.example.projectexpo.data.model.UserSession
import com.example.projectexpo.ui.theme.CardBorder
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

private enum class SafetyListTab {
    CARI_KELUARGA,
    TERDATA_SELAMAT
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SafetyCheckScreen(
    safetyReports: List<SafetyReport>,
    poskos: List<Posko>,
    session: UserSession,
    userSafePosko: String?,
    publishedNotice: String? = null,
    onNoticeConsumed: () -> Unit = {},
    onProfileClick: () -> Unit,
    onOpenMissingPersonForm: () -> Unit,
    onMarkUserSafe: (name: String, poskoName: String, note: String) -> Unit,
    onMarkPersonFound: (reportId: String, foundLocation: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by rememberSaveable { mutableStateOf(SafetyListTab.CARI_KELUARGA) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }

    var showMarkSafeSheet by rememberSaveable { mutableStateOf(false) }
    var selectedMissingPersonId by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(publishedNotice) {
        if (!publishedNotice.isNullOrBlank()) {
            activeTab = SafetyListTab.CARI_KELUARGA
            snackbarHostState.showSnackbar(publishedNotice)
            onNoticeConsumed()
        }
    }

    val missingTabItems = remember(safetyReports) {
        safetyReports.filter { it.type == SafetyReportType.MISSING }
    }
    val safeTabItems = remember(safetyReports) {
        safetyReports.filter {
            it.type == SafetyReportType.SAFE || it.status == SafetyStatus.DITEMUKAN_AMAN
        }
    }

    val currentList = if (activeTab == SafetyListTab.CARI_KELUARGA) missingTabItems else safeTabItems
    val filteredList = remember(currentList, searchQuery) {
        val q = searchQuery.trim()
        if (q.isBlank()) {
            currentList
        } else {
            currentList.filter { item ->
                item.name.contains(q, ignoreCase = true) ||
                    item.lastLocation.contains(q, ignoreCase = true) ||
                    item.description.contains(q, ignoreCase = true)
            }
        }
    }

    val selectedMissingPerson = safetyReports.firstOrNull { it.id == selectedMissingPersonId }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceBg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Custom Top Bar matching Screenshot #8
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Selamat & Cari Keluarga",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkDark
                            )
                            Text(
                                text = "Pendataan penyintas terintegrasi Posko PMI",
                                fontSize = 11.5.sp,
                                color = InkMuted
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onProfileClick),
                            color = TealSoft,
                            shape = CircleShape
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = "Profil & Mode Akses",
                                    tint = TealPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = CardBorder)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = 84.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hero Card: Konfirmasi Kondisi Anda
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = TriageGreenSoft,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFFA7F3D0))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Surface(
                                    color = TriageGreen,
                                    shape = CircleShape,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.VerifiedUser,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Konfirmasi Kondisi Anda",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF065F46)
                                    )
                                    Text(
                                        text = "Kabari keluarga secara instan bahwa Anda berada di zona aman dan bagikan lokasi posko terkini.",
                                        fontSize = 12.sp,
                                        color = Color(0xFF047857),
                                        lineHeight = 17.sp
                                    )
                                }
                            }

                            Button(
                                onClick = { showMarkSafeSheet = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = TriageGreen,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (userSafePosko != null) {
                                        "Anda Terdata Selamat di $userSafePosko ✓"
                                    } else {
                                        "Saya Selamat — Bagikan Lokasi Posko"
                                    },
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Segmented Tab Row
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = SurfaceCard,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CardBorder)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            SafetyTabHeader(
                                label = "Cari Keluarga (${missingTabItems.size})",
                                selected = activeTab == SafetyListTab.CARI_KELUARGA,
                                onClick = { activeTab = SafetyListTab.CARI_KELUARGA },
                                modifier = Modifier.weight(1f)
                            )
                            SafetyTabHeader(
                                label = "Terdata Selamat (${safeTabItems.size})",
                                selected = activeTab == SafetyListTab.TERDATA_SELAMAT,
                                onClick = { activeTab = SafetyListTab.TERDATA_SELAMAT },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Live Search Bar
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = "Cari nama anggota keluarga atau posko...",
                                fontSize = 13.sp,
                                color = Color(0xFF94A3B8)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Cari",
                                tint = InkMuted
                            )
                        },
                        singleLine = true,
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

                // Survivor Cards
                if (filteredList.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = SurfaceCard,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CardBorder)
                        ) {
                            Text(
                                text = "Tidak ada data yang cocok dengan pencarian \"$searchQuery\".",
                                fontSize = 13.sp,
                                color = InkMuted,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(filteredList, key = { it.id }) { person ->
                        SurvivorCard(
                            person = person,
                            onClick = {
                                if (person.status == SafetyStatus.BELUM_DITEMUKAN) {
                                    selectedMissingPersonId = person.id
                                }
                            }
                        )
                    }
                }
            }
        }

        // Floating Pill FAB: + Lapor Orang Hilang -> navigates to #14
        ExtendedFloatingActionButton(
            onClick = onOpenMissingPersonForm,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .height(46.dp),
            shape = RoundedCornerShape(999.dp),
            containerColor = TealPrimary,
            contentColor = Color.White
        ) {
            Icon(
                imageVector = Icons.Rounded.PersonAdd,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "+ Lapor Orang Hilang",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 72.dp, start = 12.dp, end = 12.dp)
        )
    }

    // Modal Bottom Sheet 1: Konfirmasi Saya Selamat
    if (showMarkSafeSheet) {
        val defaultPosko = poskos.firstOrNull()?.shortName ?: "Posko Tegalrejo"
        var userName by rememberSaveable { mutableStateOf(session.displayName) }
        var selectedPosko by rememberSaveable { mutableStateOf(userSafePosko ?: defaultPosko) }
        var note by rememberSaveable { mutableStateOf("") }

        ModalBottomSheet(
            onDismissRequest = { showMarkSafeSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Konfirmasi Status Selamat",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkDark
                )

                OutlinedTextField(
                    value = userName,
                    onValueChange = { userName = it },
                    label = { Text("Nama Anda") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Pilih Lokasi Posko / Tempat Aman",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InkDark
                )

                val poskoChoices = remember(poskos) {
                    (poskos.map { it.shortName } + "Rumah / Titik Kumpul Aman").distinct()
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    poskoChoices.forEach { choice ->
                        FilterChip(
                            selected = selectedPosko == choice,
                            onClick = { selectedPosko = choice },
                            label = { Text(choice, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TealSoft,
                                selectedLabelColor = TealPrimary
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Catatan Singkat (Opsional)") },
                    placeholder = { Text("Contoh: Bersama 2 anggota keluarga, kondisi sehat") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        onMarkUserSafe(userName, selectedPosko, note)
                        showMarkSafeSheet = false
                        activeTab = SafetyListTab.TERDATA_SELAMAT
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TriageGreen)
                ) {
                    Text(
                        text = "Simpan Status Selamat",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }

    // Modal Bottom Sheet 2: Detail Penyintas Belum Ditemukan -> Tandai Ditemukan
    if (selectedMissingPerson != null) {
        val defaultPosko = poskos.firstOrNull()?.name ?: "Posko Kesehatan Tegalrejo"
        var foundLocation by rememberSaveable(selectedMissingPerson.id) {
            mutableStateOf(defaultPosko)
        }

        ModalBottomSheet(
            onDismissRequest = { selectedMissingPersonId = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = selectedMissingPerson.displayNameWithAge,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkDark
                )
                Surface(
                    color = TriageAmberSoft,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = selectedMissingPerson.status.badgeLabel,
                        color = TriageAmber,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = selectedMissingPerson.description,
                    fontSize = 13.sp,
                    color = Color(0xFF475569),
                    lineHeight = 19.sp
                )
                OutlinedTextField(
                    value = foundLocation,
                    onValueChange = { foundLocation = it },
                    label = { Text("Lokasi Ditemukan / Posko") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onMarkPersonFound(selectedMissingPerson.id, foundLocation)
                        selectedMissingPersonId = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TriageGreen)
                ) {
                    Text(
                        text = "Saya Melihatnya / Tandai Ditemukan",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun SafetyTabHeader(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 12.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) TealPrimary else InkMuted,
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp)
                .background(if (selected) TealPrimary else Color.Transparent)
        )
    }
}

@Composable
private fun SurvivorCard(
    person: SafetyReport,
    onClick: () -> Unit
) {
    val isMissing = person.status == SafetyStatus.BELUM_DITEMUKAN
    val badgeBg = if (isMissing) TriageAmberSoft else TriageGreenSoft
    val badgeFg = if (isMissing) TriageAmber else TriageGreen

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = isMissing, onClick = onClick),
        color = SurfaceCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Rounded 56dp Avatar with Initials Fallback
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isMissing) TriageAmberSoft else TealSoft),
                contentAlignment = Alignment.Center
            ) {
                val initials = person.name
                    .split(" ")
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("") { it.first().uppercase() }
                    .ifBlank { "?" }
                Text(
                    text = initials,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isMissing) TriageAmber else TealPrimary
                )

                if (!person.photoUri.isNullOrBlank()) {
                    AsyncImage(
                        model = person.photoUri,
                        contentDescription = person.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = person.displayNameWithAge,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkDark
                )

                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = person.status.badgeLabel,
                        color = badgeFg,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Text(
                    text = person.description,
                    fontSize = 12.sp,
                    color = Color(0xFF475569),
                    lineHeight = 17.sp
                )

                Text(
                    text = "${person.reportedBy} • ${person.timestampText}",
                    fontSize = 11.sp,
                    color = InkMuted
                )
            }
        }
    }
}
