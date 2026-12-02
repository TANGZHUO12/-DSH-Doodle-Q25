package io.github.jackwener.dsh.core.designsystem

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Ported from DeepSeek Harness ui-theme design-platform.css (docs/design-tokens.md).

/** The DSH alias palette. Feature code reads these through [Dsh.colors]; M3 roles are derived from them. */
@Immutable
data class DshColors(
    val isDark: Boolean,
    // labels
    val labelPrimary: Color,
    val labelSecondary: Color,
    val labelTertiary: Color,
    val labelCaption: Color,
    val labelDimmed: Color,
    val labelOnPrimary: Color,
    val labelShimmer: Color,
    val deepDiving: Color,
    val deepDivingShimmer: Color,
    val link: Color,
    val menuIcon: Color,
    // surfaces
    val bgBase: Color,
    val bgLayer1: Color,
    val bgLayer2: Color,
    val bgLayer3: Color,
    val bgModule: Color,
    val bgSkeleton: Color,
    val sidebar: Color,
    val sidebarActive: Color,
    val bubble: Color,
    val inputMajor: Color,
    val selector: Color,
    val codeBlock: Color,
    val codeBanner: Color,
    val inlineCode: Color,
    val menuFill: Color,
    /** Near-opaque fill for dialogs / sheets: glass behind, but text must stay readable. */
    val dialogFill: Color,
    val toastBg: Color,
    // borders
    val borderL1: Color,
    val borderL2: Color,
    val borderL3: Color,
    val borderL4: Color,
    // brand / buttons / interaction
    val brandPrimary: Color,
    val buttonPrimaryDimmed: Color,
    val info: Color,
    /** Fill of the send button: themes may give it their own material colour. */
    val sendAction: Color,
    /** Content colour on [sendAction] (arrow / stop square). */
    val onSendAction: Color,
    val floating: Color,
    val hover: Color,
    val pressed: Color,
    val hoverSolid: Color,
    val hoverDanger: Color,
    val switchThumbOff: Color,
    val business: Color,
    val businessTertiary: Color,
    // status
    val error: Color,
    val errorSecondary: Color,
    val success: Color,
    val successSecondary: Color,
    val successTertiary: Color,
    val warn: Color,
    val warnSecondary: Color,
    val warnLabel: Color,
    val warnTertiary: Color,
    val amber: Color,
    val idle: Color,
    val diffAdded: Color,
    val diffDeleted: Color,
    val scrim: Color,
    // trajectory kinds (dsh context-meter segment colors)
    val kindSystem: Color,
    val kindTools: Color,
    val kindMessages: Color,
)

/**
 * 涂鸦主题的画笔色：只给 [DoodleBackdrop] 的涂鸦元素、手绘描边和少量点缀用。
 * 正文、按钮、状态色仍走 [DshColors]，保证工作区内容不被点缀色干扰。
 */
@Immutable
data class DoodleAccents(
    /** 手绘线条的墨色。 */
    val ink: Color,
    val cobalt: Color,
    val mint: Color,
    val coral: Color,
    val mustard: Color,
    val sage: Color,
    val lavender: Color,
    /** 卡片、输入框等主表面的手绘描边。 */
    val frame: Color,
    /** 描边旁那道稍偏的「补笔」，比 [frame] 更淡。 */
    val frameEcho: Color,
    /** 纸面上彩色涂鸦小元素的透明度。 */
    val doodle: Float,
    /** 纸面上墨色小元素的透明度（墨色最重，所以更淡）。 */
    val inkDoodle: Float,
)

/**
 * 白天 · 素纸涂鸦：暖白纸面 + 墨色文字。
 *
 * 与涂鸦OS（Q25 桌面）的浅色纸同源（纸面贴图中心约 #EBE6E0、墨色 #1F2328），
 * 钴蓝作为品牌/操作色延续 DSH 的蓝；珊瑚、芥黄、薄荷、鼠尾草、雾紫只做点缀。
 */
val DayDoodleDsh = DshColors(
    isDark = false,
    labelPrimary = Color(0xFF1F2328), labelSecondary = Color(0xFF5D646E), labelTertiary = Color(0xFF848B95), labelCaption = Color(0xFFA6ABB3),
    labelDimmed = Color(0xFFDAD6CD), labelOnPrimary = Color(0xFFFBF9F4), labelShimmer = Color(0x40000000),
    deepDiving = Color(0xFF3F7FB8), deepDivingShimmer = Color(0xFF2F6699), link = Color(0xFF3B74A8), menuIcon = Color(0xFF3A4048),
    bgBase = Color(0xFFEBE6E0), bgLayer1 = Color(0xFFF7F4EE), bgLayer2 = Color(0xFFFBF9F4), bgLayer3 = Color(0xFFF1EDE5),
    bgModule = Color(0xFFF1EDE5), bgSkeleton = Color(0x0A000000), sidebar = Color(0xFFF3F0E9), sidebarActive = Color(0xFFE6E1D8),
    bubble = Color(0xFFDFE8F0), inputMajor = Color(0xFFFDFCF8), selector = Color(0xFFE9E4DB),
    codeBlock = Color(0xFFF3F0E9), codeBanner = Color(0xFFF3F0E9), inlineCode = Color(0xFFEDE9E1), menuFill = Color(0xFAFBF9F4),
    dialogFill = Color(0xFFFBF9F4),
    toastBg = Color(0xFF2B3038),
    // 手绘描边比原版的发丝线更「看得见」：墨色 14%–24%。
    borderL1 = Color(0x241F2328), borderL2 = Color(0x301F2328), borderL3 = Color(0x3D1F2328), borderL4 = Color(0x4D1F2328),
    brandPrimary = Color(0xFF1F2328), buttonPrimaryDimmed = Color(0xFFE4DFD5), info = Color(0xFF3B74A8), sendAction = Color(0xFF3B74A8),
    onSendAction = Color(0xFFFBF9F4), floating = Color(0xFFFDFCF8),
    hover = Color(0x0F1F2328), pressed = Color(0x1A1F2328), hoverSolid = Color(0xFFE9E4DB), hoverDanger = Color(0x14D96B4B),
    switchThumbOff = Color(0xFFFFFFFF), business = Color(0xFF3B74A8), businessTertiary = Color(0xFFE3EBF3),
    error = Color(0xFFCF6A55), errorSecondary = Color(0xFFDC8672), success = Color(0xFF5E9A7E), successSecondary = Color(0xFF7CB294),
    successTertiary = Color(0xFFE5EDE6), warn = Color(0xFFC9973A), warnSecondary = Color(0xFFD4A650), warnLabel = Color(0xFFA87C2C),
    warnTertiary = Color(0xFFF6EDD9), amber = Color(0xFFA87C2C), idle = Color(0xFFCCC8BF),
    diffAdded = Color(0x1A5E9A7E), diffDeleted = Color(0x1ACF6A55), scrim = Color(0x521F2328),
    kindSystem = Color(0xFF848B95), kindTools = Color(0xFF9A86BE), kindMessages = Color(0xFF4E86B8),
)

/**
 * 夜晚 · 炭纸涂鸦：深炭底 + 暖白文字。
 *
 * 与涂鸦OS 的暗色壁纸同调（炭纸 #292B30 一带），卡片比纸亮一档才浮得起来；点缀色提亮一档以在深底上成立，
 * 但饱和度压住，长时间读写不刺眼。
 */
val NightDoodleDsh = DshColors(
    isDark = true,
    labelPrimary = Color(0xFFF0EDE6), labelSecondary = Color(0xFFAFB5BE), labelTertiary = Color(0xFF888F99), labelCaption = Color(0xFF69707A),
    labelDimmed = Color(0xFF4A4F59), labelOnPrimary = Color(0xFF1A1E24), labelShimmer = Color(0x73FFFFFF),
    deepDiving = Color(0xFF7BADD6), deepDivingShimmer = Color(0xFF98C4E6), link = Color(0xFF7BADD6), menuIcon = Color(0xFFE4E0D8),
    bgBase = Color(0xFF292B30), bgLayer1 = Color(0xFF2E3137), bgLayer2 = Color(0xFF343840), bgLayer3 = Color(0xFF3C414A),
    bgModule = Color(0xFF3C414A), bgSkeleton = Color(0x14FFFFFF), sidebar = Color(0xFF25282E), sidebarActive = Color(0xFF3C414A),
    bubble = Color(0xFF2D3944), inputMajor = Color(0xFF343840), selector = Color(0xFF3C414A),
    codeBlock = Color(0xFF22252B), codeBanner = Color(0xFF343840), inlineCode = Color(0xFF2E3137), menuFill = Color(0xFA343840),
    dialogFill = Color(0xFF343840),
    toastBg = Color(0xFF40464F),
    borderL1 = Color(0x14FFFFFF), borderL2 = Color(0x1FFFFFFF), borderL3 = Color(0x2BFFFFFF), borderL4 = Color(0x3BFFFFFF),
    brandPrimary = Color(0xFFF0EDE6), buttonPrimaryDimmed = Color(0xFF3C414A), info = Color(0xFF7BADD6), sendAction = Color(0xFF7BADD6),
    onSendAction = Color(0xFF11151A), floating = Color(0xFF343840),
    hover = Color(0x0DFFFFFF), pressed = Color(0x17FFFFFF), hoverSolid = Color(0xFF3C414A), hoverDanger = Color(0x26E68364),
    switchThumbOff = Color(0xFF9EA4AD), business = Color(0xFF7BADD6), businessTertiary = Color(0xFF22323F),
    error = Color(0xFFE68364), errorSecondary = Color(0xFFE68364), success = Color(0xFF56B89A), successSecondary = Color(0xFF74C9AE),
    successTertiary = Color(0xFF1F2F2A), warn = Color(0xFFE8BE5A), warnSecondary = Color(0xFFEFCB78), warnLabel = Color(0xFFCFA855),
    warnTertiary = Color(0xFF2E281F), amber = Color(0xFFCFA855), idle = Color(0xFF4C525C),
    diffAdded = Color(0x1F56B89A), diffDeleted = Color(0x1FE68364), scrim = Color(0x80000000),
    kindSystem = Color(0xFF888F99), kindTools = Color(0xFFAB9CD1), kindMessages = Color(0xFF6E9FD0),
)

val DayDoodleAccents = DoodleAccents(
    ink = Color(0xFF1F2328), cobalt = Color(0xFF3B74A8), mint = Color(0xFF3E8F86), coral = Color(0xFFD98B78),
    mustard = Color(0xFFCDA253), sage = Color(0xFF93AB86), lavender = Color(0xFFA08FBE),
    frame = Color(0x8C1F2328), frameEcho = Color(0x331F2328),
    doodle = 0.24f, inkDoodle = 0.17f,
)

val NightDoodleAccents = DoodleAccents(
    ink = Color(0xFFF0EDE6), cobalt = Color(0xFF7BADD6), mint = Color(0xFF6FB3A6), coral = Color(0xFFDE927D),
    mustard = Color(0xFFD9B263), sage = Color(0xFF97B68C), lavender = Color(0xFFAC9DD0),
    frame = Color(0x73F0EDE6), frameEcho = Color(0x29F0EDE6),
    doodle = 0.27f, inkDoodle = 0.16f,
)

internal fun schemeOf(c: DshColors) = if (c.isDark) darkColorScheme(
    primary = c.brandPrimary, onPrimary = c.labelOnPrimary, primaryContainer = c.buttonPrimaryDimmed, onPrimaryContainer = c.labelPrimary,
    secondary = c.business, onSecondary = c.labelOnPrimary, secondaryContainer = c.businessTertiary, onSecondaryContainer = c.labelPrimary,
    tertiary = Color(0xFF5686FE), background = c.bgBase, onBackground = c.labelPrimary, surface = c.bgBase, onSurface = c.labelPrimary,
    onSurfaceVariant = c.labelSecondary, surfaceDim = c.sidebar, surfaceContainerLowest = c.bgBase, surfaceContainerLow = c.bgLayer1,
    surfaceContainer = c.bgLayer2, surfaceContainerHigh = c.bgLayer3, surfaceContainerHighest = c.bgModule, surfaceVariant = c.hoverSolid,
    inverseSurface = c.toastBg, inverseOnSurface = Color.White, inversePrimary = Color(0xFF4176E6), outline = c.borderL4, outlineVariant = c.borderL2,
    error = c.error, onError = c.labelOnPrimary, errorContainer = Color(0xFF570C0C), onErrorContainer = Color(0xFFFEE2E2), scrim = c.scrim,
    surfaceTint = Color.Transparent,
) else lightColorScheme(
    primary = c.brandPrimary, onPrimary = c.labelOnPrimary, primaryContainer = c.buttonPrimaryDimmed, onPrimaryContainer = c.labelPrimary,
    secondary = c.business, onSecondary = Color.White, secondaryContainer = c.businessTertiary, onSecondaryContainer = Color(0xFF0E3074),
    tertiary = Color(0xFF4176E6), background = c.bgBase, onBackground = c.labelPrimary, surface = c.bgBase, onSurface = c.labelPrimary,
    onSurfaceVariant = c.labelSecondary, surfaceDim = c.sidebar, surfaceContainerLowest = c.bgBase, surfaceContainerLow = c.bgLayer1,
    surfaceContainer = c.bgLayer2, surfaceContainerHigh = c.bgLayer3, surfaceContainerHighest = c.bgModule, surfaceVariant = c.hoverSolid,
    inverseSurface = c.toastBg, inverseOnSurface = Color.White, inversePrimary = Color(0xFF7AAAFF), outline = c.borderL4, outlineVariant = c.borderL2,
    error = c.error, onError = Color.White, errorContainer = Color(0xFFFEE2E2), onErrorContainer = Color(0xFF7F1D1D), scrim = c.scrim,
    surfaceTint = Color.Transparent,
)

val LocalDshColors = staticCompositionLocalOf { DayDoodleDsh }

val LocalDoodleAccents = staticCompositionLocalOf { DayDoodleAccents }
