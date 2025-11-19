package com.gifttracker.apps.znwuk

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.appsflyer.AppsFlyerLib
import com.gifttracker.apps.znwuk.data.database.GiftDatabase
import com.gifttracker.apps.znwuk.data.preferences.PreferencesManager
import com.gifttracker.apps.znwuk.data.repository.GiftRepository
import com.gifttracker.apps.znwuk.service.ServerService
import com.gifttracker.apps.znwuk.ui.navigation.NavGraph
import com.gifttracker.apps.znwuk.ui.navigation.Screen
import com.gifttracker.apps.znwuk.ui.screen.AppTheme
import com.gifttracker.apps.znwuk.ui.screen.MainScreen
import com.gifttracker.apps.znwuk.ui.theme.GiftTrackerTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        initAppsFlyer()
        
        enableEdgeToEdge()
        
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        
        requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        
        hideSystemUI()
        
        val serverService = ServerService(this)
        val preferencesManager = PreferencesManager(this)
        
        setContent {
            val savedTheme = remember { preferencesManager.getTheme() }
            var currentTheme by remember { 
                mutableStateOf(
                    when (savedTheme) {
                        "LIGHT" -> AppTheme.LIGHT
                        "DARK" -> AppTheme.DARK
                        else -> AppTheme.SYSTEM
                    }
                )
            }
            
            GiftTrackerTheme(
                darkTheme = when (currentTheme) {
                    AppTheme.LIGHT -> false
                    AppTheme.DARK -> true
                    AppTheme.SYSTEM -> android.content.res.Resources.getSystem().configuration.uiMode and 
                                      android.content.res.Configuration.UI_MODE_NIGHT_MASK == 
                                      android.content.res.Configuration.UI_MODE_NIGHT_YES
                }
            ) {
                MainActivityContent(
                    serverService = serverService,
                    currentTheme = currentTheme,
                    onThemeChange = { newTheme ->
                        currentTheme = newTheme
                        preferencesManager.saveTheme(newTheme.name)
                    }
                )
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        hideSystemUI()
    }
    
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemUI()
        }
    }
    
    private fun hideSystemUI() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.let {
                it.hide(android.view.WindowInsets.Type.statusBars() or android.view.WindowInsets.Type.navigationBars())
                it.systemBarsBehavior = android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                android.view.View.SYSTEM_UI_FLAG_FULLSCREEN
                or android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            )
        }
    }
    
    private fun initAppsFlyer() {
        AppsFlyerLib.getInstance().init("DZSQPGrihBNaYm6RUFiMvV", null, this)
        AppsFlyerLib.getInstance().start(this)
    }
}

@Composable
fun MainActivityContent(
    serverService: ServerService,
    currentTheme: AppTheme,
    onThemeChange: (AppTheme) -> Unit
) {
    var isLoading by remember { mutableStateOf(true) }
    var shouldShowNavigation by remember { mutableStateOf(false) }
    val navController = rememberNavController()
    val context = navController.context
    val scope = rememberCoroutineScope()
    
    LaunchedEffect(Unit) {
        val savedLink = serverService.getSavedLink()
        if (serverService.hasToken() && savedLink != null) {
            isLoading = false
            val intent = Intent(
                context,
                com.gifttracker.apps.znwuk.ui.activity.GiftContentActivity::class.java
            ).apply {
                putExtra("content_address", savedLink)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            context.startActivity(intent)
            (context as? ComponentActivity)?.finish()
        } else {
            scope.launch {
                val response = serverService.fetchServerData()
                if (response != null) {
                    val intent = Intent(
                        context,
                        com.gifttracker.apps.znwuk.ui.activity.GiftContentActivity::class.java
                    ).apply {
                        putExtra("content_address", response.link)
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    context.startActivity(intent)
                    (context as? ComponentActivity)?.finish()
                } else {
                    shouldShowNavigation = true
                }
                isLoading = false
            }
        }
    }
    
    Box(modifier = Modifier.fillMaxSize()) {
        if (isLoading && !shouldShowNavigation) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.White)
            }
        } else {
            NavGraph(
                navController = navController,
                startDestination = Screen.Main.route,
                currentTheme = currentTheme,
                onThemeChange = onThemeChange
            )
        }
    }
}