package com.example.projectexpo.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.projectexpo.data.model.BmkgQuake
import com.example.projectexpo.data.model.EmergencyReport
import com.example.projectexpo.data.model.FactCheckItem
import com.example.projectexpo.data.model.Posko
import com.example.projectexpo.data.model.SafetyReport
import com.example.projectexpo.data.model.UserSession
import com.example.projectexpo.ui.theme.CardBorder
import com.example.projectexpo.ui.theme.InkDark
import com.example.projectexpo.ui.theme.InkMuted
import com.example.projectexpo.ui.theme.SurfaceBg
import com.example.projectexpo.ui.theme.SurfaceCard
import com.example.projectexpo.ui.theme.TealPrimary
import com.example.projectexpo.ui.theme.TealSoft

enum class MainTab(
    val label: String,
    val title: String,
    val icon: ImageVector
) {
    PETA(
        label = "Peta",
        title = "Peta Siaga",
        icon = Icons.Rounded.Map
    ),
    LAPOR(
        label = "Lapor",
        title = "Form Lapor",
        icon = Icons.Rounded.Campaign
    ),
    SELAMAT(
        label = "Selamat",
        title = "Selamat & Cari",
        icon = Icons.Rounded.VerifiedUser
    ),
    CEK_FAKTA(
        label = "Cek Fakta",
        title = "Cek Fakta & Siaga",
        icon = Icons.AutoMirrored.Rounded.FactCheck
    )
}

@Composable
fun MainScaffold(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    onOpenReportForm: () -> Unit,
    reports: List<EmergencyReport>,
    poskos: List<Posko>,
    safetyReports: List<SafetyReport>,
    factCheckItems: List<FactCheckItem>,
    tasSiagaCheckedCount: Int,
    userSafePosko: String?,
    safetyNotice: String?,
    onSafetyNoticeConsumed: () -> Unit,
    quake: BmkgQuake,
    session: UserSession,
    isVolunteerAvailable: Boolean,
    highlightedReportId: String?,
    requestedMapFilter: MapFilter?,
    onMapFilterConsumed: () -> Unit,
    onBmkgBannerClick: () -> Unit,
    onReportClick: (String) -> Unit,
    onPoskoClick: (String) -> Unit,
    onProfileClick: () -> Unit,
    onOpenTasSiaga: () -> Unit,
    onFactCheckClick: (String) -> Unit,
    onToggleVolunteerAvailability: () -> Boolean,
    onVolunteerTakeTask: (String) -> Unit,
    onVolunteerCompleteTask: (String) -> Unit,
    onOpenMissingPersonForm: () -> Unit,
    onMarkUserSafe: (name: String, poskoName: String, note: String) -> Unit,
    onMarkPersonFound: (reportId: String, foundLocation: String) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = SurfaceBg,
        contentWindowInsets = WindowInsets(0.dp),
        bottomBar = {
            Column {
                HorizontalDivider(color = CardBorder)
                NavigationBar(
                    containerColor = SurfaceCard,
                    contentColor = InkDark,
                    tonalElevation = 0.dp
                ) {
                    MainTab.entries.forEach { tab ->
                        val isSelected = selectedTab == tab
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                if (tab == MainTab.LAPOR && !session.isVolunteer) {
                                    onOpenReportForm()
                                } else {
                                    onSelectTab(tab)
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = TealPrimary,
                                selectedTextColor = TealPrimary,
                                indicatorColor = TealSoft,
                                unselectedIconColor = InkMuted,
                                unselectedTextColor = InkMuted
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (selectedTab) {
            MainTab.PETA -> PetaSiagaScreen(
                reports = reports,
                poskos = poskos,
                quake = quake,
                session = session,
                highlightedReportId = highlightedReportId,
                requestedFilter = requestedMapFilter,
                onFilterConsumed = onMapFilterConsumed,
                onBmkgBannerClick = onBmkgBannerClick,
                onReportClick = onReportClick,
                onPoskoClick = onPoskoClick,
                onProfileClick = onProfileClick,
                onLaporDaruratClick = onOpenReportForm,
                modifier = contentModifier
            )

            MainTab.LAPOR -> {
                if (session.isVolunteer) {
                    VolunteerDashboardScreen(
                        reports = reports,
                        session = session,
                        isAvailable = isVolunteerAvailable,
                        onToggleAvailability = onToggleVolunteerAvailability,
                        onViewReportDetail = onReportClick,
                        onTakeTask = onVolunteerTakeTask,
                        onCompleteTask = onVolunteerCompleteTask,
                        onCreateFieldReport = onOpenReportForm,
                        modifier = contentModifier
                    )
                } else {
                    PetaSiagaScreen(
                        reports = reports,
                        poskos = poskos,
                        quake = quake,
                        session = session,
                        highlightedReportId = highlightedReportId,
                        requestedFilter = requestedMapFilter,
                        onFilterConsumed = onMapFilterConsumed,
                        onBmkgBannerClick = onBmkgBannerClick,
                        onReportClick = onReportClick,
                        onPoskoClick = onPoskoClick,
                        onProfileClick = onProfileClick,
                        onLaporDaruratClick = onOpenReportForm,
                        modifier = contentModifier
                    )
                }
            }

            MainTab.SELAMAT -> SafetyCheckScreen(
                safetyReports = safetyReports,
                poskos = poskos,
                session = session,
                userSafePosko = userSafePosko,
                publishedNotice = safetyNotice,
                onNoticeConsumed = onSafetyNoticeConsumed,
                onProfileClick = onProfileClick,
                onOpenMissingPersonForm = onOpenMissingPersonForm,
                onMarkUserSafe = onMarkUserSafe,
                onMarkPersonFound = onMarkPersonFound,
                modifier = contentModifier
            )

            MainTab.CEK_FAKTA -> FactCheckScreen(
                factCheckItems = factCheckItems,
                tasSiagaCheckedCount = tasSiagaCheckedCount,
                onProfileClick = onProfileClick,
                onOpenTasSiaga = onOpenTasSiaga,
                onFactCheckClick = onFactCheckClick,
                modifier = contentModifier
            )
        }
    }
}
