package com.mohit.shivarpan.ui.nav

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mohit.shivarpan.R
import com.mohit.shivarpan.core.Graph
import com.mohit.shivarpan.ui.admin.AdminEditScreen
import com.mohit.shivarpan.ui.admin.AdminHomeScreen
import com.mohit.shivarpan.ui.admin.AdminListScreen
import com.mohit.shivarpan.ui.admin.AdminUsersScreen
import com.mohit.shivarpan.ui.auth.LoginScreen
import com.mohit.shivarpan.ui.auth.SetupIncompleteScreen
import com.mohit.shivarpan.ui.bhajan.BhajanScreen
import com.mohit.shivarpan.ui.books.BooksScreen
import com.mohit.shivarpan.ui.books.ReaderScreen
import com.mohit.shivarpan.ui.components.EmptyState
import com.mohit.shivarpan.ui.components.ScreenFrame
import com.mohit.shivarpan.ui.daily.DailyScreen
import com.mohit.shivarpan.ui.darshan.DarshanScreen
import com.mohit.shivarpan.ui.darshan.TempleScreen
import com.mohit.shivarpan.ui.deity.DeitiesScreen
import com.mohit.shivarpan.ui.deity.DeityDetailScreen
import com.mohit.shivarpan.ui.history.HistoryScreen
import com.mohit.shivarpan.ui.home.HomeScreen
import com.mohit.shivarpan.ui.notices.NoticesScreen
import com.mohit.shivarpan.ui.onboarding.OnboardingScreen
import com.mohit.shivarpan.ui.profile.ProfileScreen
import com.mohit.shivarpan.ui.quiz.QuizPlayScreen
import com.mohit.shivarpan.ui.quiz.QuizzesScreen
import com.mohit.shivarpan.ui.rashifal.RashifalScreen
import com.mohit.shivarpan.ui.splash.SplashScreen
import com.mohit.shivarpan.ui.theme.Dv
import com.mohit.shivarpan.ui.video.VideoScreen

/** लॉगिन/सेटअप की स्थिति देखकर बताता है कि अगली स्क्रीन कौन-सी होनी चाहिए। */
fun entryRoute(): String {
    val s = Graph.session.value
    return when {
        !Graph.firebaseReady -> Routes.SETUP
        !s.loggedIn -> Routes.LOGIN
        s.profileOk && s.deityId.isBlank() -> Routes.ONBOARD
        else -> Routes.MAIN
    }
}

private fun NavHostController.goClearing(route: String) {
    navigate(route) { popUpTo(0) { inclusive = true }; launchSingleTop = true }
}

@Composable
fun AppRoot(pendingRoute: MutableState<String?>) {
    val nav = rememberNavController()
    val session by Graph.session.collectAsState()
    val backEntry by nav.currentBackStackEntryAsState()
    val current = backEntry?.destination?.route

    // सूचना टैप करने पर आई स्क्रीन खोलना (सिर्फ़ तब जब यूज़र लॉगिन हो चुका हो)
    LaunchedEffect(pendingRoute.value, current, session.uid) {
        val wanted = pendingRoute.value ?: return@LaunchedEffect
        if (current == null || current == Routes.SPLASH) return@LaunchedEffect
        pendingRoute.value = null
        val target = Routes.fromNotice(wanted)
        if (target != null && session.loggedIn && current != Routes.LOGIN && current != Routes.ONBOARD && current != Routes.SETUP) {
            nav.navigate(target)
        }
    }

    NavHost(
        navController = nav,
        startDestination = Routes.SPLASH,
        enterTransition = { fadeIn(tween(260)) },
        exitTransition = { fadeOut(tween(160)) },
        popEnterTransition = { fadeIn(tween(260)) },
        popExitTransition = { fadeOut(tween(160)) }
    ) {
        composable(Routes.SPLASH) { SplashScreen { nav.goClearing(entryRoute()) } }
        composable(Routes.SETUP) { SetupIncompleteScreen() }
        composable(Routes.LOGIN) { LoginScreen { nav.goClearing(entryRoute()) } }
        composable(Routes.ONBOARD) {
            OnboardingScreen(isChange = false, onBack = null) { nav.goClearing(Routes.MAIN) }
        }
        composable(Routes.CHANGE_DEITY) {
            OnboardingScreen(isChange = true, onBack = { nav.popBackStack() }) { nav.popBackStack() }
        }
        composable(Routes.MAIN) { MainScreen(nav) }

        composable(Routes.DAILY) { DailyScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.RASHIFAL) { RashifalScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.DEITIES) { DeitiesScreen(nav) }
        composable(Routes.DEITY, arguments = listOf(navArgument("id") { type = NavType.StringType })) { e ->
            DeityDetailScreen(e.arguments?.getString("id").orEmpty(), nav)
        }
        composable(
            Routes.DARSHAN,
            arguments = listOf(navArgument("deity") { type = NavType.StringType; defaultValue = "" })
        ) { e ->
            DarshanScreen(nav, initialDeity = e.arguments?.getString("deity").orEmpty(), showBack = true)
        }
        composable(Routes.TEMPLE, arguments = listOf(navArgument("id") { type = NavType.StringType })) { e ->
            TempleScreen(e.arguments?.getString("id").orEmpty(), nav)
        }
        composable(Routes.BHAJAN) { BhajanScreen(nav, showBack = true) }
        composable(
            Routes.VIDEO,
            arguments = listOf(
                navArgument("id") { type = NavType.StringType; defaultValue = "" },
                navArgument("title") { type = NavType.StringType; defaultValue = "" },
                navArgument("type") { type = NavType.StringType; defaultValue = "video" }
            )
        ) { e ->
            VideoScreen(
                videoId = e.arguments?.getString("id").orEmpty(),
                title = e.arguments?.getString("title").orEmpty(),
                historyType = e.arguments?.getString("type").orEmpty(),
                onBack = { nav.popBackStack() }
            )
        }
        composable(Routes.BOOKS) { BooksScreen(nav, showBack = true) }
        composable(Routes.READER, arguments = listOf(navArgument("id") { type = NavType.StringType })) { e ->
            ReaderScreen(e.arguments?.getString("id").orEmpty(), onBack = { nav.popBackStack() })
        }
        composable(Routes.QUIZZES) { QuizzesScreen(nav) }
        composable(Routes.QUIZ, arguments = listOf(navArgument("id") { type = NavType.StringType })) { e ->
            QuizPlayScreen(e.arguments?.getString("id").orEmpty(), onBack = { nav.popBackStack() })
        }
        composable(
            Routes.HISTORY,
            arguments = listOf(
                navArgument("uid") { type = NavType.StringType; defaultValue = "" },
                navArgument("label") { type = NavType.StringType; defaultValue = "" }
            )
        ) { e ->
            HistoryScreen(
                uid = e.arguments?.getString("uid").orEmpty(),
                label = e.arguments?.getString("label").orEmpty(),
                nav = nav
            )
        }

        // ---- Admin ----
        composable(Routes.ADMIN) { AdminGate(nav) { AdminHomeScreen(nav) } }
        composable(Routes.ADMIN_USERS) { AdminGate(nav) { AdminUsersScreen(nav) } }
        composable(Routes.ADMIN_LIST, arguments = listOf(navArgument("path") { type = NavType.StringType })) { e ->
            AdminGate(nav) { AdminListScreen(e.arguments?.getString("path").orEmpty(), nav) }
        }
        composable(
            Routes.ADMIN_EDIT,
            arguments = listOf(
                navArgument("path") { type = NavType.StringType },
                navArgument("id") { type = NavType.StringType; defaultValue = "" }
            )
        ) { e ->
            AdminGate(nav) {
                AdminEditScreen(
                    path = e.arguments?.getString("path").orEmpty(),
                    id = e.arguments?.getString("id").orEmpty().ifBlank { null },
                    nav = nav
                )
            }
        }
    }
}

/** Admin न होने पर Admin-स्क्रीन नहीं खुलती (असली रोक Firestore Rules में भी है)। */
@Composable
private fun AdminGate(nav: NavHostController, content: @Composable () -> Unit) {
    val session by Graph.session.collectAsState()
    if (session.isAdmin) {
        content()
    } else {
        ScreenFrame(stringResource(R.string.admin_panel), onBack = { nav.popBackStack() }) {
            EmptyState(stringResource(R.string.admin_denied), symbol = "🔒")
        }
    }
}

private data class Tab(val label: Int, val icon: ImageVector)

private val tabs = listOf(
    Tab(R.string.tab_home, Icons.Rounded.Home),
    Tab(R.string.tab_darshan, Icons.Rounded.Place),
    Tab(R.string.tab_books, Icons.Rounded.MenuBook),
    Tab(R.string.tab_notices, Icons.Rounded.Notifications),
    Tab(R.string.tab_profile, Icons.Rounded.Person)
)

/** नीचे की पाँच-बटन पट्टी वाली मुख्य स्क्रीन: होम | दर्शन | पुस्तकें | सूचनाएँ | प्रोफ़ाइल */
@Composable
fun MainScreen(nav: NavHostController) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val session by Graph.session.collectAsState()

    Scaffold(
        containerColor = Dv.Navy,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar(containerColor = Dv.NavyMid) {
                tabs.forEachIndexed { index, t ->
                    NavigationBarItem(
                        selected = tab == index,
                        onClick = { tab = index },
                        icon = { Icon(t.icon, contentDescription = null) },
                        label = { Text(stringResource(t.label)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Dv.Gold,
                            selectedTextColor = Dv.Gold,
                            indicatorColor = Dv.Royal.copy(alpha = 0.35f),
                            unselectedIconColor = Dv.TextLo,
                            unselectedTextColor = Dv.TextLo
                        )
                    )
                }
            }
        }
    ) { pad ->
        Box(Modifier.padding(pad)) {
            when (tab) {
                0 -> HomeScreen(nav)
                1 -> DarshanScreen(nav, initialDeity = session.deityId, showBack = false)
                2 -> BooksScreen(nav, showBack = false)
                3 -> NoticesScreen(nav)
                else -> ProfileScreen(nav)
            }
        }
    }
}
