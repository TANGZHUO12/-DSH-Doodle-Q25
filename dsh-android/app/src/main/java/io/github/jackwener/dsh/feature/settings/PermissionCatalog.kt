package io.github.jackwener.dsh.feature.settings

import io.github.jackwener.dsh.core.capability.tools.hasAllFilesAccess
import io.github.jackwener.dsh.core.trigger.canExact
import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import io.github.jackwener.dsh.core.designsystem.findActivity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.provider.Settings
import io.github.jackwener.dsh.core.model.ToolGroup
import io.github.jackwener.dsh.core.platform.Termux
import io.github.jackwener.dsh.service.DshAccessibilityService
import io.github.jackwener.dsh.service.DshNotificationListener

/** One grantable thing: how to check it, how to ask for it, and which capabilities need it. */
data class PermissionItem(
    val id: String,
    val titleZh: String, val titleEn: String,
    val whyZh: String, val whyEn: String,
    val groups: Set<ToolGroup>,
    /** Runtime permissions requested in-app; null when granted through a Settings screen. */
    val runtime: List<String>? = null,
    val restrictedSetting: Boolean = false,
    val check: (Context) -> Boolean,
    val intent: (Context) -> Intent? = { null },
    /** False hides the item from the list (e.g. Termux is not installed, so there is nothing to grant). */
    val available: (Context) -> Boolean = { true },
) {
    fun title(zh: Boolean) = if (zh) titleZh else titleEn
    fun why(zh: Boolean) = if (zh) whyZh else whyEn
}

object PermissionCatalog {
    private fun pkgUri(c: Context) = Uri.parse("package:${c.packageName}")
    private fun granted(c: Context, p: String) = c.checkSelfPermission(p) == PackageManager.PERMISSION_GRANTED

    fun appDetails(c: Context) = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkgUri(c))

    /**
     * After a denied request: true when none of [perms] can be asked again ("don't ask again", or
     * the second denial on Android 11+), so only the app's settings page can grant them.
     */
    fun permanentlyDenied(c: Context, perms: Collection<String>): Boolean {
        val act = c.findActivity() ?: return false
        return perms.isNotEmpty() && perms.none { androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(act, it) } &&
            perms.none { androidx.core.content.ContextCompat.checkSelfPermission(c, it) == android.content.pm.PackageManager.PERMISSION_GRANTED }
    }

    val all: List<PermissionItem> = listOf(
        PermissionItem("notifications", "通知", "Notifications", "任务完成、需要确认时提醒你", "Tell you when tasks finish or need approval",
            ToolGroup.entries.toSet(), runtime = if (Build.VERSION.SDK_INT >= 33) listOf(Manifest.permission.POST_NOTIFICATIONS) else null,
            check = { Build.VERSION.SDK_INT < 33 || granted(it, Manifest.permission.POST_NOTIFICATIONS) }),
        PermissionItem("battery", "不受电池优化限制", "Unrestricted battery", "锁屏和后台时也能执行任务、调用模型", "Run tasks and reach the model while the phone sleeps",
            ToolGroup.entries.toSet(),
            check = { it.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(it.packageName) },
            intent = { Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, pkgUri(it)) }),
        PermissionItem("files", "所有文件访问（Download 读写）", "All files access (read/write Download)", "查找、整理文件，并把产物导出到 Download", "Find and organise files, and export output to Download",
            setOf(ToolGroup.Files),
            // Android 10 has no "All files access"; legacy storage + WRITE_EXTERNAL_STORAGE covers it there.
            runtime = if (Build.VERSION.SDK_INT < 30) listOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE) else null,
            check = { hasAllFilesAccess(it) },
            intent = { if (Build.VERSION.SDK_INT >= 30) Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, pkgUri(it)) else null }),
        PermissionItem("accessibility", "无障碍（屏幕操作）", "Accessibility (screen control)", "读取屏幕、替你点按和输入", "Read the screen, tap and type for you",
            setOf(ToolGroup.Screen, ToolGroup.Apps), restrictedSetting = true,
            check = { DshAccessibilityService.instance != null || a11yEnabled(it) },
            intent = { Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS) },
            // 无障碍服务已从系统可发现列表里移除：只有以前开通过的机器才显示这一项。
            available = { c -> a11yEnabled(c) || DshAccessibilityService.instance != null ||
                serviceListed(c, android.accessibilityservice.AccessibilityService.SERVICE_INTERFACE, DshAccessibilityService::class.java) }),
        PermissionItem("notif_access", "通知使用权", "Notification access", "读取通知、通知触发自动化、控制媒体播放", "Read notifications, notification triggers, media control",
            setOf(ToolGroup.Notifications, ToolGroup.Media, ToolGroup.Rules), restrictedSetting = true,
            check = { DshNotificationListener.instance != null || listenerEnabled(it) },
            intent = { c -> if (Build.VERSION.SDK_INT >= 30) Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS)
                .putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME, ComponentName(c, DshNotificationListener::class.java).flattenToString())
                else Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS) },
            // 通知监听服务同样不再出现在系统列表里：只有以前开通过的机器才显示。
            available = { c -> listenerEnabled(c) || DshNotificationListener.instance != null ||
                serviceListed(c, android.service.notification.NotificationListenerService.SERVICE_INTERFACE, DshNotificationListener::class.java) }),
        PermissionItem("exact_alarm", "闹钟和提醒", "Alarms & reminders", "定时自动化准点执行", "Run timed automations on time",
            setOf(ToolGroup.Rules),
            check = { it.getSystemService(AlarmManager::class.java).canExact() },
            intent = { if (Build.VERSION.SDK_INT >= 31) Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, pkgUri(it)) else null }),
        PermissionItem("dnd", "勿扰模式权限", "Do Not Disturb access", "切换静音和勿扰", "Switch silent mode and Do Not Disturb",
            setOf(ToolGroup.System),
            check = { it.getSystemService(NotificationManager::class.java).isNotificationPolicyAccessGranted },
            intent = { Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS) },
            available = { declared(it, Manifest.permission.ACCESS_NOTIFICATION_POLICY) }),
        PermissionItem("write_settings", "修改系统设置", "Modify system settings", "调节亮度", "Adjust brightness",
            setOf(ToolGroup.System),
            check = { Settings.System.canWrite(it) },
            intent = { Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, pkgUri(it)) },
            available = { declared(it, Manifest.permission.WRITE_SETTINGS) }),
        PermissionItem("location", "位置（前台）", "Location (while using)", "按 Wi‑Fi 名称或地点触发自动化", "Trigger automations by Wi‑Fi name or place",
            setOf(ToolGroup.Rules), runtime = listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
            check = { granted(it, Manifest.permission.ACCESS_FINE_LOCATION) }),
        PermissionItem("bg_location", "位置（始终允许）", "Location (always)", "离开 App 时也能按地点触发", "Place triggers while DSH is closed",
            setOf(ToolGroup.Rules),
            check = { granted(it, Manifest.permission.ACCESS_BACKGROUND_LOCATION) },
            intent = { appDetails(it) }),
        PermissionItem("bluetooth", "附近设备（蓝牙）", "Nearby devices", "按蓝牙设备名称触发自动化", "Trigger automations by Bluetooth device",
            setOf(ToolGroup.Rules), runtime = if (Build.VERSION.SDK_INT >= 31) listOf(Manifest.permission.BLUETOOTH_CONNECT) else null,
            check = { Build.VERSION.SDK_INT < 31 || granted(it, Manifest.permission.BLUETOOTH_CONNECT) },
            available = { Build.VERSION.SDK_INT < 31 || declared(it, Manifest.permission.BLUETOOTH_CONNECT) }),
        PermissionItem("comms", "联系人、通话记录、日历", "Contacts, calls, calendar", "查联系人、记日程", "Look up contacts and add events",
            setOf(ToolGroup.Comms), runtime = listOf(Manifest.permission.READ_CONTACTS,
                Manifest.permission.READ_CALL_LOG, Manifest.permission.READ_CALENDAR, Manifest.permission.WRITE_CALENDAR),
            restrictedSetting = true,
            check = { granted(it, Manifest.permission.READ_CONTACTS) },
            available = { declared(it, Manifest.permission.READ_CONTACTS) }),
        PermissionItem("record_audio", "麦克风", "Microphone", "语音输入、说话下达任务", "Voice input and spoken tasks",
            emptySet(), runtime = listOf(Manifest.permission.RECORD_AUDIO),
            check = { granted(it, Manifest.permission.RECORD_AUDIO) }),
        PermissionItem("read_sms", "读取短信", "Read SMS", "查看验证码和短信内容", "Read verification codes and messages",
            setOf(ToolGroup.Comms), runtime = listOf(Manifest.permission.READ_SMS), restrictedSetting = true,
            check = { granted(it, Manifest.permission.READ_SMS) }),
        PermissionItem("send_sms", "发送短信", "Send SMS", "按任务对外发送短信", "Send messages for a task",
            setOf(ToolGroup.Comms), runtime = listOf(Manifest.permission.SEND_SMS), restrictedSetting = true,
            check = { granted(it, Manifest.permission.SEND_SMS) }),
        PermissionItem("install_packages", "安装应用", "Install apps", "安装插件、更新 DSH", "Install plugins and updates",
            emptySet(),
            check = { canInstallPackages(it) },
            intent = { Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, pkgUri(it)) }),
        // Only offered once Termux is installed (it defines the permission); used by termux_run (#68).
        PermissionItem("termux", "Termux 命令", "Termux commands", "在你自己的 Termux 里运行命令（termux_run）", "Run commands in your own Termux (termux_run)",
            setOf(ToolGroup.System), runtime = listOf(Termux.PERMISSION),
            check = { granted(it, Termux.PERMISSION) }, available = { termuxInstalled(it) }),
        PermissionItem("overlay", "悬浮窗", "Display over other apps", "显示悬浮球", "Show the floating button",
            emptySet(),
            check = { Settings.canDrawOverlays(it) },
            intent = { Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, pkgUri(it)) },
            available = { declared(it, Manifest.permission.SYSTEM_ALERT_WINDOW) }),
    )

    fun forGroups(groups: Set<ToolGroup>) = all.filter { it.groups.any(groups::contains) }

    fun byId(id: String) = all.firstOrNull { it.id == id }

    /**
     * 逻辑排查修正：原项目把联系人/日历/通话记录、勿扰、改系统设置、悬浮窗、蓝牙从清单里裁掉了，
     * 但「关于 → 自检」还在列这些项，点进去永远开不了。这里统一按清单过滤。
     */
    private fun declared(c: Context, vararg perms: String): Boolean {
        val requested = runCatching { c.packageManager.getPackageInfo(c.packageName, PackageManager.GET_PERMISSIONS).requestedPermissions }
            .getOrNull() ?: return false
        return perms.all { p -> requested.any { it == p } }
    }

    /** 系统能否在设置里列出这个服务：取决于清单里还有没有对应的 intent-filter。 */
    private fun serviceListed(c: Context, action: String, cls: Class<*>): Boolean = runCatching {
        c.packageManager.queryIntentServices(Intent(action).setPackage(c.packageName), 0).any { it.serviceInfo.name == cls.name }
    }.getOrDefault(false)

    private fun termuxInstalled(c: Context) = runCatching { c.packageManager.getPackageInfo(Termux.PACKAGE, 0); true }.getOrDefault(false)

    /** REQUEST_INSTALL_PACKAGES is an appop; checkSelfPermission does not reflect it. */
    private fun canInstallPackages(c: Context): Boolean {
        val ops = c.getSystemService(android.app.AppOpsManager::class.java) ?: return false
        return ops.unsafeCheckOpNoThrow(
            "android:request_install_packages",
            c.applicationInfo.uid,
            c.packageName,
        ) == android.app.AppOpsManager.MODE_ALLOWED
    }

    private fun a11yEnabled(c: Context): Boolean {
        val flat = Settings.Secure.getString(c.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        return flat.contains(ComponentName(c, DshAccessibilityService::class.java).flattenToString())
    }

    private fun listenerEnabled(c: Context): Boolean {
        val flat = Settings.Secure.getString(c.contentResolver, "enabled_notification_listeners") ?: return false
        return flat.contains(ComponentName(c, DshNotificationListener::class.java).flattenToString())
    }
}
