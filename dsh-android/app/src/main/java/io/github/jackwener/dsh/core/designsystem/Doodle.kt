package io.github.jackwener.dsh.core.designsystem

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.jackwener.dsh.R

// 涂鸦DSH-Q25：纸面背景与手绘描边。
// 纸面是 libtv 生成后处理成的贴图（见 素材/scripts/process_assets.py），这里不再用代码画涂鸦；
// 原则不变——工作区内容永远在最上层，涂鸦只出现在页边留白和空会话的纸面上。

/**
 * 手绘描边：沿 [shape] 描一圈，再在旁边补一道更淡、略偏的「补笔」。
 * 两笔都是确定性的，不随帧变化；线宽 1.2dp，比原版发丝线更像铅笔稿。
 */
fun Modifier.doodleFrame(
    shape: Shape,
    stroke: Color,
    echo: Color = stroke.copy(alpha = stroke.alpha * 0.4f),
    width: Dp = 1.2.dp,
): Modifier = this.drawWithCache {
    val path = shape.toPath(size, layoutDirection, this)
    val w = width.toPx()
    val half = w / 2f
    val dx = 1.dp.toPx()
    val dy = -0.8.dp.toPx()
    onDrawBehind {
        // 第一笔：贴着形状描一圈，整体向内收半个线宽，避免被边界裁掉。
        translate(half, half) {
            scale((size.width - w) / size.width, (size.height - w) / size.height, Offset.Zero) {
                drawPath(path, stroke, style = Stroke(w, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
        // 补笔：更细更淡，整体偏一点点，像手绘时重描的那一笔。
        translate(half + dx, half + dy) {
            scale((size.width - w - dx) / size.width, (size.height - w + dy) / size.height, Offset.Zero) {
                drawPath(path, echo, style = Stroke(w * 0.7f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
    }
}

private fun Shape.toPath(size: Size, direction: LayoutDirection, density: Density): Path =
    when (val outline = createOutline(size, direction, density)) {
        is Outline.Rectangle -> Path().apply { addRect(outline.rect) }
        is Outline.Rounded -> Path().apply { addRoundRect(outline.roundRect) }
        is Outline.Generic -> outline.path
    }

/**
 * 涂鸦纸面卡片：软投影 + 裁形 + 不透明填充 + 手绘描边。
 * 顺序是「先底色、后描边」，手绘线一定盖在底色上；卡片不透明，不让下层内容透上来干扰阅读。
 */
@Composable
fun Modifier.doodleCard(
    shape: Shape,
    fill: Color,
    stroke: Color = LocalDoodleAccents.current.frame,
    echo: Color = stroke.copy(alpha = stroke.alpha * 0.4f),
    width: Dp = 1.2.dp,
    elevation: Dp = 6.dp,
): Modifier = this
    .shadow(elevation, shape, ambientColor = Color(0x14000000), spotColor = Color(0x14000000))
    .clip(shape).background(fill).doodleFrame(shape, stroke, echo, width)

/**
 * 涂鸦纸面：白天 / 夜晚各一张 1080×1080 的纸面贴图（纸色 + 纸纹 + 页边稀疏的手绘小元素），
 * 正中央约六成是干净的纸，内容压在上面。贴图放在 drawable-nodpi，按窗口大小整体缩放。
 *
 * 解码在首帧之前同步完成（约几十毫秒），启动画面会多停这一点时间，
 * 不会先闪一下纯色再跳出纸面；之后整张纸是一个独立图层，上层滚动不触发重绘。
 */
@Composable
fun DoodleBackdrop(modifier: Modifier = Modifier) {
    val c = Dsh.colors
    val context = LocalContext.current
    val res = if (c.isDark) R.drawable.paper_night else R.drawable.paper_day
    val paper = remember(res) { BitmapFactory.decodeResource(context.resources, res).asImageBitmap() }
    Box(modifier.fillMaxSize().background(c.bgBase)) {
        Image(
            bitmap = paper,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
    }
}
