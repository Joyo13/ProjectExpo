package com.example.projectexpo.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.projectexpo.data.repository.SiagaRepository
import com.example.projectexpo.data.repository.SiagaRepositoryProvider
import com.example.projectexpo.ui.screens.LoginHybridScreen
import com.example.projectexpo.ui.screens.MainScaffold
import com.example.projectexpo.ui.screens.MainTab
import com.example.projectexpo.ui.screens.OnboardingScreen
import com.example.projectexpo.ui.screens.PoskoDetailScreen
import com.example.projectexpo.ui.screens.ProfilePlaceholderScreen
import com.example.projectexpo.ui.screens.ReportDetailScreen
import kotlinx.coroutines.launch

object SiagaRoutes {
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val MAIN = "main"
    const val PROFILE = "profile"
    const val REPORT_DETAIL = "report_detail/{reportId}"
    const val POSKO_DETAIL = "posko_detail/{poskoId}"

    fun reportDetail(reportId: String) = "report_detail/$reportId"
    fun poskoDetail(poskoId: String) = "posko_detail/$poskoId"
}

@Composable
fun SiagaNavGraph(
    repository: SiagaRepository = SiagaRepositoryProvider.repository
) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    val session by repository.session.collectAsStateWithLifecycle()
    val reports by repository.reports.collectAsStateWithLifecycle()
    val poskos by repository.poskos.collectAsStateWithLifecycle()
    val latestQuake by repository.latestQuake.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableStateOf(MainTab.PETA) }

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
                reports = reports,
                poskos = poskos,
                quake = latestQuake,
                session = session,
                onRefreshBmkg = {
                    scope.launch { repository.refreshBmkgQuake() }
                },
                onReportClick = { reportId ->
                    navController.navigate(SiagaRoutes.reportDetail(reportId))
                },
                onPoskoClick = { poskoId ->
                    navController.navigate(SiagaRoutes.poskoDetail(poskoId))
                },
                onProfileClick = {
                    navController.navigate(SiagaRoutes.PROFILE)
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

        composable(SiagaRoutes.PROFILE) {
            ProfilePlaceholderScreen(
                session = session,
                onBack = { navController.popBackStack() },
                onSwitchToLogin = {
                    navController.navigate(SiagaRoutes.LOGIN)
                },
                onBackToOnboarding = {
                    repository.loginAsGuest()
                    navController.navigate(SiagaRoutes.ONBOARDING) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
