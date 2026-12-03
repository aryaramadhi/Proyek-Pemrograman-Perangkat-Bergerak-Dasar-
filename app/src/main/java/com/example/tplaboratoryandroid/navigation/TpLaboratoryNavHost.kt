package com.example.tplaboratoryandroid.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.tplaboratoryandroid.core.designsystem.component.AppBottomNavigation
import com.example.tplaboratoryandroid.core.designsystem.component.AppTopBar
import com.example.tplaboratoryandroid.core.designsystem.component.AppTopBarStyle
import com.example.tplaboratoryandroid.core.di.AppContainer
import com.example.tplaboratoryandroid.core.ui.shell.AppShell
import com.example.tplaboratoryandroid.core.ui.singleViewModelFactory
import com.example.tplaboratoryandroid.feature.account.AccountViewModel
import com.example.tplaboratoryandroid.feature.account.GuestAccountScreen
import com.example.tplaboratoryandroid.feature.account.LoginScreen
import com.example.tplaboratoryandroid.feature.account.LoginViewModel
import com.example.tplaboratoryandroid.feature.achievement.AchievementDetailScreen
import com.example.tplaboratoryandroid.feature.achievement.AchievementDetailViewModel
import com.example.tplaboratoryandroid.feature.achievement.AchievementListViewModel
import com.example.tplaboratoryandroid.feature.achievement.AchievementScreen
import com.example.tplaboratoryandroid.feature.home.HomeScreen
import com.example.tplaboratoryandroid.feature.home.HomeViewModel
import com.example.tplaboratoryandroid.feature.news.NewsDetailScreen
import com.example.tplaboratoryandroid.feature.news.NewsDetailViewModel
import com.example.tplaboratoryandroid.feature.news.NewsListViewModel
import com.example.tplaboratoryandroid.feature.news.NewsScreen
import com.example.tplaboratoryandroid.feature.publication.PublicationScreen
import com.example.tplaboratoryandroid.feature.publication.PublicationViewModel
import com.example.tplaboratoryandroid.feature.research.ResearchCatalogScreen
import com.example.tplaboratoryandroid.feature.research.ResearchDetailScreen
import com.example.tplaboratoryandroid.feature.research.ResearchDetailViewModel
import com.example.tplaboratoryandroid.feature.research.ResearchListViewModel

@Composable
fun TpLaboratoryApp(
    appContainer: AppContainer,
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoutes.HOME
    val screenChrome = resolveScreenChrome(currentRoute)

    fun navigateToTopLevel(destination: TopLevelDestination) {
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun switchKabarSubTab(targetRoute: String) {
        navController.navigate(targetRoute) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigateBack() {
        val popped = navController.popBackStack()
        if (!popped && currentRoute != AppRoutes.HOME) {
            navigateToTopLevel(TopLevelDestination.BERANDA)
        }
    }

    AppShell(
        darkStatusBarContent = screenChrome.topBarStyle == AppTopBarStyle.StandardLight,
        topBar = {
            AppTopBar(
                title = screenChrome.title,
                style = screenChrome.topBarStyle,
                onNavigateBack = if (screenChrome.showBackButton) ::navigateBack else null,
                actions = {
                    if (currentRoute == AppRoutes.HOME) {
                        IconButton(onClick = { navigateToTopLevel(TopLevelDestination.AKUN) }) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = "Buka halaman Akun"
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (screenChrome.showBottomBar && screenChrome.selectedTab != null) {
                AppBottomNavigation(
                    selectedDestination = screenChrome.selectedTab,
                    onDestinationSelected = ::navigateToTopLevel
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoutes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(route = AppRoutes.HOME) {
                val viewModel: HomeViewModel = viewModel(
                    factory = singleViewModelFactory {
                        HomeViewModel(
                            researchRepository = appContainer.researchRepository,
                            newsRepository = appContainer.newsRepository,
                            achievementRepository = appContainer.achievementRepository
                        )
                    }
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                HomeScreen(
                    uiState = uiState,
                    onRetry = viewModel::refresh,
                    onSeeAllResearch = { navigateToTopLevel(TopLevelDestination.RISET) },
                    onResearchClick = { id ->
                        navController.navigate(AppRoutes.researchDetail(id)) { launchSingleTop = true }
                    },
                    onSeeAllNews = { switchKabarSubTab(AppRoutes.NEWS) },
                    onNewsClick = { id ->
                        navController.navigate(AppRoutes.newsDetail(id)) { launchSingleTop = true }
                    },
                    onSeeAllAchievements = { switchKabarSubTab(AppRoutes.ACHIEVEMENTS) },
                    onAchievementClick = { id ->
                        navController.navigate(AppRoutes.achievementDetail(id)) { launchSingleTop = true }
                    }
                )
            }

            composable(route = AppRoutes.RESEARCH_CATALOG) {
                val viewModel: ResearchListViewModel = viewModel(
                    factory = singleViewModelFactory {
                        ResearchListViewModel(appContainer.researchRepository)
                    }
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                ResearchCatalogScreen(
                    uiState = uiState,
                    onFilterSelected = viewModel::selectFilter,
                    onResearchClick = { id ->
                        navController.navigate(AppRoutes.researchDetail(id)) { launchSingleTop = true }
                    },
                    onRetry = viewModel::refresh
                )
            }

            composable(
                route = AppRoutes.RESEARCH_DETAIL,
                arguments = listOf(navArgument(AppRoutes.RESEARCH_DETAIL_ARG) { type = NavType.IntType })
            ) { entry ->
                val researchId = entry.arguments?.getInt(AppRoutes.RESEARCH_DETAIL_ARG) ?: -1
                val viewModel: ResearchDetailViewModel = viewModel(
                    factory = singleViewModelFactory {
                        ResearchDetailViewModel(researchId, appContainer.researchRepository)
                    }
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                ResearchDetailScreen(
                    uiState = uiState,
                    onRetry = viewModel::refresh,
                    onNavigateBack = ::navigateBack
                )
            }

            composable(route = AppRoutes.PUBLICATIONS) {
                val viewModel: PublicationViewModel = viewModel(
                    factory = singleViewModelFactory {
                        PublicationViewModel(appContainer.publicationRepository)
                    }
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                PublicationScreen(
                    uiState = uiState,
                    onToggleYear = viewModel::toggleYear,
                    onRetry = viewModel::refresh
                )
            }

            composable(route = AppRoutes.NEWS) {
                val viewModel: NewsListViewModel = viewModel(
                    factory = singleViewModelFactory {
                        NewsListViewModel(appContainer.newsRepository)
                    }
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                NewsScreen(
                    uiState = uiState,
                    onSelectAchievementsTab = { switchKabarSubTab(AppRoutes.ACHIEVEMENTS) },
                    onArticleClick = { id ->
                        navController.navigate(AppRoutes.newsDetail(id)) { launchSingleTop = true }
                    },
                    onRetry = viewModel::refresh
                )
            }

            composable(
                route = AppRoutes.NEWS_DETAIL,
                arguments = listOf(navArgument(AppRoutes.NEWS_DETAIL_ARG) { type = NavType.IntType })
            ) { entry ->
                val newsId = entry.arguments?.getInt(AppRoutes.NEWS_DETAIL_ARG) ?: -1
                val viewModel: NewsDetailViewModel = viewModel(
                    factory = singleViewModelFactory {
                        NewsDetailViewModel(newsId, appContainer.newsRepository)
                    }
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                NewsDetailScreen(
                    uiState = uiState,
                    onRetry = viewModel::refresh,
                    onNavigateBack = ::navigateBack
                )
            }

            composable(route = AppRoutes.ACHIEVEMENTS) {
                val viewModel: AchievementListViewModel = viewModel(
                    factory = singleViewModelFactory {
                        AchievementListViewModel(appContainer.achievementRepository)
                    }
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                AchievementScreen(
                    uiState = uiState,
                    onSelectNewsTab = { switchKabarSubTab(AppRoutes.NEWS) },
                    onAchievementClick = { id ->
                        navController.navigate(AppRoutes.achievementDetail(id)) { launchSingleTop = true }
                    },
                    onRetry = viewModel::refresh
                )
            }

            composable(
                route = AppRoutes.ACHIEVEMENT_DETAIL,
                arguments = listOf(navArgument(AppRoutes.ACHIEVEMENT_DETAIL_ARG) { type = NavType.IntType })
            ) { entry ->
                val achievementId = entry.arguments?.getInt(AppRoutes.ACHIEVEMENT_DETAIL_ARG) ?: -1
                val viewModel: AchievementDetailViewModel = viewModel(
                    factory = singleViewModelFactory {
                        AchievementDetailViewModel(achievementId, appContainer.achievementRepository)
                    }
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                AchievementDetailScreen(
                    uiState = uiState,
                    onRetry = viewModel::refresh,
                    onNavigateBack = ::navigateBack
                )
            }

            composable(route = AppRoutes.ACCOUNT) {
                val viewModel: AccountViewModel = viewModel(
                    factory = singleViewModelFactory {
                        AccountViewModel(appContainer.authRepository)
                    }
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                GuestAccountScreen(
                    uiState = uiState,
                    onNavigateToLogin = {
                        navController.navigate(AppRoutes.LOGIN) { launchSingleTop = true }
                    },
                    onLogout = viewModel::logout
                )
            }

            composable(route = AppRoutes.LOGIN) {
                val viewModel: LoginViewModel = viewModel(
                    factory = singleViewModelFactory {
                        LoginViewModel(appContainer.authRepository)
                    }
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                LoginScreen(
                    uiState = uiState,
                    onEmailChange = viewModel::onEmailChange,
                    onPasswordChange = viewModel::onPasswordChange,
                    onSubmit = viewModel::submit,
                    onCancel = ::navigateBack,
                    onLoginSuccess = {
                        viewModel.consumeLoginSuccess()
                        navigateBack()
                    }
                )
            }
        }
    }
}

private data class ScreenChrome(
    val title: String,
    val topBarStyle: AppTopBarStyle,
    val showBackButton: Boolean,
    val showBottomBar: Boolean,
    val selectedTab: TopLevelDestination?
)

private fun resolveScreenChrome(route: String): ScreenChrome = when {
    route == AppRoutes.HOME -> ScreenChrome(
        title = "TP Laboratory",
        topBarStyle = AppTopBarStyle.HomeDark,
        showBackButton = false,
        showBottomBar = true,
        selectedTab = TopLevelDestination.BERANDA
    )
    route == AppRoutes.RESEARCH_CATALOG -> ScreenChrome(
        title = "Katalog Riset",
        topBarStyle = AppTopBarStyle.StandardLight,
        showBackButton = true,
        showBottomBar = true,
        selectedTab = TopLevelDestination.RISET
    )
    route.startsWith("riset/") -> ScreenChrome(
        title = "Detail Riset",
        topBarStyle = AppTopBarStyle.StandardLight,
        showBackButton = true,
        showBottomBar = false,
        selectedTab = null
    )
    route == AppRoutes.PUBLICATIONS -> ScreenChrome(
        title = "Publikasi",
        topBarStyle = AppTopBarStyle.StandardLight,
        showBackButton = true,
        showBottomBar = true,
        selectedTab = TopLevelDestination.PUBLIKASI
    )
    route == AppRoutes.NEWS -> ScreenChrome(
        title = "Berita",
        topBarStyle = AppTopBarStyle.StandardLight,
        showBackButton = true,
        showBottomBar = true,
        selectedTab = TopLevelDestination.KABAR
    )
    route.startsWith("berita/") -> ScreenChrome(
        title = "Detail Berita",
        topBarStyle = AppTopBarStyle.StandardLight,
        showBackButton = true,
        showBottomBar = false,
        selectedTab = null
    )
    route == AppRoutes.ACHIEVEMENTS -> ScreenChrome(
        title = "Prestasi & Pencapaian",
        topBarStyle = AppTopBarStyle.StandardLight,
        showBackButton = true,
        showBottomBar = true,
        selectedTab = TopLevelDestination.KABAR
    )
    route.startsWith("prestasi/") -> ScreenChrome(
        title = "Detail Prestasi & Pencapaian",
        topBarStyle = AppTopBarStyle.StandardLight,
        showBackButton = true,
        showBottomBar = false,
        selectedTab = null
    )
    route == AppRoutes.ACCOUNT -> ScreenChrome(
        title = "Akun",
        topBarStyle = AppTopBarStyle.StandardLight,
        showBackButton = true,
        showBottomBar = true,
        selectedTab = TopLevelDestination.AKUN
    )
    route == AppRoutes.LOGIN -> ScreenChrome(
        title = "Masuk",
        topBarStyle = AppTopBarStyle.StandardLight,
        showBackButton = true,
        showBottomBar = false,
        selectedTab = null
    )
    else -> ScreenChrome(
        title = "TP Laboratory",
        topBarStyle = AppTopBarStyle.StandardLight,
        showBackButton = true,
        showBottomBar = false,
        selectedTab = null
    )
}
