package com.example.fransizcagunluk

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import org.json.JSONArray
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class Word(
    val fr: String,
    val tr: String,
    val example: String,
    val translation: String,
    val level: String,
    val type: String
)

class FrenchWordWidget : AppWidgetProvider() {

    companion object {
        const val ACTION_PREV = "com.example.fransizcagunluk.ACTION_PREV"
        const val ACTION_NEXT = "com.example.fransizcagunluk.ACTION_NEXT"
        const val ACTION_TODAY = "com.example.fransizcagunluk.ACTION_TODAY"
        private const val PREFS_NAME = "french_widget_prefs"
        private const val KEY_OFFSET = "word_offset"
        private val TURKISH = Locale("tr", "TR")

        @Volatile
        private var cachedWords: List<Word>? = null

        fun loadWords(context: Context): List<Word> {
            cachedWords?.let { return it }
            return try {
                val json = context.assets.open("words.json")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                val array = JSONArray(json)
                val list = (0 until array.length()).map { i ->
                    val item = array.getJSONObject(i)
                    Word(
                        fr = item.getString("fr"),
                        tr = item.getString("tr"),
                        example = item.getString("example"),
                        translation = item.getString("translation"),
                        level = item.getString("level"),
                        type = item.getString("type")
                    )
                }
                cachedWords = list
                list
            } catch (_: Exception) {
                emptyList()
            }
        }

        fun getOffset(context: Context): Int =
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt(KEY_OFFSET, 0)

        fun setOffset(context: Context, value: Int) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_OFFSET, value)
                .apply()
        }

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, FrenchWordWidget::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                val provider = FrenchWordWidget()
                provider.onUpdate(context, manager, ids)
            }
        }
    }

    private fun daysSinceStart(): Int {
        val start = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2026, 11, 20, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val localNow = Calendar.getInstance()
        val todayUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(
                localNow.get(Calendar.YEAR),
                localNow.get(Calendar.MONTH),
                localNow.get(Calendar.DAY_OF_MONTH),
                0,
                0,
                0
            )
            set(Calendar.MILLISECOND, 0)
        }
        val diff = ((todayUtc.timeInMillis - start.timeInMillis) / 86_400_000L).toInt()
        return if (diff < 0) 0 else diff
    }

    private fun safeIndex(size: Int, offset: Int): Int {
        if (size <= 0) return 0
        val raw = (daysSinceStart() + offset) % size
        return if (raw < 0) raw + size else raw
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_PREV -> {
                setOffset(context, getOffset(context) - 1)
                updateAllWidgets(context)
            }
            ACTION_NEXT -> {
                setOffset(context, getOffset(context) + 1)
                updateAllWidgets(context)
            }
            ACTION_TODAY -> {
                setOffset(context, 0)
                updateAllWidgets(context)
            }
        }
    }

    private fun actionPendingIntent(context: Context, action: String, reqCode: Int): PendingIntent {
        val intent = Intent(context, FrenchWordWidget::class.java).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val words = loadWords(context)
        if (words.isEmpty()) return
        val index = safeIndex(words.size, getOffset(context))
        val word = words[index]

        ids.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.french_word_widget)
            views.setTextViewText(R.id.word, word.fr)
            views.setTextViewText(R.id.meaning, word.tr)
            views.setTextViewText(R.id.example, word.example)
            views.setTextViewText(R.id.translation, word.translation)
            views.setTextViewText(R.id.level, "${word.level} · ${word.type.uppercase(TURKISH)}")
            views.setTextViewText(R.id.counter, "${index + 1} / ${words.size}")
            views.setOnClickPendingIntent(R.id.btn_prev, actionPendingIntent(context, ACTION_PREV, 101))
            views.setOnClickPendingIntent(R.id.btn_today, actionPendingIntent(context, ACTION_TODAY, 102))
            views.setOnClickPendingIntent(R.id.btn_next, actionPendingIntent(context, ACTION_NEXT, 103))
            val openIntent = Intent(context, MainActivity::class.java)
            val openPending = PendingIntent.getActivity(
                context,
                200,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, openPending)
            manager.updateAppWidget(id, views)
        }
    }
}
