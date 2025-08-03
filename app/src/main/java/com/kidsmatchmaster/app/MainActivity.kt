package com.kidsmatchmaster.app

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.kidsmatchmaster.app.ui.theme.KidsMatchMasterTheme

class MainActivity : ComponentActivity() {

    private var interstitialAd: InterstitialAd? = null
    private lateinit var webView: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize Mobile Ads with child-directed settings for COPPA compliance
        val requestConfiguration = RequestConfiguration.Builder()
            .setTagForChildDirectedTreatment(RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_TRUE)
            .build()
        MobileAds.setRequestConfiguration(requestConfiguration)
        MobileAds.initialize(this) {}

        loadInterstitialAd()

        setContent {
            KidsMatchMasterTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = { BannerAdView() }
                ) { innerPadding ->
                    WebViewContent(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        onWebViewReady = { webView = it }
                    )
                }
            }
        }
    }

    private fun loadInterstitialAd() {
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(
            this,
            "ca-app-pub-2423921274987032/3365191984", // Your interstitial ad unit ID
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                }
            }
        )
    }

    private fun showAdThenReload() {
        interstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                loadInterstitialAd()  // Load new ad for next time
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                loadInterstitialAd()
            }
        }

        interstitialAd?.show(this)
        interstitialAd = null
    }

    inner class AndroidBridge {
        @JavascriptInterface
        fun onLevelComplete() {
            runOnUiThread {
                showAdThenReload()
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    @Composable
    fun WebViewContent(modifier: Modifier, onWebViewReady: (WebView) -> Unit) {
        AndroidView(
            modifier = modifier,
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    webViewClient = WebViewClient()
                    webChromeClient = WebChromeClient()
                    addJavascriptInterface(AndroidBridge(), "AndroidInterface")
                    loadUrl("https://kids-match-master-mojisolaolawepo.replit.app/")
                    onWebViewReady(this)
                }
            }
        )
    }

    @Composable
    fun BannerAdView() {
        val adRequest = AdRequest.Builder()
            .build()
        AndroidView(
            factory = { context ->
                AdView(context).apply {
                    setAdSize(AdSize.BANNER)
                    adUnitId = "ca-app-pub-2423921274987032/3026566043" // Banner ad unit ID
                    loadAd(adRequest)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        )
    }
}
