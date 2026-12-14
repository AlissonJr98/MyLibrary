package io.github.alissonjr98.mylibrary.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
import io.github.alissonjr98.mylibrary.ui.detail.BookDetailScreen
import io.github.alissonjr98.mylibrary.ui.detail.BookDetailViewModel
import io.github.alissonjr98.mylibrary.ui.navigation.Routes
import io.github.alissonjr98.mylibrary.ui.prices.BookPricesScreen
import io.github.alissonjr98.mylibrary.ui.prices.BookPricesViewModel
import io.github.alissonjr98.mylibrary.ui.scanner.IsbnScannerHelper
import io.github.alissonjr98.mylibrary.ui.search.OnlineSearchScreen
import io.github.alissonjr98.mylibrary.ui.search.OnlineSearchViewModel
import io.github.alissonjr98.mylibrary.ui.settings.SettingsScreen
import io.github.alissonjr98.mylibrary.ui.settings.SettingsViewModel
import io.github.alissonjr98.mylibrary.ui.shelf.ShelfScreen
import io.github.alissonjr98.mylibrary.ui.shelf.ShelfViewModel
import io.github.alissonjr98.mylibrary.ui.stats.StatsScreen
import io.github.alissonjr98.mylibrary.ui.stats.StatsViewModel

@Composable
fun MyLibraryAppRoot() {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val bottomRoutes = setOf(Routes.SHELF, Routes.WISHLIST, Routes.STATS, Routes.SETTINGS)
    var addDialogWishlist by remember { mutableStateOf<Boolean?>(null) }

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
                    onBookClick = { id -> navController.navigate(Routes.bookDetail(id)) },
                    onAdvanceStatus = vm::advanceReadingStatus,
                    onDeleteBook = vm::deleteBook,
                    onUndoDelete = vm::undoDelete,
                    onAddBookClick = { addDialogWishlist = false }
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
                    onBookClick = { id -> navController.navigate(Routes.bookDetail(id)) },
                    onAdvanceStatus = vm::advanceReadingStatus,
                    onDeleteBook = vm::deleteBook,
                    onUndoDelete = vm::undoDelete,
                    onAddBookClick = { addDialogWishlist = true }
                )
            }

            composable(Routes.STATS) {
                val vm: StatsViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                StatsScreen(
                    state = state,
                    onChangeYear = vm::changeYear,
                    onToggleGenreScopeAll = vm::setGenreScopeAll,
                    onSaveGoal = vm::saveGoal
                )
            }

            composable(Routes.SETTINGS) {
                val vm: SettingsViewModel = hiltViewModel()
                SettingsScreen(viewModel = vm)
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

            composable(
                route = Routes.BOOK_DETAIL,
                arguments = listOf(navArgument("bookId") { type = NavType.LongType })
            ) {
                val vm: BookDetailViewModel = hiltViewModel()
                val book by vm.book.collectAsStateWithLifecycle()
                BookDetailScreen(
                    book = book,
                    todayIso = vm.todayIso(),
                    onUpdateStatus = vm::updateStatus,
                    onUpdateRating = vm::updateRating,
                    onUpdateNotes = vm::updateNotes,
                    onUpdateCurrentPage = vm::updateCurrentPage,
                    onToggleOwned = vm::toggleOwned,
                    onEditClick = { id -> navController.navigate(Routes.bookForm(bookId = id)) },
                    onPricesClick = { id -> navController.navigate(Routes.bookPrices(id)) },
                    onDeleteClick = { vm.deleteBook { navController.popBackStack() } },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.BOOK_PRICES,
                arguments = listOf(navArgument("bookId") { type = NavType.LongType })
            ) {
                val vm: BookPricesViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                BookPricesScreen(
                    state = state,
                    onAddPrice = vm::addPrice,
                    onUpdateTargetPrice = vm::updateTargetPrice,
                    onDeletePrice = vm::deletePrice,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.ONLINE_SEARCH,
                arguments = listOf(
                    navArgument("wishlist") { type = NavType.BoolType; defaultValue = false },
                    navArgument("query") { type = NavType.StringType; defaultValue = "" }
                )
            ) {
                val vm: OnlineSearchViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                OnlineSearchScreen(
                    state = state,
                    onQueryChanged = vm::onQueryChanged,
                    onTogglePortugueseOnly = vm::onTogglePortugueseOnly,
                    onLoadMore = vm::loadMore,
                    onAddResult = vm::addResult,
                    onDismissDuplicate = vm::dismissDuplicate,
                    onClearAddedMessage = vm::clearAddedMessage,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }

    addDialogWishlist?.let { wishlist ->
        AlertDialog(
            onDismissRequest = { addDialogWishlist = null },
            title = { Text("Adicionar livro") },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    TextButton(
                        onClick = {
                            addDialogWishlist = null
                            navController.navigate(Routes.onlineSearch(wishlist = wishlist))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Buscar online (Google Books / Open Library)")
                    }
                    TextButton(
                        onClick = {
                            addDialogWishlist = null
                            IsbnScannerHelper.scanIsbn(
                                context = context,
                                onScanned = { isbn ->
                                    navController.navigate(
                                        Routes.onlineSearch(wishlist = wishlist, query = isbn)
                                    )
                                },
                                onError = { msg ->
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                }
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Escanear ISBN (câmera)")
                    }
                    TextButton(
                        onClick = {
                            addDialogWishlist = null
                            navController.navigate(Routes.bookForm(wishlist = wishlist))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cadastro manual")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { addDialogWishlist = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
