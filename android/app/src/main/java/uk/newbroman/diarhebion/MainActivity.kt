package uk.newbroman.diarhebion

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.webkit.WebViewAssetLoader

/** Shows the page in assets/diarhebion.html. The page gets the app's own files and nothing else. */
class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    private val support by lazy {
        Support(this, installedFromPlay()) { state ->
            webView.evaluateJavascript("window.__support && window.__support($state)", null)
        }
    }

    private val assetLoader by lazy {
        WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Android 15 and later always draw behind the system bars; do the same on older versions
        if (Build.VERSION.SDK_INT < 35) WindowCompat.setDecorFitsSystemWindows(window, false)
        val lightBars = resources.getBoolean(R.bool.light_bars)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = lightBars
            isAppearanceLightNavigationBars = lightBars
        }

        val paper = ContextCompat.getColor(this, R.color.bg)
        webView = WebView(this).apply { setBackgroundColor(paper) }
        // The page stays clear of the bars and the camera cutout; only the background runs behind them
        val root = FrameLayout(this).apply {
            setBackgroundColor(paper)
            addView(webView, FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        }
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val safe = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom)
            WindowInsetsCompat.CONSUMED
        }
        setContentView(root)

        with(webView.settings) {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
            builtInZoomControls = true
            displayZoomControls = false
        }
        webView.addJavascriptInterface(AppBridge(), "AndroidApp")
        webView.addJavascriptInterface(SupportBridge(), "AndroidSupport")
        webView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                // The internet permission is there only for Google Play's payment library. The page gets its own files
                // and nothing else, so it still cannot use the internet.
                val own = assetLoader.shouldInterceptRequest(request.url)
                if (own != null || request.url.scheme !in listOf("http", "https")) return own
                return WebResourceResponse("text/plain", "utf-8", 403, "Blocked", emptyMap(), null)
            }

            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                if (request.url.host == "appassets.androidplatform.net") return false
                try { startActivity(Intent(Intent.ACTION_VIEW, request.url)) } catch (e: Exception) { /* no browser */ }
                return true
            }
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                webView.evaluateJavascript("!!(window.__back && window.__back())") { if (it != "true") finish() }
            }
        })

        webView.loadUrl("https://appassets.androidplatform.net/assets/diarhebion.html")
    }

    override fun onDestroy() {
        support.close()
        webView.destroy()
        super.onDestroy()
    }

    private fun installedFromPlay(): Boolean = try {
        val installer = if (Build.VERSION.SDK_INT >= 30) {
            packageManager.getInstallSourceInfo(packageName).installingPackageName
        } else {
            @Suppress("DEPRECATION") packageManager.getInstallerPackageName(packageName)
        }
        installer == "com.android.vending"
    } catch (e: Exception) { false }

    inner class AppBridge {
        @JavascriptInterface
        fun version(): String = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"

        @JavascriptInterface
        fun fromPlay(): Boolean = installedFromPlay()

        @JavascriptInterface
        fun toast(text: String) {
            runOnUiThread { Toast.makeText(this@MainActivity, text, Toast.LENGTH_LONG).show() }
        }

        @JavascriptInterface
        fun openStorePage(ifItFails: String) {
            runOnUiThread {
                try {
                    startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName"))
                            .setPackage("com.android.vending")
                    )
                } catch (e: Exception) {
                    Toast.makeText(this@MainActivity, ifItFails, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    inner class SupportBridge {
        @JavascriptInterface
        fun refresh() { runOnUiThread { support.refresh() } }

        @JavascriptInterface
        fun buy(id: String) { runOnUiThread { support.buy(id) } }
    }
}
