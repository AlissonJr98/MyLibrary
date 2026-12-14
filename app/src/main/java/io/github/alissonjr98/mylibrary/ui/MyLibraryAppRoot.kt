package io.github.alissonjr98.mylibrary.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import io.github.alissonjr98.mylibrary.ui.bookform.BookFormScreen
import io.github.alissonjr98.mylibrary.ui.bookform.BookFormViewModel
import io.github.alissonjr98.mylibrary.ui.navigation.Routes
import io.github.alissonjr98.mylibrary.ui.shelf.ShelfScreen
import io.github.alissonjr98.mylibrary.ui.shelf.ShelfViewModel

@Composable
fun MyLibraryAppRoot() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val bottomRoutes = setOf(Routes.SHELF, Routes.WISHLIST, Routes.STATS, Routes.SETTINGS)

    Scaffold(
        bottomBar = {
            if (currentRoute in bottomRoutes) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == Routes.SHELF,
                        onClick = {
                            navController.navigate(Routes.SHELF) {
                                launchSingleTop = true
                                popUpTo(Routes.SHELF) { saveState = true }
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Book, contentDescription = "Estante") },
                        label = { Text("Estante") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Routes.WISHLIST,
                        onClick = {
                            navController.navigate(Routes.WISHLIST) {
                                launchSingleTop = true
                                popUpTo(Routes.SHELF) { saveState = true }
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Favorite, contentDescription = "Desejos") },
                        label = { Text("Desejos") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Routes.STATS,
                        onClick = {
                            navController.navigate(Routes.STATS) {
                                launchSingleTop = true
                                popUpTo(Routes.SHELF) { saveState = true }
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.BarChart, contentDescription = "Estatísticas") },
                        label = { Text("Estatísticas") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Routes.SETTINGS,
                        onClick = {
                            navController.navigate(Routes.SETTINGS) {
                                launchSingleTop = true
                                popUpTo(Routes.SHELF) { saveState = true }
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Configurações") },
                        label = { Text("Ajustes") }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SHELF,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.SHELF) {
                val vm: ShelfViewModel = hiltViewModel()
                val state by vm.shelfState.collectAsStateWithLifecycle()
                ShelfScreen(
                    state = state,
                    isWishlist = false,
                    onTabSelected = vm::onTabSelected,
                    onSearchChanged = vm::onSearchQueryChanged,
                    onGenreSelected = vm::onGenreFilterSelected,
                    onSortSelected = vm::onSortSelected,
                    onBookClick = { id -> navController.navigate(Routes.bookForm(bookId = id)) },
                    onAdvanceStatus = vm::advanceReadingStatus,
                    onDeleteBook = vm::deleteBook,
                    onUndoDelete = vm::undoDelete,
                    onAddBookClick = { navController.navigate(Routes.bookForm(wishlist = false)) }
                )
            }

            composable(Routes.WISHLIST) {
                val vm: ShelfViewModel = hiltViewModel()
                val state by vm.wishlistState.collectAsStateWithLifecycle()
                ShelfScreen(
                    state = state,
                    isWishlist = true,
                    onTabSelected = vm::onTabSelected,
                    onSearchChanged = vm::onSearchQueryChanged,
                    onGenreSelected = vm::onGenreFilterSelected,
                    onSortSelected = vm::onSortSelected,
                    onBookClick = { id -> navController.navigate(Routes.bookForm(bookId = id)) },
                    onAdvanceStatus = vm::advanceReadingStatus,
                    onDeleteBook = vm::deleteBook,
                    onUndoDelete = vm::undoDelete,
                    onAddBookClick = { navController.navigate(Routes.bookForm(wishlist = true)) }
                )
            }

            composable(Routes.STATS) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Estatísticas (Etapa 10)")
                }
            }

            composable(Routes.SETTINGS) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Configurações (Etapa 12)")
                }
            }

            composable(
                route = Routes.BOOK_FORM,
                arguments = listOf(
                    navArgument("bookId") { type = NavType.LongType; defaultValue = -1L },
                    navArgument("wishlist") { type = NavType.BoolType; defaultValue = false }
                )
            ) {
                val vm: BookFormViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                BookFormScreen(
                    state = state,
                    onUpdate = vm::updateState,
                    onSave = vm::save,
                    onDismissDuplicate = vm::dismissDuplicateWarning,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
