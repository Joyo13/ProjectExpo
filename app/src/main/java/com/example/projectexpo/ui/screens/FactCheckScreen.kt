package com.example.projectexpo.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projectexpo.data.local.TasSiagaDefaults
import com.example.projectexpo.data.model.FactCheckItem
import com.example.projectexpo.data.model.FactVerdict
import com.example.projectexpo.ui.theme.CardBorder
import com.example.projectexpo.ui.theme.InkDark
import com.example.projectexpo.ui.theme.InkMuted
import com.example.projectexpo.ui.theme.SurfaceBg
import com.example.projectexpo.ui.theme.SurfaceCard
import com.example.projectexpo.ui.theme.TealPrimary
import com.example.projectexpo.ui.theme.TealSoft
import com.example.projectexpo.ui.theme.TriageGreen
import com.example.projectexpo.ui.theme.TriageGreenSoft
import com.example.projectexpo.ui.theme.TriageRed

private val factFilterOptions = listOf(
    "Semua",
    "Hoaks Bencana",
    "Cek Obat/Air",
    "Tas Siaga"
)

@Composable
fun FactCheckScreen(
    factCheckItems: List<FactCheckItem>,
    tasSiagaCheckedCount: Int,
    onProfileClick: () -> Unit,
    onOpenTasSiaga: () -> Unit,
    onFactCheckClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf("Semua") }

    val totalTasItems = TasSiagaDefaults.allItems.size

    val filteredItems = remember(factCheckItems, searchQuery, selectedFilter) {
        val q = searchQuery.trim()
        factCheckItems.filter { item ->
            val matchesFilter = when (selectedFilter) {
                "Semua", "Tas Siaga" -> true
                else -> item.category.equals(selectedFilter, ignoreCase = true)
            }
            val matchesQuery = q.isBlank() ||
                item.headline.contains(q, ignoreCase = true) ||
                item.summary.contains(q, ignoreCase = true) ||
                item.authority.contains(q, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceBg)
    ) {
        // Top Bar matching Screenshot #9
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
                            text = "Cek Fakta & Siaga",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkDark
                        )
                        Text(
                            text = "Verifikasi informasi kesehatan & kesiapsiagaan",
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
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Cari isu kesehatan, air, atau obat...",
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

            // Horizontal FilterChips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    factFilterOptions.forEach { option ->
                        val isSelected = selectedFilter == option
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable {
                                    if (option == "Tas Siaga") {
                                        onOpenTasSiaga()
                                    } else {
                                        selectedFilter = option
                                    }
                                },
                            color = if (isSelected) TealSoft else SurfaceCard,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) TealPrimary else CardBorder
                            )
                        ) {
                            Text(
                                text = option,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) TealPrimary else InkDark,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // Solid Teal Banner: Checklist Tas Siaga Kesehatan
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenTasSiaga),
                    color = TealPrimary,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Kesiapsiagaan Keluarga",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.85f),
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Checklist Tas Siaga Kesehatan",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "($tasSiagaCheckedCount/$totalTasItems item siap)",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.92f),
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Surface(
                            color = Color.White.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.MedicalServices,
                                    contentDescription = "Tas Siaga",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Fact Check Cards
            if (filteredItems.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = SurfaceCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CardBorder)
                    ) {
                        Text(
                            text = "Tidak ditemukan artikel cek fakta untuk \"$searchQuery\".",
                            fontSize = 13.sp,
                            color = InkMuted,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(filteredItems, key = { it.id }) { item ->
                    FactCheckCard(
                        item = item,
                        onClick = { onFactCheckClick(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FactCheckCard(
    item: FactCheckItem,
    onClick: () -> Unit
) {
    val isHoax = item.verdict == FactVerdict.HOAKS

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = SurfaceCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CardBorder)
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
                Surface(
                    color = if (isHoax) TriageRed else TriageGreenSoft,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = item.verdict.listBadge,
                        color = if (isHoax) Color.White else TriageGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = item.updatedAgo,
                    fontSize = 11.sp,
                    color = InkMuted
                )
            }

            Text(
                text = item.headline,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = InkDark,
                lineHeight = 19.sp
            )

            Text(
                text = item.summary,
                fontSize = 12.sp,
                color = Color(0xFF475569),
                lineHeight = 17.sp
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = TriageGreen,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Sumber Resmi: ${item.authority}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TealPrimary
                )
            }
        }
    }
}
