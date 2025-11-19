package com.gifttracker.apps.znwuk.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.gifttracker.apps.znwuk.data.database.GiftDatabase
import com.gifttracker.apps.znwuk.data.repository.GiftRepository
import com.gifttracker.apps.znwuk.ui.screen.AllItemsScreen
import com.gifttracker.apps.znwuk.ui.screen.AppTheme
import com.gifttracker.apps.znwuk.ui.screen.GiftScreen
import com.gifttracker.apps.znwuk.ui.screen.MainScreen
import com.gifttracker.apps.znwuk.ui.screen.SettingsScreen
import com.gifttracker.apps.znwuk.ui.screen.gifts.AddEditGiftScreen
import com.gifttracker.apps.znwuk.ui.screen.gifts.GiftsListScreen
import com.gifttracker.apps.znwuk.ui.screen.wishlist.AddEditWishlistScreen
import com.gifttracker.apps.znwuk.ui.screen.wishlist.WishlistScreen
import com.gifttracker.apps.znwuk.ui.viewmodel.GiftViewModel
import com.gifttracker.apps.znwuk.ui.viewmodel.GiftViewModelFactory

sealed class Screen(val route: String) {
    object Main : Screen("main")
    object GiftContent : Screen("gift_content/{address}") {
        fun createRoute(address: String) = "gift_content/$address"
    }
    object GiftsList : Screen("gifts_list")
    object AddGift : Screen("add_gift")
    object EditGift : Screen("edit_gift/{giftId}") {
        fun createRoute(giftId: Long) = "edit_gift/$giftId"
    }
    object Wishlist : Screen("wishlist")
    object AddWish : Screen("add_wish")
    object EditWish : Screen("edit_wish/{wishId}") {
        fun createRoute(wishId: Long) = "edit_wish/$wishId"
    }
    object AllItems : Screen("all_items")
    object Settings : Screen("settings")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String,
    contentAddress: String? = null,
    currentTheme: AppTheme,
    onThemeChange: (AppTheme) -> Unit
) {
    val context = LocalContext.current
    val database = remember { GiftDatabase.getDatabase(context) }
    val repository = remember { GiftRepository(database.giftDao(), database.wishlistDao()) }
    val viewModel: GiftViewModel = viewModel(
        factory = remember { GiftViewModelFactory(repository) }
    )
    
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Main.route) {
            MainScreen(
                onGiftsClick = { navController.navigate(Screen.GiftsList.route) },
                onWishlistClick = { navController.navigate(Screen.Wishlist.route) },
                onAllItemsClick = { navController.navigate(Screen.AllItems.route) },
                onSettingsClick = { navController.navigate(Screen.Settings.route) }
            )
        }
        
        composable(Screen.Settings.route) {
            SettingsScreen(
                currentTheme = currentTheme,
                onThemeChange = onThemeChange,
                onDeleteAllData = { viewModel.deleteAllData() },
                onBack = { navController.popBackStack() }
            )
        }
        
        composable(Screen.AllItems.route) {
            val gifts by viewModel.gifts.collectAsState(initial = emptyList())
            val wishlistItems by viewModel.wishlistItems.collectAsState(initial = emptyList())
            AllItemsScreen(
                gifts = gifts,
                wishlistItems = wishlistItems,
                onGiftClick = { giftId ->
                    navController.navigate(Screen.EditGift.createRoute(giftId))
                },
                onWishClick = { wishId ->
                    navController.navigate(Screen.EditWish.createRoute(wishId))
                },
                onToggleWishReceived = { item ->
                    viewModel.toggleWishlistItemReceived(item)
                },
                onDeleteGift = { gift ->
                    viewModel.deleteGift(gift)
                },
                onDeleteWish = { item ->
                    viewModel.deleteWishlistItem(item)
                },
                onBack = { navController.popBackStack() }
            )
        }
        
        composable(Screen.GiftContent.route) { backStackEntry ->
            val address = backStackEntry.arguments?.getString("address") ?: contentAddress ?: ""
            GiftScreen(contentAddress = address)
        }
        
        composable(Screen.GiftsList.route) {
            val gifts by viewModel.gifts.collectAsState(initial = emptyList())
            GiftsListScreen(
                gifts = gifts,
                onAddClick = { navController.navigate(Screen.AddGift.route) },
                onGiftClick = { giftId ->
                    navController.navigate(Screen.EditGift.createRoute(giftId))
                },
                onDeleteClick = { gift ->
                    viewModel.deleteGift(gift)
                }
            )
        }
        
        composable(Screen.AddGift.route) {
            val scope = rememberCoroutineScope()
            AddEditGiftScreen(
                gift = null,
                onSave = { gift ->
                    viewModel.insertGift(gift)
                    scope.launch {
                        delay(300)
                        navController.popBackStack()
                    }
                },
                onCancel = { navController.popBackStack() }
            )
        }
        
        composable(Screen.EditGift.route) { backStackEntry ->
            val giftId = backStackEntry.arguments?.getString("giftId")?.toLongOrNull()
            var gift by remember { mutableStateOf<com.gifttracker.apps.znwuk.data.model.Gift?>(null) }
            
            LaunchedEffect(giftId) {
                if (giftId != null) {
                    gift = viewModel.getGiftById(giftId)
                }
            }
            
            val scope = rememberCoroutineScope()
            gift?.let { loadedGift ->
                AddEditGiftScreen(
                    gift = loadedGift,
                    onSave = { updatedGift ->
                        viewModel.updateGift(updatedGift)
                        scope.launch {
                            kotlinx.coroutines.delay(100)
                            navController.popBackStack()
                        }
                    },
                    onCancel = { navController.popBackStack() }
                )
            } ?: run {
                Box(modifier = Modifier.fillMaxSize()) {
                    CircularProgressIndicator()
                }
            }
        }
        
        composable(Screen.Wishlist.route) {
            val wishlistItems by viewModel.wishlistItems.collectAsState(initial = emptyList())
            WishlistScreen(
                items = wishlistItems,
                onAddClick = { navController.navigate(Screen.AddWish.route) },
                onItemClick = { wishId ->
                    navController.navigate(Screen.EditWish.createRoute(wishId))
                },
                onToggleReceived = { item ->
                    viewModel.toggleWishlistItemReceived(item)
                },
                onDeleteClick = { item ->
                    viewModel.deleteWishlistItem(item)
                }
            )
        }
        
        composable(Screen.AddWish.route) {
            val scope = rememberCoroutineScope()
            AddEditWishlistScreen(
                item = null,
                onSave = { item ->
                    viewModel.insertWishlistItem(item)
                    scope.launch {
                        delay(300)
                        navController.popBackStack()
                    }
                },
                onCancel = { navController.popBackStack() }
            )
        }
        
        composable(Screen.EditWish.route) { backStackEntry ->
            val wishId = backStackEntry.arguments?.getString("wishId")?.toLongOrNull()
            var item by remember { mutableStateOf<com.gifttracker.apps.znwuk.data.model.WishlistItem?>(null) }
            
            LaunchedEffect(wishId) {
                if (wishId != null) {
                    item = viewModel.getWishlistItemById(wishId)
                }
            }
            
            val scope = rememberCoroutineScope()
            item?.let { loadedItem ->
                AddEditWishlistScreen(
                    item = loadedItem,
                    onSave = { updatedItem ->
                        viewModel.updateWishlistItem(updatedItem)
                        scope.launch {
                            kotlinx.coroutines.delay(100)
                            navController.popBackStack()
                        }
                    },
                    onCancel = { navController.popBackStack() }
                )
            } ?: run {
                Box(modifier = Modifier.fillMaxSize()) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

