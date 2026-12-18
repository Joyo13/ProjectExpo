package com.example.projectexpo.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.projectexpo.ui.theme.CardBorder
import com.example.projectexpo.ui.theme.InkDark
import com.example.projectexpo.ui.theme.InkMuted
import com.example.projectexpo.ui.theme.ProjectExpoTheme
import com.example.projectexpo.ui.theme.SurfaceCard
import com.example.projectexpo.ui.theme.TriageAmber
import com.example.projectexpo.ui.theme.TriageAmberSoft
import com.example.projectexpo.ui.theme.TriageGreen
import com.example.projectexpo.ui.theme.TriageGreenSoft

private data class DummySafetyRecord(
    val name: String,
    val status: String,
    val locationNote: String,
    val isSafe: Boolean
)

private val dummySafetyRecords = listOf(
    DummySafetyRecord(
        name = "Siti Rahmawati",
        status = "Aman",
        locationNote = "Posko SDN 01 Sukamaju • 10 menit lalu",
        isSafe = true
    ),
    DummySafetyRecord(
        name = "Budi Santoso",
        status = "Menunggu Kabar",
        locationNote = "Terakhir terpantau di RW 03 • 35 menit lalu",
        isSafe = false
    ),
    DummySafetyRecord(
        name = "Hendra Wijaya",
        status = "Aman",
        locationNote = "Berada di rumah keluarga • 1 jam lalu",
        isSafe = true
    )
)

@Composable
fun SelamatCariScreen(
    modifier: Modifier = Modifier
) {
    var markedSafe by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val filteredRecords = dummySafetyRecords.filter { record ->
        searchQuery.isBlank() ||
            record.name.contains(searchQuery, ignoreCase = true) ||
            record.locationNote.contains(searchQuery, ignoreCase = true)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = if (markedSafe) TriageGreenSoft else SurfaceCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (markedSafe) "Status Anda: Aman (Simulasi)" else "Kabari Kondisi Anda",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (markedSafe) TriageGreen else InkDark
                    )
                    Text(
                        text = if (markedSafe) {
                            "Status keselamatan Anda telah ditandai aman secara lokal. Sinkronisasi server akan aktif di tahap berikutnya."
                        } else {
                            "Tandai diri Anda aman agar keluarga dan relawan dapat memantau kondisi dengan cepat."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                    Button(
                        onClick = { markedSafe = !markedSafe },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TriageGreen,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = if (markedSafe) "Ubah Status" else "Saya Dalam Kondisi Aman",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Cari Keluarga atau Posko") },
                placeholder = { Text("Ketik nama atau lokasi...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Text(
                text = "Daftar Status Warga (Data Dummy)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = InkDark
            )
        }

        if (filteredRecords.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Text(
                        text = "Tidak ada data yang cocok dengan pencarian \"$searchQuery\".",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(filteredRecords) { record ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = record.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = InkDark
                            )
                            Text(
                                text = record.locationNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted
                            )
                        }

                        Surface(
                            color = if (record.isSafe) TriageGreenSoft else TriageAmberSoft,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = record.status,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (record.isSafe) TriageGreen else TriageAmber,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SelamatCariScreenPreview() {
    ProjectExpoTheme {
        SelamatCariScreen()
    }
}
