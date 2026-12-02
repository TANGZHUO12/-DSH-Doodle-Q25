package io.github.jackwener.dsh.core.platform

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle

/**
 * 平台控制面：启动器按「单项」请求运行时权限。
 *
 * 为什么需要它：启动器不能替别的应用授权，而系统「应用信息 → 权限」页会把
 * READ_SMS / SEND_SMS 归到同一组，用户一开就两个都开。这个透明 Activity 只
 * 请求启动器指定的那一个权限，系统对话框也只授予这一项，从而做到读短信和
 * 发短信分开控制。麦克风、前台/后台定位同理。
 *
 * 只接受白名单 key；没有 UI，权限对话框结束即 finish。
 */
class PermissionRequestActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val key = intent.getStringExtra("permission") ?: run {
            finish()
            return
        }
        val perms = when (key) {
            "read_sms" -> arrayOf(Manifest.permission.READ_SMS)
            "send_sms" -> arrayOf(Manifest.permission.SEND_SMS)
            "record_audio" -> arrayOf(Manifest.permission.RECORD_AUDIO)
            "location_fg" -> arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            )
            // Android 11+ 要求先有前台定位，才能申请“始终允许”。没有前台就先要前台，
            // 用户再次点“后台”时再申请后台，避免系统直接忽略整个请求。
            "location_bg" -> if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
            ) {
                arrayOf(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
            } else {
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                )
            }
            else -> emptyArray()
        }
        if (perms.isEmpty()) {
            finish()
            return
        }
        val missing = perms.filter {
            checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isEmpty()) {
            finish()
            return
        }
        requestPermissions(missing.toTypedArray(), REQUEST_CODE)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE) finish()
    }

    private companion object {
        const val REQUEST_CODE = 41
    }
}
