package com.lotion.testink.ink

import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.ink.authoring.compose.InProgressStrokes
import androidx.ink.brush.Brush
import androidx.ink.brush.ExperimentalInkCustomBrushApi
import androidx.ink.rendering.android.canvas.CanvasStrokeRenderer
import androidx.ink.strokes.Stroke

/**
 * 笔刷属性
 */
data class BrushAttributes(
    val color: Int = 0xFF000000.toInt(),
    val size: Float = 10f,
    val epsilon: Float = 0.1f
)

/**
 * Ink 绘制画布组件
 *
 * @param currentBrush 当前笔刷
 * @param finishedStrokes 已完成的笔画列表
 * @param onStrokesFinished 笔画完成回调
 * @param onGetNextBrush 获取下一个笔刷的回调
 * @param modifier 修饰符
 */
@OptIn(ExperimentalInkCustomBrushApi::class)
@Composable
fun InkCanvas(
    currentBrush: Brush,
    finishedStrokes: List<Stroke>,
    onStrokesFinished: (List<Stroke>) -> Unit,
    onGetNextBrush: () -> Brush,
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color.White,
    textureAnimationProgress: Float = 0f
) {
    val canvasStrokeRenderer = remember { CanvasStrokeRenderer.create() }

    Box(modifier = modifier.fillMaxSize()) {
        // 渲染已完成的笔画
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            // 绘制背景
            drawRect(backgroundColor)

            // 绘制已完成的笔画
            finishedStrokes.forEach { stroke ->
                canvasStrokeRenderer.draw(
                    canvas = this.drawContext.canvas.nativeCanvas,
                    stroke = stroke,
                    strokeToScreenTransform = Matrix(),
                    textureAnimationProgress = textureAnimationProgress
                )
            }
        }

        // 湿墨层（实时绘制）
        InProgressStrokes(
            defaultBrush = currentBrush,
            nextBrush = onGetNextBrush
        ) { strokes ->
            onStrokesFinished(strokes)
        }
    }
}

/**
 * 将内容绘制到画布上（可用于绘制背景图等）
 */
private fun drawIntoCanvas(
    nativeCanvas: android.graphics.Canvas,
    width: Float,
    height: Float,
    backgroundColor: Int
) {
    nativeCanvas.drawRect(
        RectF(0f, 0f, width, height),
        Paint().apply {
            color = backgroundColor
        }
    )
}
