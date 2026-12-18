package com.example.projectexpo.data.model

enum class UserRole(val displayLabel: String) {
    GUEST_WARGA("Warga (Tanpa Login)"),
    WARGA_TERDAFTAR("Warga Terdaftar"),
    RELAWAN("Relawan / Nakes Terverifikasi")
}

data class UserSession(
    val uid: String = "guest-local-device",
    val role: UserRole = UserRole.GUEST_WARGA,
    val displayName: String = "Warga Siaga",
    val emailOrPhone: String = "",
    val orgCode: String? = null,
    val isAuthenticated: Boolean = false
) {
    val isVolunteer: Boolean
        get() = role == UserRole.RELAWAN
}
