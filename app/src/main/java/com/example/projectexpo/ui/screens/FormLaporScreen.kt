package com.example.projectexpo.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.example.projectexpo.ui.theme.TealPrimary
import com.example.projectexpo.ui.theme.TriageAmber
import com.example.projectexpo.ui.theme.TriageAmberSoft
import com.example.projectexpo.ui.theme.TriageGreen
import com.example.projectexpo.ui.theme.TriageGreenSoft
import com.example.projectexpo.ui.theme.TriageRed
import com.example.projectexpo.ui.theme.TriageRedSoft

@Composable
fun FormLaporScreen(
    modifier: Modifier = Modifier
) {
    var urgency by rememberSaveable { mutableStateOf("Darurat") }
    var location by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var submittedNote by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Kirim Laporan Lapangan",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = InkDark
        )
        Text(
            text = "Form placeholder untuk melaporkan kondisi darurat medis, kebutuhan logistik, atau hambatan akses.",
            style = MaterialTheme.typography.bodySmall,
            color = InkMuted
        )

        if (submittedNote != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = TriageGreenSoft,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Text(
                    text = submittedNote.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = TriageGreen,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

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
                    text = "Tingkat Prioritas",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = InkDark
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UrgencyOptionChip(
                        label = "Darurat",
                        selected = urgency == "Darurat",
                        selectedBg = TriageRedSoft,
                        selectedText = TriageRed,
                        onClick = { urgency = "Darurat" }
                    )
                    UrgencyOptionChip(
                        label = "Waspada",
                        selected = urgency == "Waspada",
                        selectedBg = TriageAmberSoft,
                        selectedText = TriageAmber,
                        onClick = { urgency = "Waspada" }
                    )
                    UrgencyOptionChip(
                        label = "Info Umum",
                        selected = urgency == "Info Umum",
                        selectedBg = TriageGreenSoft,
                        selectedText = TriageGreen,
                        onClick = { urgency = "Info Umum" }
                    )
                }

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Lokasi Kejadian") },
                    placeholder = { Text("contoh: Jl. Melati No. 12, RT 03") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Jenis Kebutuhan / Kejadian") },
                    placeholder = { Text("contoh: Evakuasi, Obat-obatan, Banjir") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Keterangan Singkat") },
                    placeholder = { Text("Jelaskan kondisi warga dan jumlah orang yang membutuhkan bantuan") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        val locText = location.ifBlank { "Lokasi belum diisi" }
                        submittedNote = "Laporan simulasi ($urgency) untuk \"$locText\" tersimpan sementara."
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TealPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Kirim Laporan (Simulasi)",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun UrgencyOptionChip(
    label: String,
    selected: Boolean,
    selectedBg: Color,
    selectedText: Color,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = selectedBg,
            selectedLabelColor = selectedText
        )
    )
}

@Preview(showBackground = true)
@Composable
private fun FormLaporScreenPreview() {
    ProjectExpoTheme {
        FormLaporScreen()
    }
}
