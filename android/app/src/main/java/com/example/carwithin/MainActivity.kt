package com.example.carwithin

import android.Manifest
import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import com.itos.coui.switch.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import androidx.core.view.WindowCompat
import com.itos.coui.menu.rememberCouiWindowBackdrop
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.menu.ProvideCouiMenuBackdrop
import com.itos.coui.theme.CouiTheme
import com.example.carwithin.ui.design.Accent
import com.example.carwithin.ui.design.CouiCard
import com.example.carwithin.ui.design.CouiDialog
import com.example.carwithin.ui.design.CouiPrimaryButton
import com.example.carwithin.ui.design.CouiSecondaryButton
import com.example.carwithin.ui.design.CouiTag
import com.example.carwithin.ui.design.CouiToggle
import com.example.carwithin.ui.design.DividerRow
import com.example.carwithin.ui.design.FloatingDock
import com.example.carwithin.ui.design.Footnote
import com.example.carwithin.ui.design.GroupCard
import com.example.carwithin.ui.design.IconTile
import com.example.carwithin.ui.design.PageHeader
import com.example.carwithin.ui.design.rememberConfirmHaptic
import com.example.carwithin.ui.design.rememberTapHaptic
import com.example.carwithin.ui.design.Radii
import com.example.carwithin.ui.design.SettingRow
import com.example.carwithin.ui.design.StatusDot
import com.example.carwithin.ui.design.defaultDockItems
import com.example.carwithin.ui.theme.CarWithin
import com.example.carwithin.ui.theme.CarWithinTheme
import com.example.carwithin.ui.theme.CouiBlue
import com.example.carwithin.ui.theme.CouiGreen
import com.example.carwithin.ui.theme.CouiOrange
import java.io.File

class MainActivity : ComponentActivity() {
    private var projection by mutableStateOf<ProjectionService?>(null)
    private var bound = false
    private var resumed by mutableStateOf(false)
    private var updateChecking by mutableStateOf(false)
    private var updateInfo by mutableStateOf<AppUpdater.Info?>(null)
    private var updateStatus by mutableStateOf<String?>(null)
    private var updateProgress by mutableStateOf(-1)
    /** null = 跟随系统；true/false = 用户手动指定。 */
    private var darkMode by mutableStateOf<Boolean?>(null)
    /** 由快捷方式 / 通知 / 自动化拉起时要执行的动作。 */
    private var pendingAuto by mutableStateOf<String?>(null)
    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName, binder: IBinder) {
            projection = (binder as ProjectionService.LocalBinder).service
        }

        override fun onServiceDisconnected(name: ComponentName) {
            projection = null
        }
    }
    private val scanWifiCode = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val text = result.data?.getStringExtra(ScanActivity.EXTRA_TEXT)
        if (result.resultCode == RESULT_OK && !text.isNullOrBlank()) {
            val wifi = CfmotoQr.parse(text)
            if (wifi == null) {
                projection?.record("二维码里没有可用的 ssid/pwd，请对准仪表屏幕上的连接二维码")
            } else {
                projection?.rememberCfmotoWifi(wifi.ssid, wifi.password)
            }
        }
    }
    private val wifiPermissionForConnect = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        if (hasWifiPermission()) projection?.connectSavedCfmoto()
        else projection?.record("请授予附近 Wi-Fi 设备权限，然后再点「连接车机 Wi-Fi」")
    }
    private val bluetoothPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        projection?.setHandlebar(granted)
        if (!granted) projection?.record("未授予蓝牙权限，车把按键无法接收仪表按键")
    }
    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* 流体云 / 建议通知需要它 */ }
    private val permissions = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        if (hasWifiPermission()) projection?.scan()
        else projection?.record("请授予附近 Wi-Fi 设备或精确位置权限，然后重新扫描")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val uiPrefs = getSharedPreferences("ui", MODE_PRIVATE)
        darkMode = if (uiPrefs.contains("dark")) uiPrefs.getBoolean("dark", false) else null
        pendingAuto = intent?.getStringExtra(AppAutomation.EXTRA_AUTO)
        AppAutomation.installShortcuts(this)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        bound = bindService(Intent(this, ProjectionService::class.java), connection, Context.BIND_AUTO_CREATE)
        setContent {
            val dark = darkMode ?: isSystemInDarkTheme()
            CarWithinTheme(darkTheme = dark) {
                CouiTheme(darkTheme = dark) {
                    Interface(
                        dark = dark,
                        onDarkChange = { value ->
                            darkMode = value
                            getSharedPreferences("ui", MODE_PRIVATE).edit().putBoolean("dark", value).apply()
                        },
                    )
                }
            }
        }
        // 进首页时静默查一次，24 小时内不重复打扰。
        checkUpdate(true)
    }

    /** 从 Gitee 仓库取 update.json；automatic 时按 24 小时节流。 */
    private fun checkUpdate(automatic: Boolean = false) {
        if (updateChecking) return
        val prefs = getSharedPreferences("update", MODE_PRIVATE)
        if (automatic && System.currentTimeMillis() - prefs.getLong("checked_at", 0L) < 24 * 3600 * 1000L) return
        updateChecking = true
        updateProgress = -1
        updateStatus = if (automatic) null else "正在检查更新…"
        Thread {
            runCatching { AppUpdater.check() }
                .onSuccess { info ->
                    prefs.edit().putLong("checked_at", System.currentTimeMillis()).apply()
                    runOnUiThread {
                        updateChecking = false
                        if (info.versionCode > BuildConfig.VERSION_CODE) {
                            updateInfo = info
                            updateStatus = "发现新版本 " + info.versionName + "（" + info.channel + "）"
                        } else {
                            updateInfo = null
                            updateStatus = "已是最新版本 " + AppUpdater.current()
                        }
                    }
                }
                .onFailure { error ->
                    runOnUiThread {
                        updateChecking = false
                        updateStatus = "检查更新失败：" + (error.message ?: error.javaClass.simpleName)
                    }
                }
        }.start()
    }

    private fun downloadUpdate(info: AppUpdater.Info) {
        if (updateProgress in 0..99) return
        updateProgress = 0
        updateStatus = "正在下载 " + info.versionName + "…"
        Thread {
            runCatching {
                AppUpdater.download(this, info) { percent -> runOnUiThread { updateProgress = percent } }
            }
                .onSuccess { file ->
                    runOnUiThread {
                        updateProgress = 100
                        updateStatus = "下载完成，正在打开安装器"
                        runCatching { AppUpdater.install(this, file) }
                            .onFailure { error -> updateStatus = error.message }
                    }
                }
                .onFailure { error ->
                    runOnUiThread {
                        updateProgress = -1
                        updateStatus = "下载失败：" + (error.message ?: error.javaClass.simpleName)
                    }
                }
        }.start()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingAuto = intent.getStringExtra(AppAutomation.EXTRA_AUTO)
    }

    override fun onResume() {
        super.onResume()
        resumed = true
    }

    override fun onPause() {
        resumed = false
        super.onPause()
    }

    /** 底部悬浮底栏的四个根页面。 */
    private enum class Tab { HOME, OUTPUT, SETTINGS, ABOUT }

    /** 从根页面压栈进来的详情页。 */
    private enum class Page { DIAGNOSTICS, FULLSCREEN }

    @Composable
    private fun Interface(dark: Boolean, onDarkChange: (Boolean) -> Unit) {
        var tab by rememberSaveable { mutableStateOf(Tab.HOME) }
        var page by rememberSaveable { mutableStateOf<Page?>(null) }
        var result by remember { mutableStateOf<Detail?>(null) }
        var confirmClearLogs by remember { mutableStateOf(false) }
        // 进全屏投屏页自动转横屏，退出来再放开给系统。
        LaunchedEffect(page) {
            requestedOrientation = if (page == Page.FULLSCREEN)
                android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            else android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
        val service = projection
        val state = service?.state?.collectAsState()?.value ?: ProjectionState()
        val idle = service != null && !state.carLifeRunning && !state.outputRunning && !state.connecting

        // 快捷方式 / 通知 / 自动化（小布指令、Tasker）拉起的自动动作
        LaunchedEffect(service, pendingAuto) {
            val action = pendingAuto ?: return@LaunchedEffect
            if (service == null) return@LaunchedEffect
            pendingAuto = null
            when (action) {
                AppAutomation.AUTO_START -> startStopCarLife(service, state)
                AppAutomation.AUTO_WIFI -> connectCarWifi(service, state)
            }
        }

        BackHandler(enabled = page != null || tab != Tab.HOME) {
            if (page != null) page = null else tab = Tab.HOME
        }

        if (page == Page.FULLSCREEN && service != null) {
            FullScreenStage(state, service, dark) { page = null }
            return
        }

        ProvideCouiMenuBackdrop(isolateContent = false) { backdropModifier ->
            // backdrop 只录「正文」，底栏是它的兄弟节点，所以底栏能采样到正文做模糊，不会自己糊自己。
            val backdrop = rememberCouiWindowBackdrop()
            Box(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize().then(backdropModifier).background(CarWithin.colors.page)) {
                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    ) { padding ->
                    if (page == null) {
                        AnimatedContent(
                            targetState = tab,
                            modifier = Modifier.fillMaxSize().padding(padding),
                            transitionSpec = {
                                (fadeIn(tween(240, easing = FastOutSlowInEasing)) +
                                    scaleIn(tween(240), initialScale = 0.985f)) togetherWith
                                    fadeOut(tween(150))
                            },
                            label = "CarWithin tab",
                        ) { visible ->
                            when (visible) {
                                Tab.HOME -> HomePage(
                                    service = service,
                                    state = state,
                                    showLiveSurface = true,
                                    onStartStop = { service?.let { startStopCarLife(it, state) } },
                                    onToggleHandlebar = { service?.let { toggleHandlebar(it, state.handlebarEnabled) } },
                                    onWifi = { service?.let { connectCarWifi(it, state) } },
                                    onFullScreen = { page = Page.FULLSCREEN },
                                    onOpenOutput = { tab = Tab.OUTPUT },
                                )
                                Tab.OUTPUT -> OutputPage(service, state)
                                Tab.SETTINGS -> SettingsPage(
                                    service = service,
                                    state = state,
                                    idle = idle,
                                    dark = dark,
                                    onDarkChange = onDarkChange,
                                    onOpenOutput = { tab = Tab.OUTPUT },
                                    onDiagnostics = { page = Page.DIAGNOSTICS },
                                )
                                Tab.ABOUT -> AboutPage(
                                    updateChecking = updateChecking,
                                    updateStatus = updateStatus,
                                    updateProgress = updateProgress,
                                    updateInfo = updateInfo,
                                    onCheck = { if (!updateChecking) checkUpdate() },
                                    onDownload = { info -> downloadUpdate(info) },
                                    onInstall = { version ->
                                        val file = File(filesDir, "update/CarWithin-$version.apk")
                                        runCatching { AppUpdater.install(this@MainActivity, file) }
                                            .onFailure { error -> updateStatus = error.message }
                                    },
                                    onLicenses = { result = licenses() },
                                    onOpenUrl = { open(it) },
                                )
                            }
                        }
                    } else {
                        DiagnosticsPage(
                            service = service,
                            state = state,
                            onBack = { page = null },
                            onExport = { shareFile(DiagnosticLog.export(this@MainActivity), "诊断日志") },
                            onClear = { confirmClearLogs = true },
                        )
                    }
                }
                }
                if (page == null) {
                    FloatingDock(
                        items = defaultDockItems(),
                        selected = tab.ordinal,
                        onSelect = { tab = Tab.entries[it] },
                        modifier = Modifier.align(Alignment.BottomCenter),
                        backdrop = backdrop,
                    )
                }
            }
        }

        if (confirmClearLogs) {
            CouiDialog(
                title = "清空日志",
                onDismiss = { confirmClearLogs = false },
                confirmText = "清空",
                dismissText = "取消",
                onConfirm = {
                    confirmClearLogs = false
                    if (service != null) service.clearLogs() else DiagnosticLog.clear(this@MainActivity)
                },
            ) {
                Text(
                    "会删除已落盘的诊断日志（含轮转文件），连接日志也会一起清空。已经导出或分享出去的记录不受影响。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CarWithin.colors.onSurfaceSecondary,
                )
            }
        }
        result?.let { detail ->
            CouiDialog(
                title = detail.title,
                onDismiss = { result = null },
                confirmText = if (detail.url != null) "打开链接" else "完成",
                dismissText = if (detail.url != null) "关闭" else null,
                onConfirm = {
                    result = null
                    detail.url?.let { open(it) }
                },
            ) {
                Text(
                    detail.message,
                    modifier = Modifier.heightIn(max = 340.dp).verticalScroll(rememberScrollState()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CarWithin.colors.onSurfaceSecondary,
                )
            }
        }
    }

    // ---------------------------------------------------------------- 首页

    @Composable
    private fun HomePage(
        service: ProjectionService?,
        state: ProjectionState,
        showLiveSurface: Boolean,
        onStartStop: () -> Unit,
        onToggleHandlebar: () -> Unit,
        onWifi: () -> Unit,
        onFullScreen: () -> Unit,
        onOpenOutput: () -> Unit,
    ) {
        var helpOpen by remember { mutableStateOf(false) }
        PageColumn {
            PageHeader(title = "CarWithin", subtitle = statusLine(state))
            if (service == null) {
                CouiCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("正在启动投屏服务…", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "首次进入需要等前台服务起来，通常一秒内。",
                            style = MaterialTheme.typography.bodySmall,
                            color = CarWithin.colors.onSurfaceSecondary,
                        )
                    }
                }
                return@PageColumn
            }

            HeroCard(
                state = state,
                service = service,
                showLiveSurface = showLiveSurface,
                onFullScreen = onFullScreen,
            )

            CouiPrimaryButton(
                text = if (state.carLifeRunning) "停止本机 CarLife" else "启动本机 CarLife",
                modifier = Modifier.fillMaxWidth(),
                icon = if (state.carLifeRunning) Icons.Outlined.Close else Icons.Outlined.PlayArrow,
                onClick = onStartStop,
            )

            if (!state.senderInstalled || (state.carWithInstalled && !state.carComponentReady)) {
                val needComponent = state.carWithInstalled
                GroupCard("发送端") {
                    SettingRow(
                        icon = Icons.Outlined.Share,
                        accent = Accent.Orange,
                        label = if (needComponent) "在 CarWith 里装 CarLife 组件" else "去应用商店装百度 CarLife+",
                        detail = if (needComponent) "进 CarWith 的「CarLife → 无线连接」" else "小米、OPPO 通用",
                        onClick = { if (needComponent) service.launchSender() else installCarLife() },
                    )
                    Footnote(
                        if (needComponent) {
                            "推荐用 CarLife+ 组件版：进 CarWith 的「CarLife → 无线连接」，它会提示安装组件，装上就能投屏。"
                        } else {
                            "没有可用的 CarLife+ 组件时，再单独装百度 CarLife+ 也可以，小米、OPPO 都通用。"
                        },
                    )
                }
            }

            if (state.model.cfmoto) {
                val savedSsid = state.cfmotoSavedSsid.orEmpty()
                val onCarWifi = state.cfmotoBridged ||
                    (savedSsid.isNotEmpty() && state.wifiSsid.equals(savedSsid, ignoreCase = true))
                GroupCard("车机网络") {
                    SettingRow(
                        icon = ImageVector.vectorResource(R.drawable.ic_wifi),
                        accent = if (onCarWifi) Accent.Teal else Accent.Slate,
                        label = if (onCarWifi) "已连接车机 Wi-Fi" else "连接车机 Wi-Fi",
                        detail = if (savedSsid.isEmpty()) "未记录 · 点此扫码" else savedSsid,
                        onClick = onWifi,
                    )
                    DividerRow()
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Text(
                            if (onCarWifi) "手机现在连在仪表热点上，暂时没有互联网，投屏需要它。"
                            else "连上后手机暂时没有互联网；首次会弹一次系统确认框。",
                            style = MaterialTheme.typography.bodySmall,
                            color = CarWithin.colors.onSurfaceSecondary,
                        )
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CouiToggle(
                        text = if (state.handlebarEnabled) "车把控制中" else "开启车把控制",
                        active = state.handlebarEnabled,
                        modifier = Modifier.weight(1f),
                        icon = ImageVector.vectorResource(R.drawable.ic_handlebar),
                        onClick = onToggleHandlebar,
                    )
                    CouiSecondaryButton(
                        text = "操作说明",
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.Info,
                        onClick = { helpOpen = true },
                    )
                }
            }

            GroupCard("输出") {
                SettingRow(
                    icon = Icons.Outlined.Share,
                    accent = Accent.Indigo,
                    label = "当前输出",
                    detail = state.model.title,
                    onClick = onOpenOutput,
                )
                if (state.carLifeRunning || state.connected || state.outputRunning) {
                    DividerRow()
                    val status = when {
                        state.outputRunning -> "仪表投屏中"
                        state.carLifeRunning -> state.output
                        else -> "仪表已连接"
                    }
                    SettingRow(
                        icon = ImageVector.vectorResource(R.drawable.ic_output_screen),
                        accent = Accent.Blue,
                        label = status,
                        detail = state.connection,
                        onClick = onOpenOutput,
                    )
                }
            }
            Text(
                "让手机 Wi-Fi 加入仪表热点，仪表停在「手机互联」页面并退出官方投屏 App。",
                Modifier.padding(horizontal = 8.dp),
                style = MaterialTheme.typography.bodySmall,
                color = CarWithin.colors.onSurfaceTertiary,
            )
        }
        if (helpOpen) {
            CouiDialog(
                title = "车把控制说明",
                onDismiss = { helpOpen = false },
            ) {
                Text(
                    "需要在车机蓝牙中连接手机才能使用车把控制功能。\n\n" +
                        "开启车把控制前如播放音乐请先调整好音乐音量，否则开启后无法调整。\n\n" +
                        "单击上下键切换，三击上键确认，三击下键返回。\n\n" +
                        "上下键长按切换音乐，SET 键播放暂停等原按键功能正常使用。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CarWithin.colors.onSurfaceSecondary,
                )
            }
        }
    }

    @Composable
    private fun HeroCard(
        state: ProjectionState,
        service: ProjectionService,
        showLiveSurface: Boolean,
        onFullScreen: () -> Unit,
    ) {
        val colors = CarWithin.colors
        CouiCard(modifier = Modifier.fillMaxWidth(), radius = Radii.card, elevation = 10.dp) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconTile(ImageVector.vectorResource(R.drawable.ic_output_screen), Accent.Blue)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "本机 CarLife",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.onSurface,
                        )
                        Text(
                            state.sender.ifEmpty { "正在识别车联应用…" },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    StatusPill(state)
                }
                PreviewStage(state, service, showLiveSurface, onFullScreen)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    CouiTag("${state.fps} FPS", icon = ImageVector.vectorResource(R.drawable.ic_frame_speed))
                    if (state.width > 0) CouiTag("${state.width}×${state.height}")
                    if (state.carLifeRunning) {
                        CouiTag("全屏查看", icon = Icons.AutoMirrored.Outlined.ArrowForward, onClick = onFullScreen)
                    }
                }
            }
        }
    }

    @Composable
    private fun PreviewStage(
        state: ProjectionState,
        service: ProjectionService,
        showLiveSurface: Boolean,
        onFullScreen: () -> Unit,
    ) {
        val ratio = if (state.height > 0) state.width.toFloat() / state.height else 16f / 9f
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(ratio)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF0B1220))
                .then(if (state.carLifeRunning) Modifier.clickable { onFullScreen() } else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            if (state.carLifeRunning && showLiveSurface) {
                AndroidView(modifier = Modifier.fillMaxSize(), factory = { PreviewView(it, service) })
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Image(
                        painterResource(R.drawable.carwithin_ios_icon),
                        contentDescription = null,
                        modifier = Modifier.size(54.dp).clip(RoundedCornerShape(14.dp)),
                    )
                    Text(
                        if (state.carLifeRunning) "点按进入全屏" else "等待投屏画面",
                        color = Color.White.copy(alpha = 0.72f),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            Row(
                Modifier.align(Alignment.BottomStart).padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LivePill(active = state.carLifeRunning, label = if (state.carLifeRunning) "LIVE" else "STANDBY")
            }
        }
    }

    @Composable
    private fun LivePill(active: Boolean, label: String) {
        val dot = if (active) CouiGreen else Color.White.copy(alpha = 0.45f)
        Row(
            Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(Color.Black.copy(alpha = 0.42f))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatusDot(dot, pulsing = active, size = 6.dp)
            Text(
                label,
                color = Color.White.copy(alpha = 0.9f),
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 0.8.sp,
            )
        }
    }

    @Composable
    private fun StatusPill(state: ProjectionState) {
        val colors = CarWithin.colors
        val tone = when {
            state.outputRunning || state.carLifeRunning -> CouiGreen
            state.connecting -> CouiOrange
            else -> colors.onSurfaceTertiary
        }
        val label = when {
            state.outputRunning -> "投屏中"
            state.carLifeRunning -> "运行中"
            state.connecting -> "连接中"
            else -> "待机"
        }
        Row(
            Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(tone.copy(alpha = 0.14f))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatusDot(tone, pulsing = state.carLifeRunning || state.connecting, size = 7.dp)
            Text(label, color = tone, style = MaterialTheme.typography.labelMedium)
        }
    }

    // ---------------------------------------------------------------- 投屏

    /** 投屏状态指示块：一眼看出现在是投屏中、已停止还是未开始。 */
    @Composable
    private fun ProjectionStatusBlock(state: ProjectionState) {
        val colors = CarWithin.colors
        val (tone, title, hint) = when {
            state.outputRunning -> Triple(
                CouiGreen,
                "仪表投屏中",
                "${state.fps} FPS · ${state.width}×${state.height}",
            )
            state.carLifeRunning -> Triple(
                CouiBlue,
                "本机 CarLife 运行中",
                "点下面的「投送 CarLife」推到仪表",
            )
            state.connecting -> Triple(
                CouiOrange,
                "正在连接仪表…",
                state.connection,
            )
            else -> Triple(
                colors.onSurfaceTertiary,
                "投屏已停止",
                state.output.takeIf { it.isNotBlank() } ?: "启动 CarLife 后即可投送",
            )
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(tone.copy(alpha = if (colors.dark) 0.22f else 0.13f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    ImageVector.vectorResource(R.drawable.ic_output_screen),
                    contentDescription = null,
                    tint = tone,
                    modifier = Modifier.size(17.dp),
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                Text(hint, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceSecondary)
            }
            StatusDot(tone, pulsing = state.outputRunning || state.connecting, size = 8.dp)
        }
    }

    @Composable
    private fun OutputPage(service: ProjectionService?, state: ProjectionState) {
        val confirmHaptic = rememberConfirmHaptic()
        var editTarget by remember { mutableStateOf(false) }
        var targetText by remember(state.cfmotoTarget) { mutableStateOf(state.cfmotoTarget) }
        var editWifi by remember { mutableStateOf(false) }
        var wifiText by remember { mutableStateOf("") }
        var passwordText by remember { mutableStateOf("") }
        var senderPref by remember { mutableStateOf(service?.senderPreference() ?: 0) }
        var quiet by remember(state.handlebarQuiet) { mutableStateOf(state.handlebarQuiet.toFloat()) }

        PageColumn {
            PageHeader(title = "仪表投屏", subtitle = state.output)
            GroupCard("输出设置") {
                SettingRow(
                    icon = Icons.Outlined.Share,
                    accent = Accent.Indigo,
                    label = "当前输出",
                    detail = state.model.title,
                    enabled = state.model.cfmoto || (!state.connected && !state.connecting),
                    menuItems = InstrumentModel.entries.mapIndexed { index, model ->
                        CouiMenuItem(
                            value = index,
                            text = model.title,
                            selected = state.model == model,
                        )
                    },
                    onMenuSelect = { index ->
                        service?.selectModel(InstrumentModel.entries[index])
                    },
                )
                DividerRow()
                SettingRow(
                    icon = Icons.Outlined.Share,
                    accent = Accent.Blue,
                    label = "发送端",
                    detail = when (senderPref) {
                        1 -> "小米 CarWith"
                        2 -> "百度 CarLife+"
                        3 -> "OPPO Car+"
                        4 -> "vivo 智能车载"
                        5 -> "荣耀车联"
                        else -> if (state.senderInstalled) "自动 · " + state.sender else "自动 · 未检测到"
                    },
                    menuItems = listOf(
                        0 to "自动 · " + state.sender,
                        1 to "小米 CarWith",
                        2 to "百度 CarLife+",
                        3 to "OPPO Car+",
                        4 to "vivo 智能车载",
                        5 to "荣耀车联",
                    ).map { (value, label) ->
                        CouiMenuItem(
                            value = value,
                            text = label,
                            selected = senderPref == value,
                        )
                    },
                    onMenuSelect = { value ->
                        service?.selectSender(value)
                        senderPref = value
                    },
                )
                if (!state.senderInstalled || (state.carWithInstalled && !state.carComponentReady)) {
                    DividerRow()
                    if (state.carWithInstalled) {
                        SettingRow(
                            icon = Icons.Outlined.Share,
                            accent = Accent.Orange,
                            label = "安装 CarLife+ 组件",
                            detail = "进 CarWith 无线连接页",
                            onClick = { service?.launchSender() },
                        )
                    } else {
                        SettingRow(
                            icon = Icons.Outlined.Share,
                            accent = Accent.Orange,
                            label = "安装百度 CarLife+",
                            detail = "应用商店",
                            onClick = { installCarLife() },
                        )
                    }
                }
                DividerRow()
                SettingRow(
                    icon = Icons.Outlined.CheckCircle,
                    accent = if (state.connected) Accent.Teal else Accent.Slate,
                    label = state.connection,
                )
                if (state.model.cfmoto) {
                    DividerRow()
                    SettingRow(
                        icon = ImageVector.vectorResource(R.drawable.ic_frame_speed),
                        accent = Accent.Orange,
                        label = "低码率模式",
                        detail = (service?.bitrateLabel(state.bitrateLevel) ?: "") + " · " +
                            when (state.bitrateLevel) {
                                1 -> "2.5~3 Mbps"
                                2 -> "1.8~2 Mbps"
                                3 -> "1~1.2 Mbps"
                                else -> "按仪表预设"
                            },
                        menuItems = listOf(
                            0 to "标准 · 按仪表预设",
                            1 to "流畅 · 2.5~3 Mbps",
                            2 to "省流 · 1.8~2 Mbps",
                            3 to "极省 · 1~1.2 Mbps",
                        ).map { (value, label) ->
                            CouiMenuItem(value = value, text = label, selected = state.bitrateLevel == value)
                        },
                        onMenuSelect = { value -> service?.selectBitrate(value) },
                    )
                    DividerRow()
                    SettingRow(
                        icon = ImageVector.vectorResource(R.drawable.ic_wifi),
                        accent = Accent.Teal,
                        label = "刷新 Wi-Fi",
                        detail = state.wifiSsid ?: state.wifiAddress?.let { "已连接 · " + it } ?: "未加入热点",
                        onClick = { service?.refreshCfmoto() },
                    )
                    DividerRow()
                    SettingRow(
                        icon = Icons.Outlined.Settings,
                        accent = Accent.Indigo,
                        label = "自动连接车机 Wi-Fi",
                        detail = state.cfmotoSavedSsid?.let {
                            if (service?.savedCfmotoPassword().isNullOrEmpty()) it + "（无密码）" else it + " · 密码已记住"
                        } ?: "未记住",
                        onClick = {
                            if (service == null) return@SettingRow
                            if (hasWifiPermission()) {
                                wifiText = state.cfmotoSavedSsid ?: state.wifiSsid.orEmpty()
                                passwordText = service.savedCfmotoPassword()
                                editWifi = true
                            } else {
                                permissions.launch(
                                    if (Build.VERSION.SDK_INT >= 33) arrayOf(Manifest.permission.NEARBY_WIFI_DEVICES)
                                    else arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                                )
                                service.record("允许附近 Wi-Fi 设备权限后，再点一次「自动连接车机 Wi-Fi」")
                            }
                        },
                    )
                    DividerRow()
                    SettingRow(
                        icon = Icons.Outlined.Search,
                        accent = Accent.Blue,
                        label = "扫码连接车机 Wi-Fi",
                        detail = "识别仪表二维码",
                        onClick = {
                            runCatching {
                                scanWifiCode.launch(Intent(this@MainActivity, ScanActivity::class.java))
                            }.onFailure { service?.record("无法启动相机扫码：" + it.message) }
                        },
                    )
                    DividerRow()
                    SettingRow(
                        icon = Icons.Outlined.Settings,
                        accent = Accent.Indigo,
                        label = "仪表地址",
                        detail = state.cfmotoTarget.ifBlank { "自动（网段 .1）" },
                        onClick = {
                            targetText = state.cfmotoTarget
                            editTarget = true
                        },
                    )
                    DividerRow()
                    SettingRow(
                        icon = ImageVector.vectorResource(R.drawable.ic_handlebar),
                        accent = Accent.Indigo,
                        label = "车把控制",
                        detail = if (state.handlebarEnabled) "车把控制中" else "未开启 · 在首页开启",
                        trailing = {
                            Switch(
                                checked = state.handlebarEnabled,
                                onCheckedChange = { service?.let { svc -> toggleHandlebar(svc, state.handlebarEnabled) } },
                            )
                        },
                    )
                    Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                "车把按键连击判断",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CarWithin.colors.onSurface,
                            )
                            Text(
                                when {
                                    quiet <= 195f -> "快"
                                    quiet >= 275f -> "慢"
                                    else -> "适中"
                                } + " · " + quiet.toInt() + "ms",
                                style = MaterialTheme.typography.bodySmall,
                                color = CarWithin.colors.onSurfaceSecondary,
                            )
                        }
                        com.itos.coui.slider.Slider(
                            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                            value = quiet,
                            onValueChange = { quiet = it },
                            valueRange = 130f..320f,
                            onValueChangeFinished = {
                                confirmHaptic()
                                service?.setHandlebarQuiet(quiet.toInt())
                            },
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("快", style = MaterialTheme.typography.bodySmall, color = CarWithin.colors.onSurfaceTertiary)
                            Text("适中", style = MaterialTheme.typography.bodySmall, color = CarWithin.colors.onSurfaceTertiary)
                            Text("慢", style = MaterialTheme.typography.bodySmall, color = CarWithin.colors.onSurfaceTertiary)
                        }
                    }
                } else if (!state.connected && !state.connecting) {
                    DividerRow()
                    SettingRow(
                        icon = Icons.Outlined.Search,
                        accent = Accent.Blue,
                        label = "扫描仪表",
                        onClick = ::scan,
                    )
                    state.peers.filter { state.model.matches(it.deviceName) }
                        .sortedBy { it.deviceName.orEmpty() }.forEach { device ->
                            DividerRow()
                            SettingRow(
                                icon = ImageVector.vectorResource(R.drawable.ic_output_screen),
                                accent = Accent.Indigo,
                                label = device.deviceName.orEmpty(),
                                detail = device.deviceAddress.orEmpty(),
                                onClick = { service?.connect(device) },
                            )
                        }
                }
                if (!state.model.cfmoto && (state.connected || state.connecting)) {
                    DividerRow()
                    SettingRow(
                        icon = Icons.Outlined.Close,
                        accent = Accent.Red,
                        label = "断开仪表",
                        onClick = { service?.disconnect() },
                    )
                }
            }

            GroupCard("投屏") {
                ProjectionStatusBlock(state)
                DividerRow()
                if (state.outputRunning) {
                    SettingRow(
                        icon = ImageVector.vectorResource(R.drawable.ic_stop_screen),
                        accent = Accent.Red,
                        label = "停止仪表投屏",
                        onClick = { service?.pauseOutput() },
                    )
                } else {
                    SettingRow(
                        icon = Icons.Outlined.PlayArrow,
                        accent = Accent.Blue,
                        label = "投送 CarLife",
                        enabled = state.connected && state.carLifeRunning,
                        onClick = { service?.startOutput(false) },
                    )
                    DividerRow()
                    SettingRow(
                        icon = ImageVector.vectorResource(R.drawable.ic_test_grid),
                        accent = Accent.Orange,
                        label = "动态测试图",
                        enabled = state.connected,
                        onClick = { service?.startOutput(true) },
                    )
                }
            }
            Text(
                if (state.model.cfmoto) {
                    "让手机 Wi-Fi 加入仪表热点（CFMOTO-xxxxxx），仪表停在「手机互联」页面并退出官方投屏 App。" +
                        "春风使用 PXC 会话：本机监听 10920/10921/10922，探测仪表 10930。"
                } else {
                    "让仪表进入投屏模式，再扫描并选择对应设备。"
                },
                Modifier.padding(horizontal = 8.dp),
                color = CarWithin.colors.onSurfaceTertiary,
                style = MaterialTheme.typography.bodySmall,
            )
        }

        if (editTarget) {
            CouiDialog(
                title = "春风仪表地址",
                onDismiss = { editTarget = false },
                confirmText = "保存",
                dismissText = "取消",
                onConfirm = {
                    service?.setCfmotoTarget(targetText)
                    editTarget = false
                },
            ) {
                GlassTextField(
                    value = targetText,
                    onValueChange = { targetText = it },
                    placeholder = "IPv4，留空自动",
                )
                Text(
                    "留空则由本机地址推出网段 .1；连不上时填仪表实际 IP。",
                    style = MaterialTheme.typography.bodySmall,
                    color = CarWithin.colors.onSurfaceSecondary,
                )
            }
        }
        if (editWifi) {
            CouiDialog(
                title = "自动连接车机 Wi-Fi",
                onDismiss = { editWifi = false },
                confirmText = "保存",
                dismissText = "取消",
                onConfirm = {
                    service?.rememberCfmotoWifi(wifiText, passwordText)
                    editWifi = false
                },
            ) {
                GlassTextField(
                    value = wifiText,
                    onValueChange = { wifiText = it },
                    placeholder = "热点名称（SSID）",
                )
                GlassTextField(
                    value = passwordText,
                    onValueChange = { passwordText = it },
                    placeholder = "热点密码，开放热点留空",
                )
                Text(
                    "保存后可直接用首页「连接车机 Wi-Fi」一键连上，不用再扫码；想彻底零点击，在系统 Wi-Fi 里把它存成已保存网络。",
                    style = MaterialTheme.typography.bodySmall,
                    color = CarWithin.colors.onSurfaceSecondary,
                )
            }
        }
    }

    /** 玻璃输入框：COUI 的 text field 是 12dp 圆角、淡底、无描边。 */
    @Composable
    private fun GlassTextField(value: String, onValueChange: (String) -> Unit, placeholder: String) {
        val colors = CarWithin.colors
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.onSurface),
            cursorBrush = SolidColor(colors.primary),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colors.onSurface.copy(alpha = 0.06f)),
            decorationBox = { inner ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (value.isEmpty()) {
                        Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceTertiary)
                    }
                    inner()
                }
            },
        )
    }

    // ---------------------------------------------------------------- 设置

    @Composable
    private fun SettingsPage(
        service: ProjectionService?,
        state: ProjectionState,
        idle: Boolean,
        dark: Boolean,
        onDarkChange: (Boolean) -> Unit,
        onOpenOutput: () -> Unit,
        onDiagnostics: () -> Unit,
    ) {
        PageColumn {
            PageHeader(title = "设置", subtitle = "画面、输出与项目信息")
            GroupCard("外观") {
                SettingRow(
                    icon = Icons.Outlined.Settings,
                    accent = Accent.Slate,
                    label = "深色模式",
                    detail = if (dark) "已开启" else "已关闭",
                    trailing = {
                        Switch(checked = dark, onCheckedChange = onDarkChange)
                    },
                )
                Footnote("界面按 ColorOS 17 的纯色规范做：白 / 黑页面底、纯色卡片与悬浮胶囊底栏，深浅色各一套色板。")
            }
            GroupCard("连接与画面") {
                SettingRow(
                    icon = Icons.Outlined.Share,
                    accent = Accent.Indigo,
                    label = "当前输出",
                    detail = state.model.title,
                    onClick = onOpenOutput,
                )
                DividerRow()
                SettingRow(
                    icon = ImageVector.vectorResource(R.drawable.ic_frame_speed),
                    accent = Accent.Blue,
                    label = "画面帧率",
                    detail = "${state.fps} FPS",
                    enabled = idle,
                    menuItems = listOf(20, 25, 30).mapIndexed { index, fps ->
                        CouiMenuItem(value = index, text = "$fps FPS", selected = state.fps == fps)
                    },
                    onMenuSelect = { index -> service?.selectFps(listOf(20, 25, 30)[index]) },
                )
                Footnote("用于本机 CarLife 与九号 5 寸。其他仪表使用各自的投屏预设。")
            }
            GroupCard("项目") {
                SettingRow(
                    icon = Icons.Outlined.Build,
                    accent = Accent.Indigo,
                    label = "诊断与实验",
                    detail = "日志、测试与实验开关",
                    onClick = onDiagnostics,
                )
            }
        }
    }

    // ---------------------------------------------------------------- 关于

    @Composable
    private fun AboutPage(
        updateChecking: Boolean,
        updateStatus: String?,
        updateProgress: Int,
        updateInfo: AppUpdater.Info?,
        onCheck: () -> Unit,
        onDownload: (AppUpdater.Info) -> Unit,
        onInstall: (String) -> Unit,
        onLicenses: () -> Unit,
        onOpenUrl: (String) -> Unit,
    ) {
        val colors = CarWithin.colors
        PageColumn {
            PageHeader(title = "关于", subtitle = "CarWithin for CFMOTO")
            CouiCard(Modifier.fillMaxWidth(), radius = Radii.card, elevation = 8.dp) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painterResource(R.drawable.carwithin_ios_icon),
                            contentDescription = null,
                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(16.dp)),
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("CarWithin", style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
                            Text(
                                "Android ${BuildConfig.VERSION_NAME}（${BuildConfig.VERSION_CODE}）",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceSecondary,
                            )
                        }
                    }
                    Text(
                        "在安卓手机上运行本机 CarLife，再把画面投送到兼容仪表。界面按 ColorOS 17 纯色规范重做，底栏是系统同款的悬浮胶囊。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceSecondary,
                    )
                    Text(
                        "本项目基于 Judy566/CarWithin（其上游为 xmz28/CarWithin）二次开发，遵循 AGPL-3.0。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceTertiary,
                    )
                }
            }
            GroupCard("应用更新") {
                SettingRow(
                    icon = Icons.Outlined.Refresh,
                    accent = Accent.Blue,
                    label = if (updateChecking) "正在检查更新…" else "检查更新",
                    detail = updateStatus ?: ("当前 " + AppUpdater.current()),
                    onClick = onCheck,
                )
                val info = updateInfo
                if (info != null) {
                    DividerRow()
                    if (updateProgress in 0..99) {
                        SettingRow(
                            icon = Icons.Outlined.PlayArrow,
                            accent = Accent.Indigo,
                            label = "正在下载 " + info.versionName,
                            detail = "${updateProgress}% · ${info.channel} · ${info.apkUrl.substringAfterLast('/')}",
                        )
                    } else {
                        val downloaded = updateProgress >= 100
                        SettingRow(
                            icon = Icons.Outlined.PlayArrow,
                            accent = Accent.Indigo,
                            label = if (downloaded) "安装 " + info.versionName else "下载并安装 " + info.versionName,
                            detail = (if (info.notes.isBlank()) "" else info.notes.take(120) + " · ") +
                                "来源 " + info.channel,
                            onClick = { if (downloaded) onInstall(info.versionName) else onDownload(info) },
                        )
                    }
                }
            }
            Text(
                "Copyright © 2026 xmz28 · 二次开发 Judy566 · UI 优化 @旷野的风 · AGPL-3.0",
                Modifier.padding(horizontal = 8.dp),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceTertiary,
            )
        }
    }

    // ---------------------------------------------------------------- 诊断

    @Composable
    private fun DiagnosticsPage(
        service: ProjectionService?,
        state: ProjectionState,
        onBack: () -> Unit,
        onExport: () -> Unit,
        onClear: () -> Unit,
    ) {
        val colors = CarWithin.colors
        PageColumn(extraBottomInset = true) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CouiCard(radius = 20.dp) {
                    Box(
                        Modifier.size(40.dp).clickable(onClick = onBack),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "返回",
                            tint = colors.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("诊断与实验", style = MaterialTheme.typography.headlineSmall, color = colors.onSurface)
                    Text(
                        "日志、测试与实验开关",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceSecondary,
                    )
                }
            }
            GroupCard("CarLife") {
                SettingRow(
                    icon = Icons.AutoMirrored.Outlined.ArrowForward,
                    accent = Accent.Blue,
                    label = "仅连接 CarLife",
                    detail = "不拉起仪表投屏，先确认本机链路",
                    enabled = !state.carLifeRunning && service != null,
                    onClick = { service?.startCarLife() },
                )
            }
            GroupCard("诊断文件") {
                SettingRow(
                    icon = Icons.Outlined.Share,
                    accent = Accent.Indigo,
                    label = "导出诊断日志",
                    detail = "含版本、机型与毫秒时间戳",
                    onClick = onExport,
                )
                DividerRow()
                SettingRow(
                    icon = Icons.Outlined.Close,
                    accent = Accent.Red,
                    label = "清空日志",
                    detail = "删除已落盘的日志",
                    onClick = onClear,
                )
            }
            GroupCard("连接日志") {
                if (state.logs.isEmpty()) {
                    Row(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text("暂无日志", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceTertiary)
                    }
                } else {
                    state.logs.forEach { line ->
                        Text(
                            line,
                            Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceSecondary,
                        )
                    }
                }
            }
        }
    }

    // ---------------------------------------------------------------- 全屏

    @Composable
    private fun FullScreenStage(
        state: ProjectionState,
        service: ProjectionService,
        dark: Boolean,
        onDone: () -> Unit,
    ) {
        val view = LocalView.current
        CarWithinTheme(darkTheme = true) {
            // 全屏页强制深色：退出时把系统栏图标恢复成外层主题的深浅，否则回到浅色页会白字白底。
            DisposableEffect(Unit) {
                onDispose {
                    val window = (view.context as? Activity)?.window ?: return@onDispose
                    val controller = WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = !dark
                    controller.isAppearanceLightNavigationBars = !dark
                }
            }
            val canvasRatio = if (state.height > 0) state.width.toFloat() / state.height else 16f / 9f
            Box(Modifier.fillMaxSize().background(Color(0xFF030819))) {
                BoxWithConstraints(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
                    val frameWidth = minOf(maxWidth, maxHeight * canvasRatio)
                    AndroidView(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .width(frameWidth)
                            .height(frameWidth / canvasRatio),
                        factory = { PreviewView(it, service) },
                    )
                }
                Box(Modifier.align(Alignment.TopStart).statusBarsPadding().padding(16.dp)) {
                    CouiSecondaryButton("完成", onClick = onDone, icon = Icons.AutoMirrored.Outlined.ArrowBack)
                }
                if (!state.carLifeRunning) {
                    Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 40.dp)) {
                        Text(
                            "CarLife 已停止",
                            color = Color.White.copy(alpha = 0.75f),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
    }

    // ---------------------------------------------------------------- 行为

    private fun startStopCarLife(service: ProjectionService, state: ProjectionState) {
        if (state.carLifeRunning) {
            service.stopCarLife()
        } else {
            service.launchSender()
            service.startCarLife(withInstrument = true, canReconnect = hasWifiPermission())
        }
    }

    private fun toggleHandlebar(service: ProjectionService, enabled: Boolean) {
        if (enabled) {
            service.setHandlebar(false)
            return
        }
        if (!hasBluetoothPermission()) {
            bluetoothPermission.launch(Manifest.permission.BLUETOOTH_CONNECT)
            return
        }
        service.setHandlebar(true)
        requestIgnoreBatteryOptimization()
    }

    private fun connectCarWifi(service: ProjectionService, state: ProjectionState) {
        val savedSsid = state.cfmotoSavedSsid.orEmpty()
        val onCarWifi = state.cfmotoBridged ||
            (savedSsid.isNotEmpty() && state.wifiSsid.equals(savedSsid, ignoreCase = true))
        when {
            savedSsid.isEmpty() -> runCatching {
                scanWifiCode.launch(Intent(this@MainActivity, ScanActivity::class.java))
            }.onFailure { service.record("无法启动相机扫码：" + it.message) }
            onCarWifi -> service.refreshCfmoto()
            !hasWifiPermission() -> wifiPermissionForConnect.launch(
                if (Build.VERSION.SDK_INT >= 33) arrayOf(Manifest.permission.NEARBY_WIFI_DEVICES)
                else arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
            )
            else -> service.connectSavedCfmoto()
        }
    }

    private fun statusLine(state: ProjectionState): String = when {
        state.outputRunning -> "仪表投屏中 · " + state.connection
        state.carLifeRunning -> "本机 CarLife 运行中 · " + state.sender.ifEmpty { "发送端就绪" }
        state.connecting -> "正在连接仪表…"
        else -> "待机 · " + state.model.title
    }

    private fun licenses(): Detail {
        val text = listOf("CarNine-NOTICE.txt", "KCP-LICENSE.txt", "MotoScreen-NOTICE.txt", "COUI-Kit-NOTICE.txt").joinToString("\n\n") { file ->
            assets.open("licenses/$file").bufferedReader().use { it.readText() }
        }
        return Detail("第三方许可", text, url = "https://github.com/xiaolu5hao/CarNine-Ninebot/blob/main/LICENSE")
    }

    private data class Detail(
        val title: String,
        val message: String,
        val url: String? = null,
    )

    /** 页面骨架：统一的状态栏留白、滚动与左右边距。 */
    @Composable
    private fun PageColumn(
        extraBottomInset: Boolean = false,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .then(if (extraBottomInset) Modifier.navigationBarsPadding() else Modifier)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            content()
            // 底部留出底栏的高度，让最后一张卡能滑到底栏上方；中间滚动时内容会从底栏下面穿过，
            // 底栏用 COUI 的 backdrop 对它做模糊。
            Spacer(Modifier.height(112.dp))
        }
    }

    /** 去应用商店装百度 CarLife+；没有商店就退到网页。 */
    private fun installCarLife() {
        val market = Intent(Intent.ACTION_VIEW, android.net.Uri.parse("market://details?id=com.baidu.carlife"))
        if (runCatching { startActivity(market) }.isSuccess) return
        open("https://carlife.baidu.com/")
    }

    private fun open(url: String) {
        runCatching { startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url))) }
            .onFailure { android.widget.Toast.makeText(this, "找不到可打开此链接的应用", android.widget.Toast.LENGTH_SHORT).show() }
    }

    private fun shareFile(file: File?, chooser: String) {
        if (file == null || !file.exists()) {
            projection?.record("没有可导出的文件，先复现一次问题再导出")
            return
        }
        runCatching {
            val uri = FileProvider.getUriForFile(this, packageName + ".files", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, file.name)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, chooser))
        }.onFailure { projection?.record("导出失败：" + it.message) }
    }

    private fun hasBluetoothPermission(): Boolean =
        if (Build.VERSION.SDK_INT >= 31) {
            checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

    /** 车把靠后台进程里的音量观察者工作，部分 ROM 会连前台服务一起省电掉，申请一次白名单。 */
    private fun requestIgnoreBatteryOptimization() {
        if (Build.VERSION.SDK_INT < 23) return
        val power = getSystemService(android.os.PowerManager::class.java) ?: return
        if (power.isIgnoringBatteryOptimizations(packageName)) return
        runCatching {
            startActivity(
                Intent(android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                    .setData(android.net.Uri.parse("package:" + packageName)),
            )
        }.onFailure {
            runCatching { startActivity(Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
        }
    }

    private fun hasWifiPermission(): Boolean {
        val permission = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.NEARBY_WIFI_DEVICES
        else Manifest.permission.ACCESS_FINE_LOCATION
        return checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
    }

    private fun scan() {
        if (hasWifiPermission()) projection?.scan()
        else permissions.launch(
            if (Build.VERSION.SDK_INT >= 33) arrayOf(Manifest.permission.NEARBY_WIFI_DEVICES)
            else arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
        )
    }

    override fun onDestroy() {
        if (bound) unbindService(connection)
        super.onDestroy()
    }
}

/** 画面预览：把 Surface 交给服务，触摸按归一化坐标回传。 */
private class PreviewView(context: Context, private val service: ProjectionService) :
    SurfaceView(context), SurfaceHolder.Callback {
    private var surface: android.view.Surface? = null
    private var dragging = false
    private var lastX = 0f
    private var lastY = 0f

    init {
        holder.addCallback(this)
        contentDescription = "CarLife 画面与触控区域"
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        surface = holder.surface
        service.attachPreview(holder.surface)
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) = Unit

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        cancelTouch()
        surface?.let(service::detachPreview)
        surface = null
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                dragging = send(event, MotionEvent.ACTION_DOWN)
                if (dragging) parent.requestDisallowInterceptTouchEvent(true)
                return dragging
            }
            MotionEvent.ACTION_MOVE -> if (dragging) send(event, MotionEvent.ACTION_MOVE)
            MotionEvent.ACTION_UP -> {
                if (!dragging) return false
                send(event, MotionEvent.ACTION_UP)
                dragging = false
                parent.requestDisallowInterceptTouchEvent(false)
                performClick()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                cancelTouch()
                return true
            }
        }
        return dragging
    }

    override fun performClick(): Boolean = super.performClick()

    private fun send(event: MotionEvent, action: Int): Boolean {
        if (width <= 0 || height <= 0) return false
        lastX = (event.x / width).coerceIn(0f, 1f)
        lastY = (event.y / height).coerceIn(0f, 1f)
        return service.touch(action, lastX, lastY)
    }

    private fun cancelTouch() {
        if (dragging) {
            service.touch(MotionEvent.ACTION_UP, lastX, lastY)
            parent?.requestDisallowInterceptTouchEvent(false)
            dragging = false
        }
    }
}
