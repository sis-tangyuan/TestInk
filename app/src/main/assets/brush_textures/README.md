# Brush Textures 纹理说明

## 目录结构
```
app/src/main/assets/brush_textures/
├── circle_medium.png      # 圆形纹理（动画帧图集）
├── texture_1.png          # 其他纹理...
└── ...
```

## 动画纹理格式

对于动画纹理笔刷，纹理图需要是帧图集格式：

### 示例：4帧动画 (2x2 网格)
```
+----+----+
| F1 | F2 |
+----+----+
| F3 | F4 |
+----+----+
```

- `animationFrames = 4`  (总帧数)
- `animationRows = 2`     (行数)
- `animationColumns = 2`  (列数)

### 纹理要求
- 格式：PNG（带透明通道）
- 建议尺寸：64x64、128x128 或 256x256 像素
- 帧图集：所有帧排列成网格，每帧大小相同

## 简单纹理格式

对于非动画纹理，使用单个图片即可。

### 纹理要求
- 格式：PNG（带透明通道）
- 建议尺寸：32x32、64x64 或 128x128 像素
- 内容：可以是圆形、方形、自定义形状等

## 示例纹理创建

可以使用以下方法创建纹理：

1. **Photoshop/GIMP**：创建带透明背景的图片
2. **Android Asset Studio**：在线生成图标
3. **代码生成**：使用 Canvas 绘制

### 圆形纹理示例（代码生成）
```kotlin
fun createCircleTexture(size: Int = 64): Bitmap {
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint().apply {
        color = Color.WHITE
        isAntiAlias = true
    }
    canvas.drawCircle(size / 2f, size / 2f, size / 2f * 0.9f, paint)
    return bitmap
}
```
