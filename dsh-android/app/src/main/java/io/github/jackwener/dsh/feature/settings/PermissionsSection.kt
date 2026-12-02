package io.github.jackwener.dsh.feature.settings

import android.Manifest
import android.app.AlarmManager
import android.app.AppOpsManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.jackwener.dsh.core.data.FileAccessMode
import io.github.jackwener.dsh.core.designsystem.BtnVariant
import io.github.jackwener.dsh.core.designsystem.DButton
import io.github.jackwener.dsh.core.designsystem.DDialog
import io.github.jackwener.dsh.core.designsystem.DSwitch
import io.github.jackwener.dsh.core.designsystem.Dsh
import io.github.jackwener.dsh.core.designsystem.DshType
import io.github.jackwener.dsh.core.designsystem.Segmented
import io.github.jackwener.dsh.core.designsystem.SettingsCard
import io.github.jackwener.dsh.core.designsystem.SettingsGroupTitle
import io.github.jackwener.dsh.core.designsystem.SettingsRow
import io.github.jackwener.dsh.core.designsystem.findActivity

/**
 * DSH 独立运行时的权限设置页（设置 → 权限设置）。
 *
 * 这里不再经过启动器：所有检测都针对 DSH 自己，所有跳转都打开 DSH 的专属系统页。
 * 运行时权限用 Compose 的 ActivityResult 直接申请，避免系统把 READ_SMS / SEND_SMS
 * 当成一个开关一起处理。
 */
@Composable
internal fun PermissionsSection(vm: SettingsViewModel) {
    val context = LocalContext.current
    val activity = context.findActivity() ?: context
    val zh = isZh()
    val c = Dsh.colors
    val settings by vm.settings.collectAsStateWithLifecycle()

    var bump by remember { mutableIntStateOf(0) }
    val tick = resumeTick() + bump
    var showBgLocationGuide by remember { mutableStateOf(false) }

    val runtime = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { bump++ }

    fun request(vararg permissions: String) {
        val missing = permissions.filter {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isEmpty()) bump++ else runtime.launch(missing.toTypedArray())
    }

    fun open(intent: Intent) {
        runCatching {
            activity.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    fun appDetails() = open(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.parse("package:${context.packageName}")))

    val notifications = remember(tick) {
        if (Build.VERSION.SDK_INT >= 33) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            context.getSystemService(NotificationManager::class.java)?.areNotificationsEnabled() != false
        }
    }
    val battery = remember(tick) {
        context.getSystemService(PowerManager::class.java)
            ?.isIgnoringBatteryOptimizations(context.packageName) == true
    }
    val files = remember(tick) {
        if (Build.VERSION.SDK_INT >= 30) Environment.isExternalStorageManager()
        else ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) ==
            PackageManager.PERMISSION_GRANTED
    }
    val mic = remember(tick) { granted(context, Manifest.permission.RECORD_AUDIO) }
    val readSms = remember(tick) { granted(context, Manifest.permission.READ_SMS) }
    val sendSms = remember(tick) { granted(context, Manifest.permission.SEND_SMS) }
    val fine = remember(tick) { granted(context, Manifest.permission.ACCESS_FINE_LOCATION) }
    val coarse = remember(tick) { granted(context, Manifest.permission.ACCESS_COARSE_LOCATION) }
    val background = remember(tick) {
        Build.VERSION.SDK_INT < 29 || granted(context, Manifest.permission.ACCESS_BACKGROUND_LOCATION)
    }
    val installApps = remember(tick) { canInstallApps(context) }
    val exactAlarm = remember(tick) {
        if (Build.VERSION.SDK_INT >= 31) {
            context.getSystemService(AlarmManager::class.java)?.canScheduleExactAlarms() == true
        } else true
    }

    Spacer(Modifier.height(8.dp))
    SettingsGroupTitle(if (zh) "基础能力" else "Basics")
    SettingsCard {
        SettingsRow(if (zh) "网络访问" else "Network access", if (zh) "模型 API · 插件下载 · MCP" else "Model API · plugins · MCP",
            trailing = { Text(if (zh) "必需" else "Required", style = DshType.xs13, color = c.labelTertiary) })
        SettingsRow(if (zh) "后台常驻" else "Background service", if (zh) "引擎前台服务 · 任务进行时自动开启" else "Foreground service while a task runs",
            trailing = { Text(if (zh) "常开" else "Automatic", style = DshType.xs13, color = c.labelTertiary) })
        PermissionSwitchRow(
            if (zh) "任务通知" else "Task notifications",
            if (zh) "进度与完成提醒 · 前台服务图标" else "Progress, completion and the foreground-service icon",
            notifications,
        ) {
            if (notifications) {
                open(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
            } else if (Build.VERSION.SDK_INT >= 33) {
                request(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                open(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
            }
        }
        PermissionSwitchRow(
            if (zh) "电池优化豁免" else "Unrestricted battery",
            if (zh) "待机不进 Doze · 不被限流" else "Stay out of Doze and background limits",
            battery,
        ) {
            open(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                Uri.parse("package:${context.packageName}")))
        }
    }

    SettingsGroupTitle(if (zh) "文件与产物" else "Files & output")
    SettingsCard {
        val modes = listOf(FileAccessMode.Off, FileAccessMode.Download, FileAccessMode.All)
        val fileDesc = when (settings.fileAccessMode) {
            FileAccessMode.Off -> if (zh) "禁止共享存储；DSH 只访问工作区" else "No shared storage; DSH only uses its workspace"
            FileAccessMode.Download -> if (zh) "只允许读取/写入 Download"
                else "Only Download can be read or written"
            FileAccessMode.All -> if (zh) "整个共享存储（当前行为）" else "All shared storage (current behaviour)"
        } + if (!files && settings.fileAccessMode != FileAccessMode.Off) {
            if (zh) "\n系统「所有文件访问」未授予，点选项会打开授权页" else "\nSystem All files access is not granted; picking a mode opens the grant page"
        } else ""
        SettingsRow(
            if (zh) "文件读取与下载" else "File access",
            fileDesc,
            stacked = true,
        ) {
            Segmented(
                listOf(
                    if (zh) "禁止" else "Off",
                    "Download",
                    if (zh) "全设备" else "All devices",
                ),
                modes.indexOf(settings.fileAccessMode),
                { index ->
                    val mode = modes.getOrElse(index) { FileAccessMode.Off }
                    vm.setFileAccessMode(mode)
                    if (mode != FileAccessMode.Off && !files) {
                        if (Build.VERSION.SDK_INT >= 30) {
                            open(Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                                Uri.parse("package:${context.packageName}")))
                        } else {
                            appDetails()
                        }
                    }
                },
            )
        }
        if (files || settings.fileAccessMode != FileAccessMode.Off) {
            SettingsRow(
                if (zh) "系统「所有文件访问」" else "System all files access",
                if (files) if (zh) "已授予" else "Granted"
                else if (zh) "未授予 · 打开系统专属页" else "Not granted · open the system page",
                onClick = {
                    if (Build.VERSION.SDK_INT >= 30) {
                        open(Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                            Uri.parse("package:${context.packageName}")))
                    } else {
                        appDetails()
                    }
                },
                trailing = {
                    Text(if (files) if (zh) "已授予" else "Granted" else if (zh) "去设置" else "Open",
                        style = DshType.xs13, color = if (files) c.labelTertiary else c.link)
                },
            )
        }
    }

    SettingsGroupTitle(if (zh) "运行方式" else "Run mode")
    KeepAliveCard(vm)

    SettingsGroupTitle(if (zh) "敏感权限" else "Sensitive permissions")
    SettingsCard {
        PermissionSwitchRow(
            if (zh) "语音输入" else "Voice input",
            if (zh) "麦克风 · 说话下达任务" else "Microphone for voice tasks",
            mic,
        ) {
            if (mic) appDetails() else request(Manifest.permission.RECORD_AUDIO)
        }
        PermissionSwitchRow(
            if (zh) "读取短信" else "Read SMS",
            if (zh) "高风险 · 可见验证码" else "High risk · sees verification codes",
            readSms,
        ) {
            if (readSms) appDetails() else request(Manifest.permission.READ_SMS)
        }
        PermissionSwitchRow(
            if (zh) "发送短信" else "Send SMS",
            if (zh) "高风险 · 可对外发信" else "High risk · can send messages",
            sendSms,
        ) {
            if (sendSms) appDetails() else request(Manifest.permission.SEND_SMS)
        }
        PermissionSwitchRow(
            if (zh) "位置（前台）" else "Location (while using)",
            if (zh) "按地点触发自动化 · 仅前台可用" else "Place triggers while the app is open",
            fine || coarse,
        ) {
            if (fine || coarse) appDetails()
            else request(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        }
        PermissionSwitchRow(
            if (zh) "位置（始终允许）" else "Location (always)",
            if (zh) "离开 App 后也能按地点触发；需在系统应用详情里选「允许所有时间」" else "Place triggers in the background; choose “Allow all the time” in App info",
            background,
        ) {
            if (background) appDetails() else showBgLocationGuide = true
        }
        PermissionSwitchRow(
            if (zh) "安装应用" else "Install apps",
            if (zh) "安装插件或更新时使用 · 每次仍需系统确认" else "For plugins/updates; the system still asks each time",
            installApps,
        ) {
            open(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")))
        }
        PermissionSwitchRow(
            if (zh) "定时任务" else "Scheduled tasks",
            if (zh) "精确闹钟 · Android 13+ 默认开启" else "Exact alarms · granted by default on Android 13+",
            exactAlarm,
        ) {
            if (!exactAlarm && Build.VERSION.SDK_INT >= 31) {
                open(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    Uri.parse("package:${context.packageName}")))
            } else {
                appDetails()
            }
        }
    }

    SettingsGroupTitle(if (zh) "安全隔离" else "Isolation")
    SettingsCard {
        SettingsRow(
            if (zh) "沙盒隔离" else "Sandbox",
            if (zh) "DSH 只访问工作区与已授权目录；Android/data、Android/obb 需 Shizuku" else "DSH only accesses its workspace and authorised folders; Android/data and Android/obb need Shizuku",
            trailing = { Text(if (zh) "默认" else "Default", style = DshType.xs13, color = c.labelTertiary) },
        )
    }
    Text(
        if (zh) "读取短信与发送短信是两项独立授权；系统撤销仍按权限组，若要只保留一项，请先在系统应用详情里整组关闭，再回到这里单独开启。"
        else "Read SMS and Send SMS are separate grants. Revoking is still grouped by Android: turn the SMS group off in App info, then enable only the one you want here.",
        Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
        style = DshType.xxs12, color = c.labelTertiary,
    )

    // 逻辑排查修正：原来用的是系统默认 AlertDialog（不跟随应用主题，夜晚下是白底、按钮偏小），
    // 改成应用内的手绘纸卡对话框，按钮也是 46dp 高。
    if (showBgLocationGuide) {
        DDialog({ showBgLocationGuide = false }, if (zh) "后台定位" else "Background location", buttons = {
            DButton(if (zh) "取消" else "Cancel", { showBgLocationGuide = false }, variant = BtnVariant.Outline)
            DButton(if (zh) "去应用详情" else "App info", { showBgLocationGuide = false; appDetails() })
        }) {
            Text(
                if (zh) "Android 不允许 App 直接弹窗申请“始终允许”。\n\n1. 点「去应用详情」\n2. 点「权限」→「位置」\n3. 选择「允许所有时间」"
                else "Android does not allow apps to request “Allow all the time” with a dialog.\n\n1. Open App info\n2. Permissions → Location\n3. Choose “Allow all the time”",
                style = DshType.s14, color = c.labelSecondary,
            )
        }
    }
}

@Composable
private fun PermissionSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onClick: () -> Unit,
) {
    SettingsRow(title, description, onClick = onClick, trailing = {
        DSwitch(checked, { onClick() })
    })
}

private fun granted(context: Context, permission: String): Boolean =
    ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

private fun canInstallApps(context: Context): Boolean {
    val ops = context.getSystemService(AppOpsManager::class.java) ?: return false
    return ops.unsafeCheckOpNoThrow(
        "android:request_install_packages",
        context.applicationInfo.uid,
        context.packageName,
    ) == AppOpsManager.MODE_ALLOWED
}
