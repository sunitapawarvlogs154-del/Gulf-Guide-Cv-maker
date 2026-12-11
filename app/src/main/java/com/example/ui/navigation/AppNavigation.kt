package com.example.ui.navigation

import android.app.Application
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.GulfAiRepository
import com.example.data.GulfRepository
import com.example.data.LanguagePreferences
import com.example.model.AppLanguage
import com.example.model.UiState
import com.example.model.WorkerCv
import com.example.strings.AppStrings
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CountryDetailScreen
import com.example.ui.screens.CvMakerScreen
import com.example.ui.screens.DocumentChecklistScreen
import com.example.ui.screens.GuideDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.LearnSectionTab
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SalaryCalculatorScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.viewmodel.AiAssistantViewModel
import com.example.ui.viewmodel.GulfViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

object AppRoutes {
    const val HOME = "home"
    const val LEARN = "learn"
    const val LEARN_WITH_TAB = "learn?tab={tab}"
    const val AI_ASSISTANT = "ai_assistant"
    const val SAVED = "saved"
    const val PROFILE = "profile"
    const val CV_MAKER = "cv_maker"
    const val CHECKLIST = "checklist"
    const val SALARY_CALC = "salary_calculator"
    const val COUNTRY_DETAIL = "country/{countryId}"
    const val GUIDE_DETAIL = "guide/{guideId}"

    fun learnWithTab(tab: LearnSectionTab) = "learn?tab=${tab.name}"
    fun countryDetail(countryId: String) = "country/$countryId"
    fun guideDetail(guideId: String) = "guide/$guideId"
}

private data class TopLevelTab(
    val route: String,
    val baseRoute: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val label: String,
    val testTag: String
)

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

@Composable
fun AppRoot(auth: FirebaseAuth = Firebase.auth) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val languagePreferences = remember(context) { LanguagePreferences(context.applicationContext) }
    val languageFlow = remember(languagePreferences) { languagePreferences.languageFlow }
    val authFlow = remember(auth) { auth.authStateFlow() }
    val preAuthLanguage by languageFlow.collectAsStateWithLifecycle(initialValue = AppLanguage.EN)
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val user = currentUser
    if (user == null) {
        AuthScreen(
            language = preAuthLanguage,
            onSelectLanguage = { lang ->
                scope.launch { languagePreferences.setLanguage(lang) }
            },
            onAuthSuccess = {}
        )
    } else {
        key(user.uid) {
            AuthenticatedAppShell(
                currentUserId = user.uid,
                displayName = user.displayName.orEmpty(),
                email = user.email
            )
        }
    }
}

@Composable
private fun AuthenticatedAppShell(
    currentUserId: String,
    displayName: String,
    email: String?
) {
    val gulfViewModel: GulfViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) as Application
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                GulfViewModel(
                    repository = GulfRepository(db),
                    languagePreferences = LanguagePreferences(app),
                    aiRepository = GulfAiRepository(),
                    currentUserId = currentUserId,
                    initialDisplayName = displayName,
                    initialEmail = email
                )
            }
        }
    )

    val aiViewModel: AiAssistantViewModel = viewModel(
        key = "ai_$currentUserId",
        factory = viewModelFactory {
            initializer { AiAssistantViewModel(GulfAiRepository()) }
        }
    )

    val language by gulfViewModel.language.collectAsStateWithLifecycle()
    val cvsState by gulfViewModel.cvsState.collectAsStateWithLifecycle()
    val checklistState by gulfViewModel.checklistState.collectAsStateWithLifecycle()
    val bookmarksState by gulfViewModel.bookmarksState.collectAsStateWithLifecycle()
    val isSaving by gulfViewModel.isSaving.collectAsStateWithLifecycle()
    val isPolishingSummary by gulfViewModel.isPolishingSummary.collectAsStateWithLifecycle()
    val statusMessage by gulfViewModel.statusMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            gulfViewModel.clearStatusMessage()
        }
    }

    var editingCv by remember { mutableStateOf<WorkerCv?>(null) }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val topTabs = remember(language) {
        listOf(
            TopLevelTab(
                route = AppRoutes.HOME,
                baseRoute = AppRoutes.HOME,
                selectedIcon = Icons.Rounded.Home,
                unselectedIcon = Icons.Outlined.Home,
                label = AppStrings.navHome.get(language),
                testTag = "nav_tab_home"
            ),
            TopLevelTab(
                route = AppRoutes.LEARN_WITH_TAB,
                baseRoute = AppRoutes.LEARN,
                selectedIcon = Icons.Rounded.MenuBook,
                unselectedIcon = Icons.Outlined.MenuBook,
                label = AppStrings.navLearn.get(language),
                testTag = "nav_tab_learn"
            ),
            TopLevelTab(
                route = AppRoutes.AI_ASSISTANT,
                baseRoute = AppRoutes.AI_ASSISTANT,
                selectedIcon = Icons.Rounded.AutoAwesome,
                unselectedIcon = Icons.Outlined.AutoAwesome,
                label = AppStrings.navAi.get(language),
                testTag = "nav_tab_ai"
            ),
            TopLevelTab(
                route = AppRoutes.SAVED,
                baseRoute = AppRoutes.SAVED,
                selectedIcon = Icons.Rounded.Bookmark,
                unselectedIcon = Icons.Outlined.BookmarkBorder,
                label = AppStrings.navSaved.get(language),
                testTag = "nav_tab_saved"
            ),
            TopLevelTab(
                route = AppRoutes.PROFILE,
                baseRoute = AppRoutes.PROFILE,
                selectedIcon = Icons.Rounded.Person,
                unselectedIcon = Icons.Outlined.PersonOutline,
                label = AppStrings.navProfile.get(language),
                testTag = "nav_tab_profile"
            )
        )
    }

    val isTopLevelRoute = currentRoute == AppRoutes.HOME ||
        currentRoute?.startsWith(AppRoutes.LEARN) == true ||
        currentRoute == AppRoutes.AI_ASSISTANT ||
        currentRoute == AppRoutes.SAVED ||
        currentRoute == AppRoutes.PROFILE

    fun navigateTopTab(targetRoute: String) {
        navController.navigate(targetRoute) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val checklistMap = (checklistState as? UiState.Success)?.data.orEmpty()
    val checklistCompletedCount = checklistMap.values.count { it }
    val bookmarksList = (bookmarksState as? UiState.Success)?.data.orEmpty()
    val savedCvCount = (cvsState as? UiState.Success)?.data?.size ?: 0

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 840.dp && isTopLevelRoute

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (isTopLevelRoute && !useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        topTabs.forEach { tab ->
                            val selected = currentRoute == tab.route ||
                                (tab.baseRoute == AppRoutes.LEARN && currentRoute?.startsWith(AppRoutes.LEARN) == true)
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    val dest = if (tab.baseRoute == AppRoutes.LEARN) {
                                        AppRoutes.learnWithTab(LearnSectionTab.COUNTRIES)
                                    } else tab.route
                                    navigateTopTab(dest)
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.secondary,
                                    selectedTextColor = MaterialTheme.colorScheme.secondary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        topTabs.forEach { tab ->
                            val selected = currentRoute == tab.route ||
                                (tab.baseRoute == AppRoutes.LEARN && currentRoute?.startsWith(AppRoutes.LEARN) == true)
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    val dest = if (tab.baseRoute == AppRoutes.LEARN) {
                                        AppRoutes.learnWithTab(LearnSectionTab.COUNTRIES)
                                    } else tab.route
                                    navigateTopTab(dest)
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(AppRoutes.HOME) {
                        HomeScreen(
                            userName = displayName,
                            language = language,
                            checklistCompletedCount = checklistCompletedCount,
                            onSelectLanguage = { gulfViewModel.setLanguage(it) },
                            onOpenCvMaker = {
                                editingCv = null
                                navController.navigate(AppRoutes.CV_MAKER)
                            },
                            onOpenVisaGuide = {
                                navController.navigate(AppRoutes.learnWithTab(LearnSectionTab.VISA))
                            },
                            onOpenChecklist = {
                                navController.navigate(AppRoutes.CHECKLIST)
                            },
                            onOpenJobPrep = {
                                navController.navigate(AppRoutes.learnWithTab(LearnSectionTab.TRADES))
                            },
                            onOpenInterviewPractice = {
                                navController.navigate(AppRoutes.learnWithTab(LearnSectionTab.INTERVIEW))
                            },
                            onOpenScamAlert = {
                                navController.navigate(AppRoutes.learnWithTab(LearnSectionTab.SCAM))
                            },
                            onOpenSalaryCalculator = {
                                navController.navigate(AppRoutes.SALARY_CALC)
                            },
                            onOpenAiAssistant = {
                                navigateTopTab(AppRoutes.AI_ASSISTANT)
                            },
                            onOpenCountryDetail = { countryId ->
                                navController.navigate(AppRoutes.countryDetail(countryId))
                            },
                            onOpenGuideDetail = { guideId ->
                                navController.navigate(AppRoutes.guideDetail(guideId))
                            }
                        )
                    }

                    composable(
                        route = AppRoutes.LEARN_WITH_TAB,
                        arguments = listOf(
                            navArgument("tab") {
                                type = NavType.StringType
                                defaultValue = LearnSectionTab.COUNTRIES.name
                            }
                        )
                    ) { entry ->
                        val tabArg = entry.arguments?.getString("tab")
                        val initialTab = LearnSectionTab.entries.firstOrNull { it.name == tabArg }
                            ?: LearnSectionTab.COUNTRIES
                        LearnScreen(
                            language = language,
                            initialTab = initialTab,
                            bookmarks = bookmarksList,
                            onSelectLanguage = { gulfViewModel.setLanguage(it) },
                            onToggleBookmark = { type, refId, title, subtitle ->
                                gulfViewModel.toggleBookmark(type, refId, title, subtitle)
                            },
                            onOpenCountryDetail = { countryId ->
                                navController.navigate(AppRoutes.countryDetail(countryId))
                            },
                            onOpenGuideDetail = { guideId ->
                                navController.navigate(AppRoutes.guideDetail(guideId))
                            }
                        )
                    }

                    composable(AppRoutes.AI_ASSISTANT) {
                        AiAssistantScreen(
                            language = language,
                            onSelectLanguage = { gulfViewModel.setLanguage(it) },
                            viewModel = aiViewModel
                        )
                    }

                    composable(AppRoutes.SAVED) {
                        SavedScreen(
                            language = language,
                            cvsState = cvsState,
                            bookmarksState = bookmarksState,
                            onCreateNewCv = {
                                editingCv = null
                                navController.navigate(AppRoutes.CV_MAKER)
                            },
                            onEditCv = { cv ->
                                editingCv = cv
                                navController.navigate(AppRoutes.CV_MAKER)
                            },
                            onDeleteCv = { cvId -> gulfViewModel.deleteCv(cvId) },
                            onOpenCountry = { countryId ->
                                navController.navigate(AppRoutes.countryDetail(countryId))
                            },
                            onOpenGuide = { guideId ->
                                navController.navigate(AppRoutes.guideDetail(guideId))
                            },
                            onRemoveBookmark = { bm ->
                                gulfViewModel.toggleBookmark(bm.itemType, bm.refId, bm.title, bm.subtitle)
                            }
                        )
                    }

                    composable(AppRoutes.PROFILE) {
                        ProfileScreen(
                            displayName = displayName,
                            email = email,
                            language = language,
                            checklistCompletedCount = checklistCompletedCount,
                            savedCvCount = savedCvCount,
                            onSelectLanguage = { gulfViewModel.setLanguage(it) },
                            onOpenChecklist = { navController.navigate(AppRoutes.CHECKLIST) },
                            onSignedOut = {}
                        )
                    }

                    composable(AppRoutes.CV_MAKER) {
                        CvMakerScreen(
                            language = language,
                            initialCv = editingCv,
                            isSaving = isSaving,
                            isPolishingSummary = isPolishingSummary,
                            onPolishSummary = { role, exp, skills, country, onGenerated ->
                                gulfViewModel.polishCvSummary(role, exp, skills, country, onGenerated)
                            },
                            onSaveCv = { cv, onSuccess ->
                                gulfViewModel.saveCv(cv, onSuccess)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(AppRoutes.CHECKLIST) {
                        DocumentChecklistScreen(
                            language = language,
                            checkedMap = checklistMap,
                            onToggleItem = { key, checked ->
                                gulfViewModel.setChecklistItem(key, checked)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(AppRoutes.SALARY_CALC) {
                        SalaryCalculatorScreen(
                            language = language,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = AppRoutes.COUNTRY_DETAIL,
                        arguments = listOf(navArgument("countryId") { type = NavType.StringType })
                    ) { entry ->
                        val countryId = entry.arguments?.getString("countryId") ?: "uae"
                        CountryDetailScreen(
                            countryId = countryId,
                            language = language,
                            bookmarks = bookmarksList,
                            onToggleBookmark = { type, refId, title, subtitle ->
                                gulfViewModel.toggleBookmark(type, refId, title, subtitle)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = AppRoutes.GUIDE_DETAIL,
                        arguments = listOf(navArgument("guideId") { type = NavType.StringType })
                    ) { entry ->
                        val guideId = entry.arguments?.getString("guideId") ?: "visa_verification"
                        GuideDetailScreen(
                            guideId = guideId,
                            language = language,
                            bookmarks = bookmarksList,
                            onToggleBookmark = { type, refId, title, subtitle ->
                                gulfViewModel.toggleBookmark(type, refId, title, subtitle)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
