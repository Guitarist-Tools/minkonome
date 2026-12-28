package com.mgechev.minkonome.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.View
import android.widget.RemoteViews
import com.mgechev.minkonome.MainActivity
import com.mgechev.minkonome.R
import com.mgechev.minkonome.state.PersistenceStore

object MinkonomeWidgetUpdater {
    fun requestUpdate(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val providers = listOf(
            QuickStartWidgetProvider::class.java,
            WeeklyPracticeWidgetProvider::class.java,
            PresetsWidgetProvider::class.java,
        )
        providers.forEach { providerClass ->
            val ids = manager.getAppWidgetIds(ComponentName(context, providerClass))
            if (ids.isNotEmpty()) {
                val intent = Intent(context, providerClass).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(intent)
            }
        }
    }

    internal fun deepLinkIntent(context: Context, url: String, requestCode: Int): PendingIntent {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url), context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}

class QuickStartWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val state = PersistenceStore(context).load()
        val launchIntent = MinkonomeWidgetUpdater.deepLinkIntent(context, "minkonome://start", 101)
        appWidgetIds.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_quick_start).apply {
                setTextViewText(R.id.widget_bpm_value, "${state.bpm}")
                setOnClickPendingIntent(R.id.widget_root, launchIntent)
                setOnClickPendingIntent(R.id.widget_practice_button, launchIntent)
            }
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }
}

class WeeklyPracticeWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val state = PersistenceStore(context).load()
        val minutes = state.stats.weeklyMinutes()
        val days = state.stats.weeklySummaries()
        val dayText = days.joinToString("  ") { day ->
            val mark = if (day.hasPracticed) "●" else "○"
            "${day.shortName} $mark"
        }
        val launchIntent = MinkonomeWidgetUpdater.deepLinkIntent(context, "minkonome://start", 102)
        appWidgetIds.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_weekly_practice).apply {
                setTextViewText(R.id.widget_weekly_minutes, "$minutes")
                setTextViewText(R.id.widget_weekly_days, dayText)
                setOnClickPendingIntent(R.id.widget_root, launchIntent)
            }
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }
}

class PresetsWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val state = PersistenceStore(context).load()
        val first = state.presets.getOrNull(0)
        val second = state.presets.getOrNull(1)

        appWidgetIds.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_presets)
            bindPresetRow(
                context = context,
                views = views,
                rowId = R.id.widget_preset_row_1,
                titleId = R.id.widget_preset_title_1,
                metaId = R.id.widget_preset_meta_1,
                preset = first,
                requestCode = 201,
            )
            bindPresetRow(
                context = context,
                views = views,
                rowId = R.id.widget_preset_row_2,
                titleId = R.id.widget_preset_title_2,
                metaId = R.id.widget_preset_meta_2,
                preset = second,
                requestCode = 202,
            )
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }

    private fun bindPresetRow(
        context: Context,
        views: RemoteViews,
        rowId: Int,
        titleId: Int,
        metaId: Int,
        preset: com.mgechev.minkonome.model.MetronomePreset?,
        requestCode: Int,
    ) {
        if (preset == null) {
            views.setViewVisibility(rowId, View.GONE)
            return
        }
        views.setViewVisibility(rowId, View.VISIBLE)
        views.setTextViewText(titleId, preset.name)
        views.setTextViewText(metaId, "${preset.bpm} bpm · ${preset.timeSignature.displayLabel}")
        views.setOnClickPendingIntent(
            rowId,
            MinkonomeWidgetUpdater.deepLinkIntent(
                context = context,
                url = "minkonome://preset/${preset.id}",
                requestCode = requestCode,
            ),
        )
    }
}
