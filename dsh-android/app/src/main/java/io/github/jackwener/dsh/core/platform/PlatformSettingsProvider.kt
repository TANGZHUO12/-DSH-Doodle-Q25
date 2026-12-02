package io.github.jackwener.dsh.core.platform

import android.app.AlarmManager
import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.Binder
import android.os.Build
import android.os.Process
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import io.github.jackwener.dsh.core.data.SettingsRepository
import kotlinx.coroutines.runBlocking

/**
 * 平台控制面：只给「DSH 安卓启动器」读写少量平台级设置。
 *
 * 当前只有「引擎常驻」一项：设置入口已从 DSH 内移到启动器的权限设置，
 * 但值仍必须存在 DSH 自己的 DataStore / SharedPreferences 镜像里（引擎
 * 在 :engine 进程读取镜像）。启动器通过本 Provider 查询/修改。
 *
 * 安全：Provider 导出，但只接受 launcher 或 DSH 自己的 UID；其他应用抛
 * SecurityException。没有使用签名权限，因为启动器与 DSH 使用不同签名。
 */
class PlatformSettingsProvider : ContentProvider() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface PlatformSettingsEntryPoint {
        fun settings(): SettingsRepository
    }

    private val repo: SettingsRepository by lazy {
        val app = requireNotNull(context).applicationContext
        EntryPointAccessors.fromApplication(app, PlatformSettingsEntryPoint::class.java).settings()
    }

    override fun onCreate(): Boolean = true

    override fun getType(uri: Uri): String? = null

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor {
        requirePlatformCaller()
        if (uri.lastPathSegment == "exact_alarm") {
            // 由 DSH 自己判断（清单已声明 USE_EXACT_ALARM，Android 13+ 默认允许），
            // 启动器不能只查自己的 AlarmManager，否则会把 DSH 的权限误判成关闭。
            val on = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context?.getSystemService(AlarmManager::class.java)
                    ?.canScheduleExactAlarms() == true
            } else {
                true
            }
            return MatrixCursor(arrayOf("exact_alarm")).apply {
                addRow(arrayOf<Any?>(if (on) 1 else 0))
            }
        }
        val settings = runBlocking { repo.current() }
        return MatrixCursor(arrayOf("keep_alive", "supported")).apply {
            addRow(arrayOf<Any?>(if (settings.engineKeepAlive) 1 else 0, 1))
        }
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?,
    ): Int {
        requirePlatformCaller()
        val on = values?.getAsBoolean("keep_alive") ?: return 0
        runBlocking { repo.setEngineKeepAlive(on) }
        return 1
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? = throw UnsupportedOperationException("read/update only")

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException("read/update only")

    private fun requirePlatformCaller() {
        val uid = Binder.getCallingUid()
        if (uid == Process.myUid()) return
        val packages = requireNotNull(context).packageManager.getPackagesForUid(uid).orEmpty()
        if ("com.dsh.launcher" !in packages) {
            throw SecurityException("platform settings are launcher-only")
        }
    }
}
