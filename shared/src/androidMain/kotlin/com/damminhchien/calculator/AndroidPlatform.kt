package com.damminhchien.calculator

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.SharedPreferences
import android.view.HapticFeedbackConstants
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable

@Composable
internal actual fun SystemBackHandler(enabled: Boolean, onBack: () -> Unit) = BackHandler(enabled, onBack)

class PreferencesStore(private val prefs: SharedPreferences) : KeyValueStore {
    override fun string(key: String) = read(key) { prefs.getString(key, null) }

    override fun int(key: String) = read(key) { prefs.getInt(key, 0) }

    override fun long(key: String) = read(key) { prefs.getLong(key, 0L) }

    override fun boolean(key: String) = read(key) { prefs.getBoolean(key, false) }

    override fun put(values: Map<String, Any?>) {
        val editor = prefs.edit()
        values.forEach { (key, value) ->
            when (value) {
                null -> editor.remove(key)
                is String -> editor.putString(key, value)
                is Int -> editor.putInt(key, value)
                is Long -> editor.putLong(key, value)
                is Boolean -> editor.putBoolean(key, value)
                else -> error("Unsupported value for $key")
            }
        }
        editor.apply()
    }

    // SharedPreferences ném ClassCastException khi kiểu đã lưu khác kiểu đọc.
    private fun <T> read(key: String, get: () -> T): T? =
        if (prefs.contains(key)) runCatching(get).getOrNull() else null
}

class AndroidDevice(private val activity: Activity) : Device {
    private val clipboard = activity.getSystemService(ClipboardManager::class.java)

    override val versionName: String =
        activity.packageManager.getPackageInfo(activity.packageName, 0).versionName.orEmpty()

    override fun tap() {
        activity.window.decorView.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
    }

    override fun copy(text: String) = clipboard.setPrimaryClip(ClipData.newPlainText("result", text))

    override fun paste() = clipboard.primaryClip?.getItemAt(0)?.text?.toString()

    override fun keepScreenOn(on: Boolean) {
        val flag = WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        if (on) activity.window.addFlags(flag) else activity.window.clearFlags(flag)
    }
}
