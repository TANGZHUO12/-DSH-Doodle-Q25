package io.github.jackwener.dsh.feature.settings

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.jackwener.dsh.R
import io.github.jackwener.dsh.core.data.BuiltinOverrides
import io.github.jackwener.dsh.core.designsystem.BtnSize
import io.github.jackwener.dsh.core.designsystem.BtnVariant
import io.github.jackwener.dsh.core.designsystem.DButton
import io.github.jackwener.dsh.core.designsystem.DInput
import io.github.jackwener.dsh.core.designsystem.Dsh
import io.github.jackwener.dsh.core.designsystem.DshType
import io.github.jackwener.dsh.core.designsystem.Segmented
import io.github.jackwener.dsh.core.designsystem.SettingsCard
import io.github.jackwener.dsh.core.designsystem.SettingsGroupTitle
import io.github.jackwener.dsh.core.designsystem.SettingsRow

/**
 * 平台定制：内置插件（对应桌面版「设置 → 插件 → 官方」里的四张卡）。
 *
 * dsh-base 在引擎启动时就挂载了子智能体、网页搜索与获取、Agent 循环、终端四条 row，
 * 手机上不需要安装也不需要开关。这里只暴露它们的运行参数，并把覆盖值写进
 * app-layer.patch.yml；引擎会在空闲时按 profileFingerprint 自动重启生效。
 */
@Composable
fun BuiltinPluginsSection(vm: SettingsViewModel) {
    val c = Dsh.colors
    val s by vm.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val b = s.builtin

    var depth by remember(b) { mutableStateOf(b.subagentMaxDepth?.toString().orEmpty()) }
    var active by remember(b) { mutableStateOf(b.subagentMaxActive?.toString().orEmpty()) }
    var loop by remember(b) { mutableStateOf(b.agentLoopMaxParallel?.toString().orEmpty()) }
    var timeout by remember(b) { mutableStateOf(b.shellTimeoutMs?.toString().orEmpty()) }
    var output by remember(b) { mutableStateOf(b.shellMaxOutputBytes?.toString().orEmpty()) }
    var searchIdx by remember(b) {
        mutableIntStateOf(when (b.webSearchProvider) {
            null -> 0
            "deepseek-official" -> 1
            "deepseek-search-api" -> 2
            else -> 0
        })
    }
    var fetchIdx by remember(b) {
        mutableIntStateOf(when (b.webFetchProvider) {
            null -> 0
            "http" -> 1
            "deepseek-fetch-api" -> 2
            else -> 0
        })
    }
    var error by remember { mutableStateOf<String?>(null) }

    val overriddenTag = stringResource(R.string.builtin_overridden)
    // 默认值已经写在说明里，只在用户覆盖过时补一个标记，避免“默认 1 · 默认”的重复。
    fun tag(overridden: Boolean) = if (overridden) " · $overriddenTag" else ""

    Column(Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.builtin_intro),
            Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            style = DshType.xs13,
            color = c.labelTertiary,
        )
        Spacer(Modifier.height(8.dp))

        SettingsGroupTitle(stringResource(R.string.builtin_subagent))
        SettingsCard {
            SettingsRow(
                stringResource(R.string.builtin_subagent_depth),
                "${stringResource(R.string.builtin_subagent_depth_desc)}${tag(b.subagentMaxDepth != null)}",
                divider = false, stacked = true,
            ) {
                DInput(depth, { depth = it }, placeholder = "1", keyboardType = KeyboardType.Number)
            }
            SettingsRow(
                stringResource(R.string.builtin_subagent_active),
                "${stringResource(R.string.builtin_subagent_active_desc)}${tag(b.subagentMaxActive != null)}",
                stacked = true,
            ) {
                DInput(active, { active = it }, placeholder = "8", keyboardType = KeyboardType.Number)
            }
        }

        SettingsGroupTitle(stringResource(R.string.builtin_web))
        SettingsCard {
            SettingsRow(
                stringResource(R.string.builtin_web_search),
                "${stringResource(R.string.builtin_web_default_hint)}${tag(b.webSearchProvider != null)}",
                divider = false, stacked = true,
            ) {
                Segmented(
                    listOf(
                        stringResource(R.string.builtin_web_search_default),
                        stringResource(R.string.builtin_web_search_official),
                        stringResource(R.string.builtin_web_search_api),
                    ),
                    searchIdx,
                    { searchIdx = it },
                )
            }
            SettingsRow(
                stringResource(R.string.builtin_web_fetch),
                "${stringResource(R.string.builtin_web_default_hint)}${tag(b.webFetchProvider != null)}",
                stacked = true,
            ) {
                Segmented(
                    listOf(
                        stringResource(R.string.builtin_web_fetch_default),
                        stringResource(R.string.builtin_web_fetch_local),
                        stringResource(R.string.builtin_web_fetch_api),
                    ),
                    fetchIdx,
                    { fetchIdx = it },
                )
            }
        }

        SettingsGroupTitle(stringResource(R.string.builtin_loop))
        SettingsCard {
            SettingsRow(
                stringResource(R.string.builtin_loop_parallel),
                "${stringResource(R.string.builtin_loop_parallel_desc)}${tag(b.agentLoopMaxParallel != null)}",
                divider = false, stacked = true,
            ) {
                DInput(loop, { loop = it }, placeholder = "10", keyboardType = KeyboardType.Number)
            }
        }

        SettingsGroupTitle(stringResource(R.string.builtin_shell))
        SettingsCard {
            SettingsRow(
                stringResource(R.string.builtin_shell_timeout),
                "${stringResource(R.string.builtin_shell_timeout_desc)}${tag(b.shellTimeoutMs != null)}",
                divider = false, stacked = true,
            ) {
                DInput(timeout, { timeout = it }, placeholder = "60000", keyboardType = KeyboardType.Number)
            }
            SettingsRow(
                stringResource(R.string.builtin_shell_output),
                "${stringResource(R.string.builtin_shell_output_desc)}${tag(b.shellMaxOutputBytes != null)}",
                stacked = true,
            ) {
                DInput(output, { output = it }, placeholder = "64000", keyboardType = KeyboardType.Number)
            }
        }

        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, Modifier.padding(horizontal = 4.dp), style = DshType.xs13, color = c.error)
        }

        Spacer(Modifier.height(20.dp))
        DButton(
            stringResource(R.string.builtin_save),
            {
                val parsed = runCatching {
                    fun Int?.sameAsDefault(default: Int): Int? = if (this == default) null else this
                    fun opt(text: String): Int? = text.trim().takeIf { it.isNotEmpty() }?.toInt()
                    val d = opt(depth)
                    val a = opt(active)
                    val l = opt(loop)
                    val t = opt(timeout)
                    val o = opt(output)
                    require(d == null || d in 0..32)
                    require(a == null || a in 1..64)
                    require(l == null || l in 1..64)
                    require(t == null || t in 1_000..3_600_000)
                    require(o == null || o in 1_024..1_048_576)
                    BuiltinOverrides(
                        subagentMaxDepth = d?.sameAsDefault(BuiltinOverrides.DEFAULT_SUBAGENT_MAX_DEPTH),
                        subagentMaxActive = a?.sameAsDefault(BuiltinOverrides.DEFAULT_SUBAGENT_MAX_ACTIVE),
                        // The Android deployment already pins deepseek-official / http: choosing them again is the default.
                        webSearchProvider = if (searchIdx == 2) "deepseek-search-api" else null,
                        webFetchProvider = if (fetchIdx == 2) "deepseek-fetch-api" else null,
                        agentLoopMaxParallel = l?.sameAsDefault(BuiltinOverrides.DEFAULT_AGENT_LOOP_MAX_PARALLEL),
                        shellTimeoutMs = t?.sameAsDefault(BuiltinOverrides.DEFAULT_SHELL_TIMEOUT_MS),
                        shellMaxOutputBytes = o?.sameAsDefault(BuiltinOverrides.DEFAULT_SHELL_MAX_OUTPUT_BYTES),
                    )
                }.getOrNull()
                if (parsed == null) {
                    error = context.getString(R.string.builtin_invalid)
                } else {
                    error = null
                    vm.setBuiltinOverrides(parsed)
                    Toast.makeText(context, R.string.builtin_saved, Toast.LENGTH_LONG).show()
                }
            },
            Modifier.fillMaxWidth(),
            size = BtnSize.Lg,
        )
        Box(Modifier.fillMaxWidth().padding(top = 4.dp), contentAlignment = Alignment.Center) {
            DButton(
                stringResource(R.string.builtin_reset_all),
                {
                    depth = ""; active = ""; loop = ""; timeout = ""; output = ""
                    searchIdx = 0; fetchIdx = 0
                    error = null
                    vm.setBuiltinOverrides(BuiltinOverrides())
                },
                variant = BtnVariant.Ghost,
                size = BtnSize.Md,
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}
