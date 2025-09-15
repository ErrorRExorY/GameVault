package de.exory.gamevault.ui

import android.Manifest
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import de.exory.gamevault.ui.navigation.*
import de.exory.gamevault.ui.screen.*
import de.exory.gamevault.ui.viewmodel.CommunityViewModel
import de.exory.gamevault.ui.viewmodel.HomeViewModel
import de.exory.gamevault.ui.viewmodel.IntentViewModel
import de.exory.gamevault.ui.viewmodel.OnboardingViewModel
import de.exory.gamevault.ui.viewmodel.UserViewModel
import de.exory.gamevault.ui.viewmodel.WatchListViewModel
import org.koin.androidx.compose.koinViewModel

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppStart(
    onRequestNotificationPermission: (String) -> Unit,
    initialGameId: Int?,
) {
    val userViewModel: UserViewModel = koinViewModel()
    val onboardingViewModel: OnboardingViewModel = koinViewModel()
    val homeViewModel: HomeViewModel = koinViewModel()
    val intentViewModel: IntentViewModel = koinViewModel()
    val watchListViewModel: WatchListViewModel = koinViewModel()
    val communityViewModel: CommunityViewModel = koinViewModel()

    val navController = rememberNavController()
    val currentBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStack?.destination?.route

    val user by userViewModel.currentUser.collectAsState()
    val onboardingCompleted by userViewModel.isOnboardingCompleted.collectAsState()
    val requestPermissionEvent by intentViewModel.requestPermissionEvent.collectAsState()

    val startDestination = HomeRoute

    LaunchedEffect(user, onboardingCompleted, requestPermissionEvent) {
        if (user != null && !onboardingCompleted) {
            navController.navigate(OnboardingRoute) {
                popUpTo(HomeRoute::class.qualifiedName!!) { inclusive = false }
                launchSingleTop = true
            }
        }
        if (requestPermissionEvent) {
            onRequestNotificationPermission(Manifest.permission.POST_NOTIFICATIONS)
        }
        initialGameId?.let { id ->
            navController.navigate(GameDetailRoute(gameId=id))
        }

    }

    val isMainScreen = currentRoute in listOf(
        HomeRoute::class.qualifiedName,
        FavoritesRoute::class.qualifiedName,
        ProfileRoute::class.qualifiedName
    )

    val topBarTitle = when (currentBackStack?.destination?.route) {
        HomeRoute::class.qualifiedName -> "GameVault"
        FavoritesRoute::class.qualifiedName -> "Favoriten"
        ProfileRoute::class.qualifiedName -> "Profil"
        LoginRoute::class.qualifiedName -> "Login"
        RegisterRoute::class.qualifiedName -> "Registrieren"
        OnboardingRoute::class.qualifiedName -> "Onboarding"
        else -> "GameVault"
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(topBarTitle) },
                navigationIcon = {
                    if (!isMainScreen) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück")
                        }
                    }
                },
                actions = {
                    if (isMainScreen && currentRoute != ProfileRoute::class.qualifiedName) {
                        IconButton(onClick = { navController.navigate(ProfileRoute) }) {
                            Icon(Icons.Default.Person, contentDescription = "Profil")
                        }
                    }
                }
            )
        },
        bottomBar = {
            BottomAppBar(
                containerColor = Color.Transparent,
                tonalElevation = 0.dp
            ) {
                val homeSelected = currentRoute == HomeRoute::class.qualifiedName
                val favoritesSelected = currentRoute == FavoritesRoute::class.qualifiedName
                val profileSelected = currentRoute == ProfileRoute::class.qualifiedName
                val watchlistSelected = currentRoute == WatchlistRoute::class.qualifiedName

                IconButton(
                    onClick = {
                        navController.navigate(HomeRoute) {
                            popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Default.Home,
                        contentDescription = "Home",
                        tint = if (homeSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = {
                        navController.navigate(FavoritesRoute) {
                            popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = "Favoriten",
                        tint = if (favoritesSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = {
                        navController.navigate(WatchlistRoute) {
                            popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Filled.Notifications,
                        contentDescription = "Watchlist",
                        tint = if (watchlistSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = {
                        navController.navigate(CommunityRoute) {
                            popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Filled.Notifications,
                        contentDescription = "Community",
                        tint = if (watchlistSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = {
                        navController.navigate(ProfileRoute) {
                            popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = "Profil",
                        tint = if (profileSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<ProfileRoute> {
                ProfileScreen(
                    viewModel = userViewModel,
                    intentViewModel = intentViewModel,
                    onLoginClick = { navController.navigate(LoginRoute) },
                    onRegisterClick = { navController.navigate(RegisterRoute) }
                )
            }
            composable<LoginRoute> {
                LoginScreen(
                    viewModel = userViewModel,
                    onLoginSuccess = {
                        if (userViewModel.isOnboardingCompleted.value) {
                            navController.navigate(HomeRoute) {
                                popUpTo(ProfileRoute::class.qualifiedName!!) { inclusive = true }
                            }
                        } else {
                            navController.navigate(OnboardingRoute) {
                                popUpTo(ProfileRoute::class.qualifiedName!!) { inclusive = true }
                            }
                        }
                    }
                )
            }
            composable<RegisterRoute> {
                RegisterScreen(
                    viewModel = userViewModel,
                    onRegisterSuccess = {
                        navController.navigate(OnboardingRoute) {
                            popUpTo(LoginRoute::class.qualifiedName!!)
                        }
                    }
                )
            }
            composable<OnboardingRoute> {
                OnboardingScreen(
                    userViewModel = userViewModel,
                    onboardingViewModel = onboardingViewModel,
                    onOnboardingComplete = {
                        navController.navigate(HomeRoute) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                )
            }
            composable<HomeRoute> {
                HomeScreen(
                    viewModel = homeViewModel,
                    userViewModel = userViewModel,
                    onGameClick = { gameId ->
                        navController.navigate(GameDetailRoute(gameId))
                    },
                    watchListViewModel = watchListViewModel
                )
            }
            composable<GameDetailRoute> {
                GameDetailScreen(
                    onGameSeriesClick = { gameId ->
                        navController.navigate(GameDetailRoute(gameId))
                    },
                    userViewModel = userViewModel,
                    watchListViewModel = watchListViewModel
                )
            }
            composable<FavoritesRoute> {
                FavoritesScreen(
                    viewModel = userViewModel,
                    onGameClick = { gameId ->
                        navController.navigate(GameDetailRoute(gameId))
                    },
                    watchListViewModel = watchListViewModel
                )
            }
            composable<WatchlistRoute> {
                WatchlistScreen(
                    viewModel = userViewModel,
                    onGameClick = { gameId ->
                        navController.navigate(GameDetailRoute(gameId))
                    },
                    watchListViewModel = watchListViewModel
                )
            }
            composable<CommunityRoute> {
                CommunityScreen(
                    viewModel = communityViewModel
                )
            }
        }
    }
}
