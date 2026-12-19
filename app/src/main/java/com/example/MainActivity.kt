package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.domain.model.DownloadStatus
import com.example.ui.auth.AuthScreen
import com.example.ui.components.GlassNavItem
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.LiquidGlassBottomBar
import com.example.ui.detail.MangaDetailScreen
import com.example.ui.detail.MangaDetailViewModel
import com.example.ui.discover.DiscoverScreen
import com.example.ui.discover.DiscoverViewModel
import com.example.ui.downloads.DownloadsScreen
import com.example.ui.downloads.DownloadsViewModel
import com.example.ui.favorites.FavoritesScreen
import com.example.ui.favorites.FavoritesViewModel
import com.example.ui.profile.ProfileScreen
import com.example.ui.profile.ProfileViewModel
import com.example.ui.reader.ReaderScreen
import com.example.ui.reader.ReaderViewModel
import com.example.ui.search.SearchScreen
import com.example.ui.search.SearchViewModel
import com.example.ui.theme.MangaKulaTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

private object Routes {
  const val DISCOVER = "discover"
  const val SEARCH = "search"
  const val FAVORITES = "favorites"
  const val DOWNLOADS = "downloads"
  const val PROFILE = "profile"
  const val DETAIL = "detail/{mangaId}"
  const val READER = "reader/{mangaId}/{chapterId}"

  fun detail(mangaId: String) = "detail/$mangaId"
  fun reader(mangaId: String, chapterId: String) = "reader/$mangaId/$chapterId"
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val app = application as MangaKulaApplication
    setContent {
      MangaKulaTheme {
        MangaKulaAuthGate(app = app)
      }
    }
  }
}

@Composable
private fun MangaKulaAuthGate(app: MangaKulaApplication) {
  var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }

  DisposableEffect(Unit) {
    val listener = FirebaseAuth.AuthStateListener { auth ->
      currentUser = auth.currentUser
    }
    Firebase.auth.addAuthStateListener(listener)
    onDispose { Firebase.auth.removeAuthStateListener(listener) }
  }

  LiquidGlassBackground {
    val user = currentUser
    if (user == null) {
      AuthScreen(
        onAuthSuccess = { currentUser = Firebase.auth.currentUser },
      )
    } else {
      key(user.uid) {
        MangaKulaAppRoot(
          app = app,
          currentUser = user,
        )
      }
    }
  }
}

@Composable
fun MangaKulaAppRoot(
  app: MangaKulaApplication,
  currentUser: FirebaseUser,
) {
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route ?: Routes.DISCOVER

  val downloads by app.repository.observeAllDownloads().collectAsStateWithLifecycle(initialValue = emptyList())
  val activeOrCompletedDownloads = downloads.count {
    it.status == DownloadStatus.DOWNLOADING.name || it.status == DownloadStatus.COMPLETED.name
  }

  val topLevelRoutes = setOf(
    Routes.DISCOVER,
    Routes.SEARCH,
    Routes.FAVORITES,
    Routes.DOWNLOADS,
    Routes.PROFILE,
  )
  val showBottomBar = currentRoute in topLevelRoutes

  val navItems = listOf(
    GlassNavItem(
      route = Routes.DISCOVER,
      label = "Jelajahi",
      selectedIcon = Icons.Filled.Explore,
      unselectedIcon = Icons.Outlined.Explore,
    ),
    GlassNavItem(
      route = Routes.SEARCH,
      label = "Cari",
      selectedIcon = Icons.Filled.Search,
      unselectedIcon = Icons.Outlined.Search,
    ),
    GlassNavItem(
      route = Routes.FAVORITES,
      label = "Favorit",
      selectedIcon = Icons.Filled.Bookmark,
      unselectedIcon = Icons.Outlined.BookmarkBorder,
    ),
    GlassNavItem(
      route = Routes.DOWNLOADS,
      label = "Unduhan",
      selectedIcon = Icons.Filled.CloudDownload,
      unselectedIcon = Icons.Outlined.CloudDownload,
      badgeCount = activeOrCompletedDownloads,
    ),
    GlassNavItem(
      route = Routes.PROFILE,
      label = "Profil",
      selectedIcon = Icons.Filled.Person,
      unselectedIcon = Icons.Outlined.PersonOutline,
    ),
  )

  fun navigateTopLevel(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    NavHost(
      navController = navController,
      startDestination = Routes.DISCOVER,
      modifier = Modifier.fillMaxSize(),
    ) {
      composable(Routes.DISCOVER) {
        val vm: DiscoverViewModel = viewModel(
          factory = DiscoverViewModel.factory(app.repository, app.preferences)
        )
        DiscoverScreen(
          viewModel = vm,
          onMangaClick = { mangaId -> navController.navigate(Routes.detail(mangaId)) },
          onNavigateToSearch = { navigateTopLevel(Routes.SEARCH) },
          onNavigateToDownloads = { navigateTopLevel(Routes.DOWNLOADS) },
        )
      }

      composable(Routes.SEARCH) {
        val vm: SearchViewModel = viewModel(
          factory = SearchViewModel.factory(app.repository)
        )
        SearchScreen(
          viewModel = vm,
          onMangaClick = { mangaId -> navController.navigate(Routes.detail(mangaId)) },
        )
      }

      composable(Routes.FAVORITES) {
        val vm: FavoritesViewModel = viewModel(
          factory = FavoritesViewModel.factory(app.repository)
        )
        FavoritesScreen(
          viewModel = vm,
          onMangaClick = { mangaId -> navController.navigate(Routes.detail(mangaId)) },
          onExploreClick = { navigateTopLevel(Routes.DISCOVER) },
        )
      }

      composable(Routes.DOWNLOADS) {
        val vm: DownloadsViewModel = viewModel(
          factory = DownloadsViewModel.factory(app.repository, app.preferences)
        )
        DownloadsScreen(
          viewModel = vm,
          onOpenMangaDetail = { mangaId -> navController.navigate(Routes.detail(mangaId)) },
          onReadOfflineChapter = { mangaId, chapterId ->
            navController.navigate(Routes.reader(mangaId, chapterId))
          },
        )
      }

      composable(Routes.PROFILE) {
        val vm: ProfileViewModel = viewModel(
          key = "profile_${currentUser.uid}",
          factory = ProfileViewModel.factory(
            userId = currentUser.uid,
            initialName = currentUser.displayName.orEmpty(),
            initialEmail = currentUser.email.orEmpty(),
            initialPhotoUrl = currentUser.photoUrl?.toString().orEmpty(),
            profileRepository = app.userProfileRepository,
            mangaRepository = app.repository,
          ),
        )
        ProfileScreen(
          viewModel = vm,
          onOpenMangaDetail = { mangaId -> navController.navigate(Routes.detail(mangaId)) },
        )
      }

      composable(
        route = Routes.DETAIL,
        arguments = listOf(navArgument("mangaId") { type = NavType.StringType }),
      ) { entry ->
        val mangaId = entry.arguments?.getString("mangaId") ?: return@composable
        val vm: MangaDetailViewModel = viewModel(
          key = "detail_$mangaId",
          factory = MangaDetailViewModel.factory(mangaId, app.repository, app.preferences),
        )
        MangaDetailScreen(
          viewModel = vm,
          onBack = { navController.popBackStack() },
          onOpenReader = { mId, chId -> navController.navigate(Routes.reader(mId, chId)) },
        )
      }

      composable(
        route = Routes.READER,
        arguments = listOf(
          navArgument("mangaId") { type = NavType.StringType },
          navArgument("chapterId") { type = NavType.StringType },
        ),
      ) { entry ->
        val mangaId = entry.arguments?.getString("mangaId") ?: return@composable
        val chapterId = entry.arguments?.getString("chapterId") ?: return@composable
        val vm: ReaderViewModel = viewModel(
          key = "reader_${mangaId}_$chapterId",
          factory = ReaderViewModel.factory(mangaId, chapterId, app.repository, app.preferences),
        )
        ReaderScreen(
          viewModel = vm,
          onBack = { navController.popBackStack() },
        )
      }
    }

    if (showBottomBar) {
      LiquidGlassBottomBar(
        items = navItems,
        currentRoute = currentRoute,
        onSelect = { navigateTopLevel(it) },
        modifier = Modifier.align(Alignment.BottomCenter),
      )
    }
  }
}
