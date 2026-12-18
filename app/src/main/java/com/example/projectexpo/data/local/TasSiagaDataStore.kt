package com.example.projectexpo.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.tasSiagaStore by preferencesDataStore(name = "tas_siaga_prefs")

data class TasSiagaItem(
    val id: String,
    val group: String,
    val title: String
)

object TasSiagaDefaults {
    val allItems = listOf(
        TasSiagaItem("p3k", "Obat & P3K", "Kotak P3K & Plester Luka"),
        TasSiagaItem("oralit", "Obat & P3K", "Oralit & Obat Diare"),
        TasSiagaItem("obat_rutin", "Obat & P3K", "Obat Rutin Pribadi (7 hari)"),
        TasSiagaItem("masker", "Obat & P3K", "Masker Medis & Hand Sanitizer"),
        TasSiagaItem("antiseptik", "Obat & P3K", "Antiseptik & Perban Steril"),
        TasSiagaItem("air", "Air, Dokumen & Darurat", "Air Minum Kemasan (3 hari)"),
        TasSiagaItem("dokumen", "Air, Dokumen & Darurat", "Fotokopi KTP, BPJS & Buku KIA"),
        TasSiagaItem("senter", "Air, Dokumen & Darurat", "Senter & Powerbank"),
        TasSiagaItem("peluit", "Air, Dokumen & Darurat", "Peluit Darurat"),
        TasSiagaItem("selimut", "Air, Dokumen & Darurat", "Selimut Darurat / Jas Hujan")
    )

    // 6 dari 10 item aktif default = 60% sesuai desain Stitch
    val defaultCheckedIds = setOf("p3k", "oralit", "masker", "air", "senter", "selimut")
}

class TasSiagaRepository(private val context: Context) {
    private val checkedKey = stringSetPreferencesKey("checked_item_ids")

    val checkedIdsFlow: Flow<Set<String>> = context.tasSiagaStore.data.map { prefs ->
        prefs[checkedKey] ?: TasSiagaDefaults.defaultCheckedIds
    }

    suspend fun toggleItem(itemId: String) {
        context.tasSiagaStore.edit { prefs ->
            val current = (prefs[checkedKey] ?: TasSiagaDefaults.defaultCheckedIds).toMutableSet()
            if (itemId in current) current.remove(itemId) else current.add(itemId)
            prefs[checkedKey] = current
        }
    }
}
