package uk.newbroman.diarhebion

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat

class MainActivity : ComponentActivity(), Phone {
    val model: AppModel by viewModels()
    private val support by lazy { Support(this, fromPlay) { model.support = it } }
    private val askMicrophone = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (it) model.record() else model.say("noMic")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Android 15 and later always draw behind the system bars; do the same on older versions
        if (Build.VERSION.SDK_INT < 35) WindowCompat.setDecorFitsSystemWindows(window, false)
        lightBars()
        if (savedInstanceState == null) { OldPage.move(this, model::moved); proverbFrom(intent) }
        model.reload()
        setContent { App(model, this) }
    }

    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); proverbFrom(intent) }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        lightBars(); model.reload()
        ProverbWidget.refresh(this)
    }

    /** The widget opens the app at its proverb. */
    private fun proverbFrom(intent: Intent?) {
        val i = intent?.getIntExtra(PROVERB, -1) ?: -1
        if (i >= 0) { model.open(i); intent?.removeExtra(PROVERB) }
    }

    private fun lightBars() {
        val light = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK != Configuration.UI_MODE_NIGHT_YES
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = light
            isAppearanceLightNavigationBars = light
        }
    }

    override fun onStop() { super.onStop(); if (!isChangingConfigurations) model.quiet() }
    override fun onDestroy() { support.close(); super.onDestroy() }

    override val version = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"

    override val fromPlay by lazy {
        try {
            val installer = if (Build.VERSION.SDK_INT >= 30) packageManager.getInstallSourceInfo(packageName).installingPackageName
            else @Suppress("DEPRECATION") packageManager.getInstallerPackageName(packageName)
            installer == "com.android.vending"
        } catch (e: Exception) { false }
    }

    override fun record() {
        val may = ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (may) model.record() else { model.quiet(); askMicrophone.launch(Manifest.permission.RECORD_AUDIO) }
    }

    override fun openStorePage() {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")).setPackage("com.android.vending"))
        } catch (e: Exception) { model.say("noPlay") }
    }

    override fun refreshSupport() = support.refresh()
    override fun buy(id: String) = support.buy(id)

    private val widgets get() = getSystemService(AppWidgetManager::class.java)
    override val canAddWidget get() = widgets?.isRequestPinAppWidgetSupported == true
    override fun addWidget() { widgets?.requestPinAppWidget(ComponentName(this, ProverbWidget::class.java), null, null) }

    companion object { const val PROVERB = "proverb" }
}

/** What the screens ask of the phone. */
interface Phone {
    val version: String
    val fromPlay: Boolean
    val canAddWidget: Boolean
    fun record()
    fun openStorePage()
    fun refreshSupport()
    fun buy(id: String)
    fun addWidget()
}
