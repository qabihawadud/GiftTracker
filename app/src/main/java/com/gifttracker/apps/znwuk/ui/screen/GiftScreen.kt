package com.gifttracker.apps.znwuk.ui.screen

import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.gifttracker.apps.znwuk.data.preferences.PreferencesManager

@Composable
fun GiftScreen(
    contentAddress: String,
    modifier: Modifier = Modifier
) {
    val isLoading = remember { mutableStateOf(true) }
    val isFirstLoad = remember { mutableStateOf(true) }
    val contentState = remember { mutableStateOf<WebView?>(null) }
    
    BackHandler(enabled = true) {
        contentState.value?.let { browser ->
            if (browser.canGoBack()) {
                browser.goBack()
            }
        }
    }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setBackgroundColor(android.graphics.Color.BLACK)
                    
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        loadWithOverviewMode = true
                        useWideViewPort = true
                        builtInZoomControls = false
                        displayZoomControls = false
                        setSupportZoom(true)
                        cacheMode = WebSettings.LOAD_DEFAULT
                        mediaPlaybackRequiresUserGesture = false
                    }
                    
                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView?, path: String?, favicon: android.graphics.Bitmap?) {
                            super.onPageStarted(view, path, favicon)
                            if (isFirstLoad.value) {
                                isLoading.value = true
                            }
                        }
                        
                        override fun onPageFinished(view: WebView?, address: String?) {
                            super.onPageFinished(view, address)
                            if (isFirstLoad.value) {
                                isLoading.value = false
                                isFirstLoad.value = false
                            }
                        }
                    }
                    
                    webChromeClient = WebChromeClient()
                    
                    contentState.value = this
                    loadUrl(contentAddress)
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { view ->
                val currentLocation = view.url ?: ""
                if (currentLocation != contentAddress && !isFirstLoad.value) {
                    view.loadUrl(contentAddress)
                }
            }
        )
        
        if (isLoading.value) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 4.dp
                )
            }
        }
    }
    
    DisposableEffect(Unit) {
        onDispose {
            contentState.value?.destroy()
            contentState.value = null
        }
    }
}

