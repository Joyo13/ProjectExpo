package com.example.projectexpo.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.projectexpo.data.local.TasSiagaDefaults
import com.example.projectexpo.data.local.TasSiagaRepository
import com.example.projectexpo.data.model.HandlingStatus
import com.example.projectexpo.data.repository.SiagaRepository
import com.example.projectexpo.data.repository.SiagaRepositoryProvider
import com.example.projectexpo.ui.screens.BmkgDetailScreen
import com.example.projectexpo.ui.screens.FactCheckDetailScreen
import com.example.projectexpo.ui.screens.LoginHybridScreen
import com.example.projectexpo.ui.screens.MainScaffold
import com.example.projectexpo.ui.screens.MainTab
import com.example.projectexpo.ui.screens.MapFilter
import com.example.projectexpo.ui.screens.MissingPersonFormScreen
import com.example.projectexpo.ui.screens.OnboardingScreen
import com.example.projectexpo.ui.screens.PoskoDetailScreen
import com.example.projectexpo.ui.screens.ProfileScreen
import com.example.projectexpo.ui.screens.ReportDetailScreen
import com.example.projectexpo.ui.screens.ReportFormScreen
import com.example.projectexpo.ui.screens.TasSiagaScreen
import com.example.projectexpo.ui.screens.TriageResultScreen
import kotlinx.coroutines.launch

object SiagaRoutes {
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val MAIN = "main"
    const val PROFILE = "profile"
    const val REPORT_FORM = "report_form"
    const val TRIAGE_RESULT = "triage_result/{reportId}"
    const val REPORT_DETAIL = "report_detail/{reportId}"
    const val POSKO_DETAIL = "posko_detail/{poskoId}"
    const val BMKG_DETAIL = "bmkg_detail"
    const val TAS_SIAGA = "tas_siaga"
    const val FACT_CHECK_DETAIL = "fact_check_detail/{factId}"
    const val MISSING_PERSON_FORM = "missing_person_form"

    fun triageResult(reportId: String) = "triage_result/$reportId"
    fun reportDetail(reportId: String) = "report_detail/$reportId"
    fun poskoDetail(poskoId: String) = "posko_detail/$poskoId"
    fun factCheckDetail(factId: String) = "fact_check_detail/$factId"
}

@Composable
fun SiagaNavGraph(
    repository: SiagaRepository = SiagaRepositoryProvider.repository
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    val tasSiagaRepo = remember(context) { TasSiagaRepository(context.applicationContext) }
    val checkedTasIds by tasSiagaRepo.checkedIdsFlow.collectAsStateWithLifecycle(
        initialValue = TasSiagaDefaults.defaultCheckedIds
    )

    val session by repository.session.collectAsStateWithLifecycle()
    val reports by repository.reports.collectAsStateWithLifecycle()
    val poskos by repository.poskos.collectAsStateWithLifecycle()
    val latestQuake by repository.latestQuake.collectAsStateWithLifecycle()
    val safetyReports by repository.safetyReports.collectAsStateWithLifecycle()
    val userSafePosko by repository.userSafePosko.collectAsStateWithLifecycle()
    val factCheckItems by repository.factCheckItems.collectAsStateWithLifecycle()
    val isVolunteerAvailable by repository.isVolunteerAvailable.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableStateOf(MainTab.PETA) }
    var highlightedReportId by rememberSaveable { mutableStateOf<String?>(null) }
    var requestedMapFilter by rememberSaveable { mutableStateOf<MapFilter?>(null) }
    var safetyNotice by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        repository.refreshBmkgQuake()
    }

    NavHost(
        navController = navController,
        startDestination = SiagaRoutes.ONBOARDING
    ) {
        composable(SiagaRoutes.ONBOARDING) {
            OnboardingScreen(
                onStartWithoutLogin = {
                    repository.loginAsGuest()
                    selectedTab = MainTab.PETA
                    navController.navigate(SiagaRoutes.MAIN) {
                        popUpTo(SiagaRoutes.ONBOARDING) { inclusive = true }
                    }
                },
                onVolunteerLoginClick = {
                    navController.navigate(SiagaRoutes.LOGIN)
                }
            )
        }

        composable(SiagaRoutes.LOGIN) {
            LoginHybridScreen(
                onBack = { navController.popBackStack() },
                onVolunteerSubmit = { emailOrPhone, password, orgCode ->
                    val result = repository.loginAsVolunteer(emailOrPhone, password, orgCode)
                    if (result.isSuccess) {
                        selectedTab = MainTab.PETA
                        navController.navigate(SiagaRoutes.MAIN) {
                            popUpTo(SiagaRoutes.ONBOARDING) { inclusive = true }
                        }
                        null
                    } else {
                        result.exceptionOrNull()?.message ?: "Gagal masuk. Periksa data Anda."
                    }
                },
                onResidentSubmit = { emailOrPhone, password ->
                    val result = repository.loginAsResident(emailOrPhone, password)
                    if (result.isSuccess) {
                        selectedTab = MainTab.PETA
                        navController.navigate(SiagaRoutes.MAIN) {
                            popUpTo(SiagaRoutes.ONBOARDING) { inclusive = true }
                        }
                        null
                    } else {
                        result.exceptionOrNull()?.message ?: "Gagal masuk. Periksa data Anda."
                    }
                },
                onGoogleSignIn = {
                    repository.loginWithGoogleDemo()
                    selectedTab = MainTab.PETA
                    navController.navigate(SiagaRoutes.MAIN) {
                        popUpTo(SiagaRoutes.ONBOARDING) { inclusive = true }
                    }
                },
                onBackToGuestMode = {
                    repository.loginAsGuest()
                    selectedTab = MainTab.PETA
                    navController.navigate(SiagaRoutes.MAIN) {
                        popUpTo(SiagaRoutes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }

        composable(SiagaRoutes.MAIN) {
            MainScaffold(
                selectedTab = selectedTab,
                onSelectTab = { selectedTab = it },
                onOpenReportForm = {
                    navController.navigate(SiagaRoutes.REPORT_FORM)
                },
                reports = reports,
                poskos = poskos,
                safetyReports = safetyReports,
                factCheckItems = factCheckItems,
                tasSiagaCheckedCount = checkedTasIds.size,
                userSafePosko = userSafePosko,
                safetyNotice = safetyNotice,
                onSafetyNoticeConsumed = { safetyNotice = null },
                quake = latestQuake,
                session = session,
                isVolunteerAvailable = isVolunteerAvailable,
                highlightedReportId = highlightedReportId,
                requestedMapFilter = requestedMapFilter,
                onMapFilterConsumed = { requestedMapFilter = null },
                onBmkgBannerClick = {
                    navController.navigate(SiagaRoutes.BMKG_DETAIL)
                },
                onReportClick = { reportId ->
                    navController.navigate(SiagaRoutes.reportDetail(reportId))
                },
                onPoskoClick = { poskoId ->
                    navController.navigate(SiagaRoutes.poskoDetail(poskoId))
                },
                onProfileClick = {
                    navController.navigate(SiagaRoutes.PROFILE)
                },
                onOpenTasSiaga = {
                    navController.navigate(SiagaRoutes.TAS_SIAGA)
                },
                onFactCheckClick = { factId ->
                    navController.navigate(SiagaRoutes.factCheckDetail(factId))
                },
                onToggleVolunteerAvailability = {
                    repository.toggleVolunteerAvailability()
                },
                onVolunteerTakeTask = { reportId ->
                    repository.updateReportStatus(
                        reportId = reportId,
                        newStatus = HandlingStatus.RELAWAN_MENUJU,
                        volunteerName = session.displayName
                    )
                },
                onVolunteerCompleteTask = { reportId ->
                    repository.updateReportStatus(
                        reportId = reportId,
                        newStatus = HandlingStatus.SELESAI,
                        volunteerName = session.displayName
                    )
                },
                onOpenMissingPersonForm = {
                    navController.navigate(SiagaRoutes.MISSING_PERSON_FORM)
                },
                onMarkUserSafe = { name, poskoName, note ->
                    repository.markUserSafe(name, poskoName, note)
                },
                onMarkPersonFound = { reportId, foundLocation ->
                    repository.markPersonFound(reportId, foundLocation)
                }
            )
        }

        composable(SiagaRoutes.REPORT_FORM) {
            ReportFormScreen(
                session = session,
                onBack = { navController.popBackStack() },
                onSubmitReport = { submission ->
                    val created = repository.addReport(
                        category = submission.category,
                        hasSevereInjury = submission.hasSevereInjury,
                        hasVulnerableGroup = submission.hasVulnerableGroup,
                        isAccessCutOff = submission.isAccessCutOff,
                        victimsMoreThanFive = submission.victimsMoreThanFive,
                        photoUri = submission.photoUri,
                        latitude = submission.latitude,
                        longitude = submission.longitude,
                        address = submission.address,
                        notes = submission.notes
                    )
                    highlightedReportId = created.id
                    navController.navigate(SiagaRoutes.triageResult(created.id)) {
                        popUpTo(SiagaRoutes.REPORT_FORM) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = SiagaRoutes.TRIAGE_RESULT,
            arguments = listOf(navArgument("reportId") { type = NavType.StringType })
        ) { backStackEntry ->
            val reportId = backStackEntry.arguments?.getString("reportId").orEmpty()
            val report = reports.firstOrNull { it.id == reportId }
            TriageResultScreen(
                report = report,
                onBackToMap = { targetReportId ->
                    highlightedReportId = targetReportId
                    selectedTab = MainTab.PETA
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = SiagaRoutes.REPORT_DETAIL,
            arguments = listOf(navArgument("reportId") { type = NavType.StringType })
        ) { backStackEntry ->
            val reportId = backStackEntry.arguments?.getString("reportId").orEmpty()
            val report = reports.firstOrNull { it.id == reportId }
            ReportDetailScreen(
                report = report,
                session = session,
                onBack = { navController.popBackStack() },
                onConfirmReport = { id ->
                    repository.confirmReport(id, session.uid)
                },
                onAdvanceReportStatus = { id, newStatus ->
                    repository.updateReportStatus(id, newStatus, session.displayName)
                },
                onRequireVolunteerLogin = {
                    navController.navigate(SiagaRoutes.LOGIN)
                }
            )
        }

        composable(
            route = SiagaRoutes.POSKO_DETAIL,
            arguments = listOf(navArgument("poskoId") { type = NavType.StringType })
        ) { backStackEntry ->
            val poskoId = backStackEntry.arguments?.getString("poskoId").orEmpty()
            val posko = poskos.firstOrNull { it.id == poskoId }
            PoskoDetailScreen(
                posko = posko,
                onBack = { navController.popBackStack() }
            )
        }

        composable(SiagaRoutes.BMKG_DETAIL) {
            BmkgDetailScreen(
                quake = latestQuake,
                onBack = { navController.popBackStack() },
                onRefresh = {
                    scope.launch { repository.refreshBmkgQuake() }
                },
                onOpenSafetyCheck = {
                    selectedTab = MainTab.SELAMAT
                    navController.popBackStack()
                },
                onOpenPoskoMap = {
                    requestedMapFilter = MapFilter.POSKO
                    selectedTab = MainTab.PETA
                    navController.popBackStack()
                }
            )
        }

        composable(SiagaRoutes.TAS_SIAGA) {
            TasSiagaScreen(
                checkedIds = checkedTasIds,
                onToggleItem = { itemId ->
                    scope.launch { tasSiagaRepo.toggleItem(itemId) }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = SiagaRoutes.FACT_CHECK_DETAIL,
            arguments = listOf(navArgument("factId") { type = NavType.StringType })
        ) { backStackEntry ->
            val factId = backStackEntry.arguments?.getString("factId").orEmpty()
            val item = factCheckItems.firstOrNull { it.id == factId }
            FactCheckDetailScreen(
                item = item,
                onBack = { navController.popBackStack() }
            )
        }

        composable(SiagaRoutes.MISSING_PERSON_FORM) {
            MissingPersonFormScreen(
                onBack = { navController.popBackStack() },
                onPublish = { submission ->
                    repository.addMissingPerson(
                        name = submission.name,
                        age = null,
                        ageGenderLabel = submission.ageGenderLabel,
                        lastLocation = submission.lastLocation,
                        description = submission.specialMarksAndMedical,
                        reporterPhone = submission.reporterPhone,
                        photoUri = submission.photoUri
                    )
                    safetyNotice = "Laporan pencarian berhasil dipublikasikan"
                    selectedTab = MainTab.SELAMAT
                    navController.popBackStack()
                }
            )
        }

        composable(SiagaRoutes.PROFILE) {
            ProfileScreen(
                session = session,
                reports = reports,
                userSafePosko = userSafePosko,
                onBack = { navController.popBackStack() },
                onOpenVolunteerLogin = {
                    navController.navigate(SiagaRoutes.LOGIN)
                },
                onLogoutToGuest = {
                    repository.loginAsGuest()
                    if (selectedTab == MainTab.LAPOR) {
                        selectedTab = MainTab.PETA
                    }
                },
                onOpenReportDetail = { reportId ->
                    navController.navigate(SiagaRoutes.reportDetail(reportId))
                },
                onOpenSafetyCheck = {
                    selectedTab = MainTab.SELAMAT
                    navController.popBackStack()
                }
            )
        }
    }
}
