package com.lotion.testink.ink

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.BitmapFactory
import androidx.ink.brush.BrushCoat
import androidx.ink.brush.BrushFamily
import androidx.ink.brush.BrushPaint
import androidx.ink.brush.BrushTip
import androidx.ink.brush.ExperimentalInkCustomBrushApi

/**
 * 笔刷工厂类
 * 用于创建各种类型的笔刷，包括动画纹理笔刷
 */
object BrushFactory {

    /**
     * 创建通用动画纹理笔刷
     *
     * 演示纹理动画效果，可用于测试 textureAnimationProgress
     *
     * @param context 上下文
     * @param textureFileName assets/brush_textures 下的纹理文件名
     * @param animationFrames 动画帧数
     * @param animationRows 帧图集行数
     * @param animationColumns 帧图集列数
     * @param animationDurationMillis 动画周期（毫秒）
     * @param scaleX X轴缩放
     * @param scaleY Y轴缩放
     * @param color 笔刷颜色
     */
    @SuppressLint("RestrictedApi")
    @OptIn(ExperimentalInkCustomBrushApi::class)
    fun createAnimatedTextureBrush(
        context: Context,
        textureFileName: String,
        animationFrames: Int = 4,
        animationRows: Int = 2,
        animationColumns: Int = 2,
        animationDurationMillis: Long = 1000L,
        scaleX: Float = 1.5f,
        scaleY: Float = 1.5f,
        color: Int = 0xFF000000.toInt()
    ): BrushFamily {

        return BrushFamily.Builder()
            .setCoat(
                BrushCoat.Builder()
                    .setTip(
                        BrushTip.Builder()
                            .setScaleX(scaleX)
                            .setScaleY(scaleY)
                            // 关键：设置粒子间隙，STAMPING 模式需要
                            .setParticleGapDistanceScale(0.08f)
                            .build()
                    )
                    .setPaintPreferences(
                        listOf(
                            BrushPaint(
                                textureLayers = listOf(
                                    BrushPaint.TextureLayer(
                                        clientTextureId = textureFileName,
                                        sizeX = 32f,
                                        sizeY = 32f,
                                        // 动画配置
                                        animationFrames = animationFrames,
                                        animationRows = animationRows,
                                        animationColumns = animationColumns,
                                        animationDurationMillis = animationDurationMillis,
                                        // 关键：使用 STAMPING 模式才支持动画
                                        mapping = BrushPaint.TextureMapping.STAMPING,
                                        opacity = 0.9f,
                                        blendMode = BrushPaint.BlendMode.MODULATE
                                    )
                                )
                            )
                        )
                    )
                    .build()
            )
            .build()
    }

    /**
     * 创建简单纹理笔刷（无动画）
     *
     * @param context 上下文
     * @param textureFileName assets/brush_textures 下的纹理文件名
     * @param sizeX 纹理 X 尺寸
     * @param sizeY 纹理 Y 尺寸
     * @param color 笔刷颜色
     */
    @SuppressLint("RestrictedApi")
    @OptIn(ExperimentalInkCustomBrushApi::class)
    fun createSimpleTextureBrush(
        context: Context,
        textureFileName: String,
        sizeX: Float = 32f,
        sizeY: Float = 32f,
        color: Int = 0xFF000000.toInt()
    ): BrushFamily {


        return BrushFamily.Builder()
            .setCoat(
                BrushCoat.Builder()
                    .setTip(
                        BrushTip.Builder()
                            .setScaleX(1.0f)
                            .setScaleY(1.0f)
                            .setParticleGapDistanceScale(0.1f)
                            .build()
                    )
                    .setPaintPreferences(
                        listOf(
                            BrushPaint(
                                textureLayers = listOf(
                                    BrushPaint.TextureLayer(
                                        clientTextureId = textureFileName,
                                        sizeX = sizeX,
                                        sizeY = sizeY,
                                        opacity = 0.85f,
                                        // BUG: On Android 12, using BrushPaint.TextureMapping.STAMPING may cause rendering issues
                                        // 笔刷可能无法正常显示
                                        mapping = BrushPaint.TextureMapping.STAMPING,
                                        blendMode = BrushPaint.BlendMode.MODULATE
                                    )
                                )
                            )
                        )
                    )
                    .build()
            )
            .build()
    }

    /**
     * 创建默认笔刷（无纹理）
     */
    @SuppressLint("RestrictedApi")
    @OptIn(ExperimentalInkCustomBrushApi::class)
    fun createDefaultBrush(
        color: Int = 0xFF000000.toInt(),
        size: Float = 10f
    ): BrushFamily {
        return BrushFamily.Builder()
            .setCoat(
                BrushCoat.Builder()
                    .setTip(
                        BrushTip.Builder()
                            .setScaleX(size / 10f)
                            .setScaleY(size / 10f)
                            .build()
                    )
                    .build()
            )
            .build()
    }

    /**
     * 从 assets/brush_textures 加载纹理
     */
    private fun loadTextureFromAssets(context: Context, fileName: String) = try {
        val inputStream = context.assets.open("brush_textures/$fileName")
        val bitmap = BitmapFactory.decodeStream(inputStream)
        inputStream.close()
        bitmap
    } catch (e: Exception) {
        null
    }
}
