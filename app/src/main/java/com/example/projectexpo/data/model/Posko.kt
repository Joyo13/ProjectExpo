package com.example.projectexpo.data.model

enum class SupplyStatus(val label: String) {
    CUKUP("Cukup"),
    MENIPIS("Menipis"),
    HABIS("Habis")
}

data class Posko(
    val id: String,
    val shortName: String,
    val name: String,
    val facilityType: String,
    val isActiveSafe: Boolean,
    val addressAndNote: String,
    val latitude: Double,
    val longitude: Double,
    val updatedTimeAgo: String,
    val distanceLabel: String,
    val medicalStaffCount: Int,
    val waterStatus: SupplyStatus,
    val medicineStatus: SupplyStatus,
    val currentOccupancy: Int,
    val maxCapacity: Int,
    val services: List<String>,
    val imageUrl: String?
) {
    val capacityLabel: String
        get() = "$currentOccupancy/$maxCapacity"

    val medicalStaffLabel: String
        get() = "$medicalStaffCount Nakes"
}
