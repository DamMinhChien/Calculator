package com.damminhchien.calculator

import androidx.compose.runtime.Composable
import androidx.compose.ui.window.ComposeUIViewController
import com.damminhchien.calculator.update.AppActions
import platform.Foundation.NSBundle
import platform.Foundation.NSURL
import platform.Foundation.NSUserDefaults
import platform.UIKit.UIApplication
import platform.UIKit.UIImpactFeedbackGenerator
import platform.UIKit.UIImpactFeedbackStyle
import platform.UIKit.UIPasteboard

@Composable
internal actual fun SystemBackHandler(enabled: Boolean, onBack: () -> Unit) = Unit

/** Khóa có tiền tố để cài đặt và bộ nhớ máy tính không đè nhau trong cùng NSUserDefaults. */
private class DefaultsStore(private val prefix: String) : KeyValueStore {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun string(key: String) = defaults.objectForKey(prefix + key) as? String

    override fun int(key: String) = long(key)?.toInt()

    // Long lưu dạng chuỗi để giữ đủ 64 bit.
    override fun long(key: String) = string(key)?.toLongOrNull()

    override fun boolean(key: String) = string(key)?.toBooleanStrictOrNull()

    override fun put(values: Map<String, Any?>) = values.forEach { (key, value) ->
        if (value == null) {
            defaults.removeObjectForKey(prefix + key)
        } else {
            defaults.setObject(value.toString(), forKey = prefix + key)
        }
    }
}

private class IosDevice : Device {
    private val feedback = UIImpactFeedbackGenerator(UIImpactFeedbackStyle.UIImpactFeedbackStyleLight)

    override val versionName = NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: ""

    override fun tap() = feedback.impactOccurred()

    override fun copy(text: String) {
        UIPasteboard.generalPasteboard.string = text
    }

    override fun paste() = UIPasteboard.generalPasteboard.string

    override fun keepScreenOn(on: Boolean) {
        UIApplication.sharedApplication.idleTimerDisabled = on
    }
}

private fun openUrl(url: String) {
    NSURL.URLWithString(url)?.let { UIApplication.sharedApplication.openURL(it, emptyMap<Any?, Any>(), null) }
}

@Suppress("FunctionName", "unused") // Swift gọi MainViewControllerKt.MainViewController().
fun MainViewController() = ComposeUIViewController {
    App(DefaultsStore("settings."), DefaultsStore("calculator."), IosDevice(), actions = AppActions(openUrl = ::openUrl))
}
