package uk.newbroman.diarhebion

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Handler
import android.os.Looper
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONArray
import org.json.JSONTokener
import java.io.File

/**
 * Up to 1.1.1 the app was a web page, which kept the language and the place in Learn in the web view's own storage.
 * This fetches them once, after an update. The web view is given an empty page and cannot reach anything.
 */
object OldPage {
    @SuppressLint("SetJavaScriptEnabled")
    fun move(activity: Activity, found: (lang: String?, at: Int?) -> Unit) {
        val store = activity.store
        if (store.getBoolean("moved", false)) return
        val done = { store.edit().putBoolean("moved", true).apply() }
        if (!File(activity.dataDir, "app_webview").exists()) return done()
        try {
            val web = WebView(activity)
            web.settings.javaScriptEnabled = true
            web.settings.domStorageEnabled = true
            web.webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest) =
                    WebResourceResponse("text/html", "utf-8", "<!DOCTYPE html><title>-</title>".byteInputStream())

                // Without this, Android closes the whole app when the web view's own process ends
                override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean { done(); return true }

                override fun onPageFinished(view: WebView, url: String) {
                    view.evaluateJavascript("JSON.stringify([localStorage.getItem('lang'),localStorage.getItem('at')])") {
                        try {
                            val kept = JSONArray(JSONTokener(it).nextValue() as String)
                            found(kept.optString(0).takeIf { l -> l in Texts.NAMES }, kept.optString(1).toIntOrNull())
                        } catch (e: Exception) { /* nothing was kept */ }
                        done()
                        WebStorage.getInstance().deleteAllData()
                        Handler(Looper.getMainLooper()).post(view::destroy)
                    }
                }
            }
            web.loadUrl("https://appassets.androidplatform.net/assets/diarhebion.html")
        } catch (e: Exception) { done() } // no web view on this phone
    }
}
