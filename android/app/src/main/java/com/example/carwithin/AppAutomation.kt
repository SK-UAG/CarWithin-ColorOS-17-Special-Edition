package com.example.carwithin

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import android.os.Build
import androidx.core.app.NotificationManagerCompat

/**
 * 让系统（流体云 / 小布建议 / 小布指令 / 桌面快捷方式）能直接驱动这个 App。
 *
 * OPPO 的「流体云」从 ColorOS 16 起接入原生 Android 16 Live Updates：
 * 应用按 Google 实时活动规范发 ongoing 通知（ProgressStyle + requestPromotedOngoing），
 * 系统会把它显示成流体云。这里就按这条公开路径实现，不依赖 OPPO 私有 SDK。
 *
 * 「小布建议」本身需要 OPPO 企业的意图框架接入（需认证与云端配置），第三方无法自接；
 * 因此我们提供等价能力：蓝牙连上车机时自己发一条建议通知 + 动态快捷方式，
 * 小布指令 / Tasker 等自动化工具可以通过这些 Intent 直接拉起投屏。
 */
object AppAutomation {
    const val EXTRA_AUTO = "com.xmz28.carwithin.extra.AUTO"
    const val AUTO_START = "start"
    const val AUTO_WIFI = "wifi"

    const val ACTION_START_PROJECTION = "com.xmz28.carwithin.action.START_PROJECTION"
    const val ACTION_CONNECT_WIFI = "com.xmz28.carwithin.action.CONNECT_WIFI"

    private const val SUGGEST_CHANNEL = "suggest"

    /** 桌面长按 / 小布指令可见的两个动作。 */
    fun installShortcuts(context: Context) {
        val manager = context.getSystemService(ShortcutManager::class.java) ?: return
        if (!manager.isRequestPinShortcutSupported && manager.dynamicShortcuts.isEmpty()) {
            // 大多数 ROM 都支持动态快捷方式；不支持时静默跳过。
        }
        runCatching {
            val start = ShortcutInfo.Builder(context, "start_projection")
                .setShortLabel("启动投屏")
                .setLongLabel("启动本机 CarLife 并投送仪表")
                .setIcon(Icon.createWithResource(context, R.drawable.ic_dock_cast))
                .setIntent(openIntent(context, AUTO_START))
                .build()
            val wifi = ShortcutInfo.Builder(context, "connect_wifi")
                .setShortLabel("连车机 Wi-Fi")
                .setLongLabel("连接已记住的车机热点")
                .setIcon(Icon.createWithResource(context, R.drawable.ic_wifi))
                .setIntent(openIntent(context, AUTO_WIFI))
                .build()
            manager.dynamicShortcuts = listOf(start, wifi)
        }
    }

    private fun openIntent(context: Context, auto: String): Intent =
        Intent(context, MainActivity::class.java)
            .setAction(Intent.ACTION_VIEW)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra(EXTRA_AUTO, auto)

    /** 蓝牙连上车机时给一条「打开投屏」的建议通知。 */
    @android.annotation.SuppressLint("MissingPermission")
    fun suggestForDevice(context: Context, deviceName: String?) {
        val name = deviceName.orEmpty()
        val looksLikeBike = listOf("CFMOTO", "春风", "车机", "MOTO", "仪表")
            .any { name.contains(it, ignoreCase = true) }
        if (!looksLikeBike) return

        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(SUGGEST_CHANNEL, "车机连接建议", NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "检测到车机蓝牙时提示打开投屏"
            setSound(null, null)
        }
        manager.createNotificationChannel(channel)

        val open = PendingIntent.getActivity(
            context,
            10,
            openIntent(context, AUTO_START),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notification = Notification.Builder(context, SUGGEST_CHANNEL)
            .setSmallIcon(R.drawable.ic_dock_cast)
            .setContentTitle("车机已连接")
            .setContentText("点这里打开 CarWithin，启动本机 CarLife 投屏")
            .setContentIntent(open)
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_RECOMMENDATION)
            .addAction(Notification.Action.Builder(null, "打开投屏", open).build())
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(11, notification) }
    }
}

/** 接收车机蓝牙连接事件，弹一条自己的「小布建议」等价提示。 */
class CarLinkReceiver : BroadcastReceiver() {
    @android.annotation.SuppressLint("MissingPermission")
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != BluetoothDevice.ACTION_ACL_CONNECTED) return
        val device = if (Build.VERSION.SDK_INT >= 33) {
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
        }
        val name = runCatching { device?.name }.getOrNull()
        AppAutomation.suggestForDevice(context, name)
    }
}
