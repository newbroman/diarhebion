package uk.newbroman.diarhebion

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.time.LocalDate

/** The proverb of the day on the home screen. Android asks for it again every few hours, so it is never far behind midnight. */
class ProverbWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val proverbs = Texts.proverbs(context)
        val texts = Texts.load(context, Texts.language(context))
        val i = proverbOfDay(LocalDate.now().toEpochDay(), proverbs.size)
        val views = RemoteViews(context.packageName, R.layout.widget).apply {
            setTextViewText(R.id.widget_cy, proverbs[i].cy)
            setTextViewText(R.id.widget_t, texts.quote(texts.meanings[i].t))
            val open = Intent(context, MainActivity::class.java).putExtra(MainActivity.PROVERB, i)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            setOnClickPendingIntent(
                R.id.widget, PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            )
        }
        manager.updateAppWidget(ids, views)
    }

    companion object {
        /** After a change of language. */
        fun refresh(context: Context) {
            val manager = context.getSystemService(AppWidgetManager::class.java) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(context, ProverbWidget::class.java))
            if (ids.isNotEmpty()) ProverbWidget().onUpdate(context, manager, ids)
        }
    }
}
