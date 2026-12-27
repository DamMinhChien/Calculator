package com.damminhchien.calculator

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import com.damminhchien.calculator.update.AppActions
import com.damminhchien.calculator.update.ReleaseInfo
import com.damminhchien.calculator.update.UpdateChecker
import com.damminhchien.calculator.update.UpdateResult
import com.damminhchien.calculator.update.UpdateWorker
import com.damminhchien.calculator.update.WhatsNewStore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val device by lazy { AndroidDevice(this) }
    private val updateChecker by lazy { UpdateChecker(device.versionName) }
    private val whatsNewStore by lazy { WhatsNewStore(this) }

    /** Bản mới do lần tự kiểm tra tìm thấy, chờ người dùng xem. */
    private var availableUpdate by mutableStateOf<ReleaseInfo?>(null)

    /** Phiên bản cần báo "Có gì mới"; tính lại mỗi lần tạo Activity cho tới khi người dùng đóng bảng. */
    private var whatsNewVersion by mutableStateOf<String?>(null)

    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        val settings = store("settings")
        val calculator = store("calculator")
        whatsNewVersion = device.versionName.takeIf { whatsNewStore.shouldShow(it) }
        startUpdates(SettingsStore(settings).load(), firstOpen = savedInstanceState == null)
        setContent { App(settings, calculator, device, actions = appActions()) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (isFromNotification(intent)) checkUpdate()
    }

    private fun appActions() = AppActions(
        openUrl = ::openUrl,
        checkUpdate = { updateChecker.check() },
        availableUpdate = availableUpdate,
        onDismissUpdate = { availableUpdate = null },
        whatsNewVersion = whatsNewVersion,
        onDismissWhatsNew = {
            whatsNewVersion?.let(whatsNewStore::markSeen)
            whatsNewVersion = null
        },
        onNotifyUpdateChange = { on ->
            if (on) askNotificationPermission()
            syncWorker(on)
        },
    )

    /** Khôi phục lịch kiểm tra ngầm; hỏi GitHub khi vừa mở app (xoay màn hình thì không) hoặc khi mở từ thông báo. */
    private fun startUpdates(settings: AppSettings, firstOpen: Boolean) {
        syncWorker(settings.notifyUpdate)
        if (firstOpen && (settings.autoCheckUpdate || isFromNotification(intent))) checkUpdate()
    }

    private fun isFromNotification(intent: Intent?) = intent?.getBooleanExtra(EXTRA_CHECK_UPDATE, false) == true

    private fun checkUpdate() {
        lifecycleScope.launch {
            val result = updateChecker.check()
            if (result is UpdateResult.Available) availableUpdate = result.release
        }
    }

    private fun syncWorker(on: Boolean) {
        if (on) UpdateWorker.schedule(applicationContext) else UpdateWorker.cancel(applicationContext)
    }

    /** Android 13 trở lên mới cần xin quyền hiện thông báo. */
    private fun askNotificationPermission() {
        val needed = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        if (needed) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
        } catch (e: ActivityNotFoundException) {
            Log.w(TAG, "Không có ứng dụng mở được liên kết", e)
        }
    }

    private fun store(name: String) = PreferencesStore(getSharedPreferences(name, Context.MODE_PRIVATE))

    companion object {
        private const val TAG = "MainActivity"

        /** Thông báo "có bản mới" được chạm: app kiểm tra ngay và mở hộp thoại cập nhật. */
        const val EXTRA_CHECK_UPDATE = "com.damminhchien.calculator.extra.CHECK_UPDATE"
    }
}
