package com.example.tplaboratoryandroid.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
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
import com.example.tplaboratoryandroid.core.designsystem.component.LoadingIndicator
import com.example.tplaboratoryandroid.core.di.AppContainer
import com.example.tplaboratoryandroid.core.ui.shell.AppShell
import com.example.tplaboratoryandroid.core.ui.singleViewModelFactory
import com.example.tplaboratoryandroid.domain.model.AdminSession
import com.example.tplaboratoryandroid.feature.account.AccountViewModel
import com.example.tplaboratoryandroid.feature.account.GuestAccountScreen
import com.example.tplaboratoryandroid.feature.account.LoginScreen
import com.example.tplaboratoryandroid.feature.account.LoginViewModel
import com.example.tplaboratoryandroid.feature.achievement.AchievementDetailScreen
import com.example.tplaboratoryandroid.feature.achievement.AchievementDetailViewModel
import com.example.tplaboratoryandroid.feature.achievement.AchievementListViewModel
import com.example.tplaboratoryandroid.feature.achievement.AchievementScreen
import com.example.tplaboratoryandroid.feature.admin.achievement.AdminAchievementFormScreen
import com.example.tplaboratoryandroid.feature.admin.achievement.AdminAchievementFormViewModel
import com.example.tplaboratoryandroid.feature.admin.achievement.AdminAchievementListScreen
import com.example.tplaboratoryandroid.feature.admin.achievement.AdminAchievementListViewModel
import com.example.tplaboratoryandroid.feature.admin.news.AdminNewsFormScreen
import com.example.tplaboratoryandroid.feature.admin.news.AdminNewsFormViewModel
import com.example.tplaboratoryandroid.feature.admin.news.AdminNewsListScreen
import com.example.tplaboratoryandroid.feature.admin.news.AdminNewsListViewModel
import com.example.tplaboratoryandroid.feature.admin.profile.AdminProfileScreen
import com.example.tplaboratoryandroid.feature.admin.publication.AdminPublicationFormScreen
import com.example.tplaboratoryandroid.feature.admin.publication.AdminPublicationFormViewModel
import com.example.tplaboratoryandroid.feature.admin.publication.AdminPublicationListScreen
import com.example.tplaboratoryandroid.feature.admin.publication.AdminPublicationListViewModel
import com.example.tplaboratoryandroid.feature.admin.research.AdminResearchFormScreen
import com.example.tplaboratoryandroid.feature.admin.research.AdminResearchFormViewModel
import com.example.tplaboratoryandroid.feature.admin.research.AdminResearchListScreen
import com.example.tplaboratoryandroid.feature.admin.research.AdminResearchListViewModel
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

private sealed interface SessionGateState {
    data object Loading : SessionGateState
    data object Guest : SessionGateState
    data class Authenticated(val session: AdminSession) : SessionGateState
}

@Composable
fun TpLaboratoryApp(
    appContainer: AppContainer,
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoutes.HOME
    val screenChrome = resolveScreenChrome(currentRoute)

    val sessionGate by produceState<SessionGateState>(
        initialValue = SessionGateState.Loading,
        key1 = appContainer.authRepository
    ) {
        appContainer.authRepository.sessionFlow.collect { session ->
            value = if (session == null) {
                SessionGateState.Guest
            } else {
                SessionGateState.Authenticated(session)
            }
        }
    }

    LaunchedEffect(currentRoute, sessionGate) {
        if (AppRoutes.isAdminRoute(currentRoute) && sessionGate is SessionGateState.Guest) {
            navController.navigate(AppRoutes.ACCOUNT) {
                popUpTo(navController.graph.findStartDestination().id) {
                    inclusive = false
                }
                launchSingleTop = true
            }
        }
    }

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

    fun navigateToAdminRoute(route: String) {
        if (sessionGate is SessionGateState.Authenticated) {
            navController.navigate(route) { launchSingleTop = true }
        } else {
            navController.navigate(AppRoutes.LOGIN) { launchSingleTop = true }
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
                val activeSession = uiState.session
                if (activeSession == null) {
                    GuestAccountScreen(
                        statusMessage = uiState.statusMessage,
                        onNavigateToLogin = {
                            navController.navigate(AppRoutes.LOGIN) { launchSingleTop = true }
                        }
                    )
                } else {
                    AdminProfileScreen(
                        admin = activeSession.admin,
                        isLoggingOut = uiState.isLoggingOut,
                        statusMessage = uiState.statusMessage,
                        onManageResearch = { navigateToAdminRoute(AppRoutes.ADMIN_RESEARCH) },
                        onManagePublications = { navigateToAdminRoute(AppRoutes.ADMIN_PUBLICATIONS) },
                        onManageNews = { navigateToAdminRoute(AppRoutes.ADMIN_NEWS) },
                        onManageAchievements = { navigateToAdminRoute(AppRoutes.ADMIN_ACHIEVEMENTS) },
                        onLogout = viewModel::logout
                    )
                }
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

            composable(route = AppRoutes.ADMIN_RESEARCH) {
                AdminRouteGate(sessionGate) {
                    val viewModel: AdminResearchListViewModel = viewModel(
                        factory = singleViewModelFactory {
                            AdminResearchListViewModel(appContainer.researchRepository)
                        }
                    )
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    AdminResearchListScreen(
                        uiState = uiState,
                        onAddClick = { navigateToAdminRoute(AppRoutes.ADMIN_RESEARCH_ADD) },
                        onEditClick = { id -> navigateToAdminRoute(AppRoutes.adminResearchEdit(id)) },
                        onDeleteConfirm = viewModel::deleteResearch,
                        onRetry = viewModel::refresh
                    )
                }
            }

            composable(route = AppRoutes.ADMIN_RESEARCH_ADD) {
                AdminRouteGate(sessionGate) {
                    val viewModel: AdminResearchFormViewModel = viewModel(
                        factory = singleViewModelFactory {
                            AdminResearchFormViewModel(null, appContainer.researchRepository)
                        }
                    )
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    AdminResearchFormScreen(
                        uiState = uiState,
                        onTitleChange = viewModel::onTitleChange,
                        onAuthorChange = viewModel::onAuthorChange,
                        onStartDateChange = viewModel::onStartDateChange,
                        onEndDateChange = viewModel::onEndDateChange,
                        onStatusChange = viewModel::onStatusChange,
                        onDescriptionChange = viewModel::onDescriptionChange,
                        onInsertMarker = viewModel::insertSupportingImageMarker,
                        onMainImageSelected = viewModel::onMainImageSelected,
                        onMainImageError = viewModel::onMainImageError,
                        onSupportingImage1Selected = viewModel::onSupportingImage1Selected,
                        onSupportingImage2Selected = viewModel::onSupportingImage2Selected,
                        onSupportingImageError = viewModel::onSupportingImageError,
                        onClearSupportingImages = viewModel::clearSupportingImages,
                        onSubmit = viewModel::submit,
                        onDelete = viewModel::delete,
                        onCancel = ::navigateBack,
                        onFinished = ::navigateBack
                    )
                }
            }

            composable(
                route = AppRoutes.ADMIN_RESEARCH_EDIT,
                arguments = listOf(navArgument(AppRoutes.RESEARCH_DETAIL_ARG) { type = NavType.IntType })
            ) { entry ->
                AdminRouteGate(sessionGate) {
                    val researchId = entry.arguments?.getInt(AppRoutes.RESEARCH_DETAIL_ARG) ?: -1
                    val viewModel: AdminResearchFormViewModel = viewModel(
                        factory = singleViewModelFactory {
                            AdminResearchFormViewModel(researchId, appContainer.researchRepository)
                        }
                    )
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    AdminResearchFormScreen(
                        uiState = uiState,
                        onTitleChange = viewModel::onTitleChange,
                        onAuthorChange = viewModel::onAuthorChange,
                        onStartDateChange = viewModel::onStartDateChange,
                        onEndDateChange = viewModel::onEndDateChange,
                        onStatusChange = viewModel::onStatusChange,
                        onDescriptionChange = viewModel::onDescriptionChange,
                        onInsertMarker = viewModel::insertSupportingImageMarker,
                        onMainImageSelected = viewModel::onMainImageSelected,
                        onMainImageError = viewModel::onMainImageError,
                        onSupportingImage1Selected = viewModel::onSupportingImage1Selected,
                        onSupportingImage2Selected = viewModel::onSupportingImage2Selected,
                        onSupportingImageError = viewModel::onSupportingImageError,
                        onClearSupportingImages = viewModel::clearSupportingImages,
                        onSubmit = viewModel::submit,
                        onDelete = viewModel::delete,
                        onCancel = ::navigateBack,
                        onFinished = ::navigateBack
                    )
                }
            }

            composable(route = AppRoutes.ADMIN_PUBLICATIONS) {
                AdminRouteGate(sessionGate) {
                    val viewModel: AdminPublicationListViewModel = viewModel(
                        factory = singleViewModelFactory {
                            AdminPublicationListViewModel(appContainer.publicationRepository)
                        }
                    )
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    AdminPublicationListScreen(
                        uiState = uiState,
                        onAddClick = { navigateToAdminRoute(AppRoutes.ADMIN_PUBLICATION_ADD) },
                        onEditClick = { id -> navigateToAdminRoute(AppRoutes.adminPublicationEdit(id)) },
                        onDeleteConfirm = viewModel::deletePublication,
                        onRetry = viewModel::refresh
                    )
                }
            }

            composable(route = AppRoutes.ADMIN_PUBLICATION_ADD) {
                AdminRouteGate(sessionGate) {
                    val viewModel: AdminPublicationFormViewModel = viewModel(
                        factory = singleViewModelFactory {
                            AdminPublicationFormViewModel(null, appContainer.publicationRepository)
                        }
                    )
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    AdminPublicationFormScreen(
                        uiState = uiState,
                        onTitleChange = viewModel::onTitleChange,
                        onTypeChange = viewModel::onTypeChange,
                        onAuthorChange = viewModel::onAuthorChange,
                        onJournalChange = viewModel::onJournalChange,
                        onYearChange = viewModel::onYearChange,
                        onExternalLinkChange = viewModel::onExternalLinkChange,
                        onDescriptionChange = viewModel::onDescriptionChange,
                        onSubmit = viewModel::submit,
                        onDelete = viewModel::delete,
                        onCancel = ::navigateBack,
                        onFinished = ::navigateBack
                    )
                }
            }

            composable(
                route = AppRoutes.ADMIN_PUBLICATION_EDIT,
                arguments = listOf(navArgument(AppRoutes.ADMIN_PUBLICATION_ID_ARG) { type = NavType.IntType })
            ) { entry ->
                AdminRouteGate(sessionGate) {
                    val publicationId = entry.arguments?.getInt(AppRoutes.ADMIN_PUBLICATION_ID_ARG) ?: -1
                    val viewModel: AdminPublicationFormViewModel = viewModel(
                        factory = singleViewModelFactory {
                            AdminPublicationFormViewModel(publicationId, appContainer.publicationRepository)
                        }
                    )
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    AdminPublicationFormScreen(
                        uiState = uiState,
                        onTitleChange = viewModel::onTitleChange,
                        onTypeChange = viewModel::onTypeChange,
                        onAuthorChange = viewModel::onAuthorChange,
                        onJournalChange = viewModel::onJournalChange,
                        onYearChange = viewModel::onYearChange,
                        onExternalLinkChange = viewModel::onExternalLinkChange,
                        onDescriptionChange = viewModel::onDescriptionChange,
                        onSubmit = viewModel::submit,
                        onDelete = viewModel::delete,
                        onCancel = ::navigateBack,
                        onFinished = ::navigateBack
                    )
                }
            }

            composable(route = AppRoutes.ADMIN_NEWS) {
                AdminRouteGate(sessionGate) {
                    val viewModel: AdminNewsListViewModel = viewModel(
                        factory = singleViewModelFactory {
                            AdminNewsListViewModel(appContainer.newsRepository)
                        }
                    )
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    AdminNewsListScreen(
                        uiState = uiState,
                        onAddClick = { navigateToAdminRoute(AppRoutes.ADMIN_NEWS_ADD) },
                        onEditClick = { id -> navigateToAdminRoute(AppRoutes.adminNewsEdit(id)) },
                        onDeleteConfirm = viewModel::deleteNews,
                        onRetry = viewModel::refresh
                    )
                }
            }

            composable(route = AppRoutes.ADMIN_NEWS_ADD) {
                AdminRouteGate(sessionGate) {
                    val viewModel: AdminNewsFormViewModel = viewModel(
                        factory = singleViewModelFactory {
                            AdminNewsFormViewModel(null, appContainer.newsRepository)
                        }
                    )
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    AdminNewsFormScreen(
                        uiState = uiState,
                        onTitleChange = viewModel::onTitleChange,
                        onAuthorChange = viewModel::onAuthorChange,
                        onReleaseDateChange = viewModel::onReleaseDateChange,
                        onTopicChange = viewModel::onTopicChange,
                        onContentChange = viewModel::onContentChange,
                        onInsertMarker = viewModel::insertSupportingImageMarker,
                        onMainImageSelected = viewModel::onMainImageSelected,
                        onMainImageError = viewModel::onMainImageError,
                        onSupportingImage1Selected = viewModel::onSupportingImage1Selected,
                        onSupportingImage2Selected = viewModel::onSupportingImage2Selected,
                        onSupportingImageError = viewModel::onSupportingImageError,
                        onClearSupportingImages = viewModel::clearSupportingImages,
                        onSubmit = viewModel::submit,
                        onDelete = viewModel::delete,
                        onCancel = ::navigateBack,
                        onFinished = ::navigateBack
                    )
                }
            }

            composable(
                route = AppRoutes.ADMIN_NEWS_EDIT,
                arguments = listOf(navArgument(AppRoutes.NEWS_DETAIL_ARG) { type = NavType.IntType })
            ) { entry ->
                AdminRouteGate(sessionGate) {
                    val newsId = entry.arguments?.getInt(AppRoutes.NEWS_DETAIL_ARG) ?: -1
                    val viewModel: AdminNewsFormViewModel = viewModel(
                        factory = singleViewModelFactory {
                            AdminNewsFormViewModel(newsId, appContainer.newsRepository)
                        }
                    )
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    AdminNewsFormScreen(
                        uiState = uiState,
                        onTitleChange = viewModel::onTitleChange,
                        onAuthorChange = viewModel::onAuthorChange,
                        onReleaseDateChange = viewModel::onReleaseDateChange,
                        onTopicChange = viewModel::onTopicChange,
                        onContentChange = viewModel::onContentChange,
                        onInsertMarker = viewModel::insertSupportingImageMarker,
                        onMainImageSelected = viewModel::onMainImageSelected,
                        onMainImageError = viewModel::onMainImageError,
                        onSupportingImage1Selected = viewModel::onSupportingImage1Selected,
                        onSupportingImage2Selected = viewModel::onSupportingImage2Selected,
                        onSupportingImageError = viewModel::onSupportingImageError,
                        onClearSupportingImages = viewModel::clearSupportingImages,
                        onSubmit = viewModel::submit,
                        onDelete = viewModel::delete,
                        onCancel = ::navigateBack,
                        onFinished = ::navigateBack
                    )
                }
            }

            composable(route = AppRoutes.ADMIN_ACHIEVEMENTS) {
                AdminRouteGate(sessionGate) {
                    val viewModel: AdminAchievementListViewModel = viewModel(
                        factory = singleViewModelFactory {
                            AdminAchievementListViewModel(appContainer.achievementRepository)
                        }
                    )
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    AdminAchievementListScreen(
                        uiState = uiState,
                        onAddClick = { navigateToAdminRoute(AppRoutes.ADMIN_ACHIEVEMENT_ADD) },
                        onEditClick = { id -> navigateToAdminRoute(AppRoutes.adminAchievementEdit(id)) },
                        onDeleteConfirm = viewModel::deleteAchievement,
                        onRetry = viewModel::refresh
                    )
                }
            }

            composable(route = AppRoutes.ADMIN_ACHIEVEMENT_ADD) {
                AdminRouteGate(sessionGate) {
                    val viewModel: AdminAchievementFormViewModel = viewModel(
                        factory = singleViewModelFactory {
                            AdminAchievementFormViewModel(null, appContainer.achievementRepository)
                        }
                    )
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    AdminAchievementFormScreen(
                        uiState = uiState,
                        onTitleChange = viewModel::onTitleChange,
                        onAuthorChange = viewModel::onAuthorChange,
                        onYearChange = viewModel::onYearChange,
                        onOrganizerChange = viewModel::onOrganizerChange,
                        onLevelChange = viewModel::onLevelChange,
                        onDescriptionChange = viewModel::onDescriptionChange,
                        onInsertMarker = viewModel::insertSupportingImageMarker,
                        onMainImageSelected = viewModel::onMainImageSelected,
                        onMainImageError = viewModel::onMainImageError,
                        onProofDocumentSelected = viewModel::onProofDocumentSelected,
                        onProofDocumentError = viewModel::onProofDocumentError,
                        onClearSelectedProofDocument = viewModel::clearSelectedProofDocument,
                        onSupportingImage1Selected = viewModel::onSupportingImage1Selected,
                        onSupportingImage2Selected = viewModel::onSupportingImage2Selected,
                        onSupportingImageError = viewModel::onSupportingImageError,
                        onClearSupportingImages = viewModel::clearSupportingImages,
                        onSubmit = viewModel::submit,
                        onDelete = viewModel::delete,
                        onCancel = ::navigateBack,
                        onFinished = ::navigateBack
                    )
                }
            }

            composable(
                route = AppRoutes.ADMIN_ACHIEVEMENT_EDIT,
                arguments = listOf(navArgument(AppRoutes.ACHIEVEMENT_DETAIL_ARG) { type = NavType.IntType })
            ) { entry ->
                AdminRouteGate(sessionGate) {
                    val achievementId = entry.arguments?.getInt(AppRoutes.ACHIEVEMENT_DETAIL_ARG) ?: -1
                    val viewModel: AdminAchievementFormViewModel = viewModel(
                        factory = singleViewModelFactory {
                            AdminAchievementFormViewModel(achievementId, appContainer.achievementRepository)
                        }
                    )
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    AdminAchievementFormScreen(
                        uiState = uiState,
                        onTitleChange = viewModel::onTitleChange,
                        onAuthorChange = viewModel::onAuthorChange,
                        onYearChange = viewModel::onYearChange,
                        onOrganizerChange = viewModel::onOrganizerChange,
                        onLevelChange = viewModel::onLevelChange,
                        onDescriptionChange = viewModel::onDescriptionChange,
                        onInsertMarker = viewModel::insertSupportingImageMarker,
                        onMainImageSelected = viewModel::onMainImageSelected,
                        onMainImageError = viewModel::onMainImageError,
                        onProofDocumentSelected = viewModel::onProofDocumentSelected,
                        onProofDocumentError = viewModel::onProofDocumentError,
                        onClearSelectedProofDocument = viewModel::clearSelectedProofDocument,
                        onSupportingImage1Selected = viewModel::onSupportingImage1Selected,
                        onSupportingImage2Selected = viewModel::onSupportingImage2Selected,
                        onSupportingImageError = viewModel::onSupportingImageError,
                        onClearSupportingImages = viewModel::clearSupportingImages,
                        onSubmit = viewModel::submit,
                        onDelete = viewModel::delete,
                        onCancel = ::navigateBack,
                        onFinished = ::navigateBack
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminRouteGate(
    sessionGate: SessionGateState,
    content: @Composable () -> Unit
) {
    when (sessionGate) {
        SessionGateState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                LoadingIndicator(message = "Memeriksa sesi admin...")
            }
        }
        SessionGateState.Guest -> Unit
        is SessionGateState.Authenticated -> content()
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
    route == AppRoutes.ADMIN_RESEARCH -> ScreenChrome(
        title = "Kelola Riset",
        topBarStyle = AppTopBarStyle.StandardLight,
        showBackButton = true,
        showBottomBar = false,
        selectedTab = null
    )
    route == AppRoutes.ADMIN_RESEARCH_ADD -> ScreenChrome(
        title = "Tambah Riset",
        topBarStyle = AppTopBarStyle.StandardLight,
        showBackButton = true,
        showBottomBar = false,
        selectedTab = null
    )
    route.startsWith("admin/riset/edit/") -> ScreenChrome(
        title = "Edit Riset",
        topBarStyle = AppTopBarStyle.StandardLight,
        showBackButton = true,
        showBottomBar = false,
        selectedTab = null
    )
    route == AppRoutes.ADMIN_PUBLICATIONS -> ScreenChrome(
        title = "Kelola Publikasi",
        topBarStyle = AppTopBarStyle.StandardLight,
        showBackButton = true,
        showBottomBar = false,
        selectedTab = null
    )
    route == AppRoutes.ADMIN_PUBLICATION_ADD -> ScreenChrome(
        title = "Tambah Publikasi",
        topBarStyle = AppTopBarStyle.StandardLight,
        showBackButton = true,
        showBottomBar = false,
        selectedTab = null
    )
    route.startsWith("admin/publikasi/edit/") -> ScreenChrome(
        title = "Edit Publikasi",
        topBarStyle = AppTopBarStyle.StandardLight,
        showBackButton = true,
        showBottomBar = false,
        selectedTab = null
    )
    route == AppRoutes.ADMIN_NEWS -> ScreenChrome(
        title = "Kelola Berita",
        topBarStyle = AppTopBarStyle.StandardLight,
        showBackButton = true,
        showBottomBar = false,
        selectedTab = null
    )
    route == AppRoutes.ADMIN_NEWS_ADD -> ScreenChrome(
        title = "Tambah Berita Baru",
        topBarStyle = AppTopBarStyle.StandardLight,
        showBackButton = true,
        showBottomBar = false,
        selectedTab = null
    )
    route.startsWith("admin/berita/edit/") -> ScreenChrome(
        title = "Edit Berita",
        topBarStyle = AppTopBarStyle.StandardLight,
        showBackButton = true,
        showBottomBar = false,
        selectedTab = null
    )
    route == AppRoutes.ADMIN_ACHIEVEMENTS -> ScreenChrome(
        title = "Kelola Prestasi & Pencapaian",
        topBarStyle = AppTopBarStyle.StandardLight,
        showBackButton = true,
        showBottomBar = false,
        selectedTab = null
    )
    route == AppRoutes.ADMIN_ACHIEVEMENT_ADD -> ScreenChrome(
        title = "Tambah Prestasi & Pencapaian",
        topBarStyle = AppTopBarStyle.StandardLight,
        showBackButton = true,
        showBottomBar = false,
        selectedTab = null
    )
    route.startsWith("admin/prestasi/edit/") -> ScreenChrome(
        title = "Edit Prestasi & Pencapaian",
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
