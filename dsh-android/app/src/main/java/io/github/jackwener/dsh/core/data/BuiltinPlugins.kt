package io.github.jackwener.dsh.core.data

/**
 * 平台定制：dsh-base 随引擎内置的四个插件（子智能体 / 网页搜索与获取 / Agent 循环 / 终端）。
 *
 * 它们不需要安装，也不需要开关：引擎启动时就挂载。这里只保存用户对参数的覆盖值；
 * null = 沿用引擎/组合层默认值。App 在每次启动引擎前把这些覆盖写进
 * `$DSH_HOME/android/app-layer.patch.yml`（见 renderProfilePatch），由引擎在空闲时
 * 通过 profileFingerprint 自动重启生效。
 */
data class BuiltinOverrides(
    /** @deepseek-ai/dsh-subagent: maxDepth (default 1). */
    val subagentMaxDepth: Int? = null,
    /** @deepseek-ai/dsh-subagent: maxActiveSubagents (default 8). */
    val subagentMaxActive: Int? = null,
    /** @deepseek-ai/dsh-web: searchProvider (default deepseek-official on Android). */
    val webSearchProvider: String? = null,
    /** @deepseek-ai/dsh-web: fetchProvider (default http on Android). */
    val webFetchProvider: String? = null,
    /** @deepseek-ai/dsh-agent-loop: maxParallelToolCalls (default 10). */
    val agentLoopMaxParallel: Int? = null,
    /** @deepseek-ai/dsh-bash-sandbox: timeoutMs (default 60_000 on Android). */
    val shellTimeoutMs: Int? = null,
    /** @deepseek-ai/dsh-bash-sandbox: maxOutputBytes (default 64_000). */
    val shellMaxOutputBytes: Int? = null,
) {
    val isDefault: Boolean
        get() = subagentMaxDepth == null && subagentMaxActive == null &&
            webSearchProvider == null && webFetchProvider == null &&
            agentLoopMaxParallel == null && shellTimeoutMs == null && shellMaxOutputBytes == null

    companion object {
        const val DEFAULT_SUBAGENT_MAX_DEPTH = 1
        const val DEFAULT_SUBAGENT_MAX_ACTIVE = 8
        const val DEFAULT_WEB_SEARCH_PROVIDER = "deepseek-official"
        const val DEFAULT_WEB_FETCH_PROVIDER = "http"
        const val DEFAULT_AGENT_LOOP_MAX_PARALLEL = 10
        const val DEFAULT_SHELL_TIMEOUT_MS = 60_000
        const val DEFAULT_SHELL_MAX_OUTPUT_BYTES = 64_000

        /** Registered provider ids the mobile engine ships for the web seam. */
        val WEB_SEARCH_PROVIDERS = listOf("deepseek-official", "deepseek-search-api")
        val WEB_FETCH_PROVIDERS = listOf("http", "deepseek-fetch-api")
    }
}
