package com.lotion.testink

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.ink.brush.Brush
import androidx.ink.brush.ExperimentalInkCustomBrushApi
import androidx.ink.brush.compose.createWithComposeColor
import androidx.ink.strokes.Stroke
import com.lotion.testink.ink.BrushFactory
import com.lotion.testink.ink.InkCanvas

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InkDrawingScreen()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalInkCustomBrushApi::class)
@Composable
fun InkDrawingScreen() {
    val context = LocalContext.current

    // 笔刷属性状态
    var brushSize by remember { mutableStateOf(15f) }
    var brushColor by remember { mutableStateOf(0xFF2196F3.toInt()) }

    // 笔刷类型：0=默认，1=动画纹理，2=简单纹理
    var brushType by remember { mutableStateOf(0) }

    // 完成的笔画
    var finishedStrokes by remember { mutableStateOf<List<Stroke>>(emptyList()) }

    // 当前笔刷家族
    val brushFamily = remember(brushType, brushSize) {
        when (brushType) {
            1 -> BrushFactory.createAnimatedTextureBrush(
                context = context,
                textureFileName = "circle_medium.png",
                animationFrames = 4,
                animationRows = 2,
                animationColumns = 2,
                animationDurationMillis = 800L,
                scaleX = brushSize / 10f,
                scaleY = brushSize / 10f
            )
            2 -> BrushFactory.createSimpleTextureBrush(
                context = context,
                textureFileName = "circle_medium.png",
                sizeX = brushSize * 2,
                sizeY = brushSize * 2
            )
            else -> BrushFactory.createSimpleTextureBrush(
                context = context,
                textureFileName = "circle_medium.png",
                sizeX = brushSize * 2,
                sizeY = brushSize * 2
            )
        }
    }

    // 当前笔刷
    val currentBrush = remember(brushFamily, brushSize, brushColor) {
        Brush.createWithComposeColor(
            family = brushFamily,
            size = brushSize,
            color = Color.Red,
            epsilon = 0.1f
        )
    }

    // 获取下一个笔刷（用于连续绘制）
    val getNextBrush: () -> Brush = {
        Brush.createWithComposeColor(
            family = brushFamily,
            size = brushSize,
            color = Color.Red,
            epsilon = 0.1f
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ink 绘制 Demo") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 控制面板
            ControlPanel(
                brushSize = brushSize,
                onSizeChange = { brushSize = it },
                brushColor = brushColor,
                onColorChange = { brushColor = it },
                brushType = brushType,
                onBrushTypeChange = { brushType = it },
                onClear = { finishedStrokes = emptyList() }
            )

            // 绘制区域
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                InkCanvas(
                    currentBrush = currentBrush,
                    finishedStrokes = finishedStrokes,
                    onStrokesFinished = { newStrokes ->
                        finishedStrokes = finishedStrokes + newStrokes
                    },
                    onGetNextBrush = getNextBrush,
                    modifier = Modifier.fillMaxSize(),
                    backgroundColor = Color.White,
                    textureAnimationProgress = 0f
                )
            }
        }
    }
}

@Composable
fun ControlPanel(
    brushSize: Float,
    onSizeChange: (Float) -> Unit,
    brushColor: Int,
    onColorChange: (Int) -> Unit,
    brushType: Int,
    onBrushTypeChange: (Int) -> Unit,
    onClear: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 笔刷类型选择
        Text(
            text = "笔刷类型",
            style = MaterialTheme.typography.labelMedium
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BrushTypeButton(
                text = "默认",
                selected = brushType == 0,
                onClick = { onBrushTypeChange(0) }
            )
            BrushTypeButton(
                text = "动画纹理",
                selected = brushType == 1,
                onClick = { onBrushTypeChange(1) }
            )
            BrushTypeButton(
                text = "简单纹理",
                selected = brushType == 2,
                onClick = { onBrushTypeChange(2) }
            )
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = onClear,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("清除")
            }
        }

        // 笔刷大小
        Text(
            text = "笔刷大小: ${brushSize.toInt()}",
            style = MaterialTheme.typography.labelMedium
        )
        Slider(
            value = brushSize,
            onValueChange = onSizeChange,
            valueRange = 5f..50f,
            modifier = Modifier.fillMaxWidth()
        )

        // 颜色选择
        Text(
            text = "笔刷颜色",
            style = MaterialTheme.typography.labelMedium
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ColorButton(
                color = 0xFF2196F3.toInt(), // Blue
                selected = brushColor == 0xFF2196F3.toInt(),
                onClick = { onColorChange(0xFF2196F3.toInt()) }
            )
            ColorButton(
                color = 0xFFF44336.toInt(), // Red
                selected = brushColor == 0xFFF44336.toInt(),
                onClick = { onColorChange(0xFFF44336.toInt()) }
            )
            ColorButton(
                color = 0xFF4CAF50.toInt(), // Green
                selected = brushColor == 0xFF4CAF50.toInt(),
                onClick = { onColorChange(0xFF4CAF50.toInt()) }
            )
            ColorButton(
                color = 0xFFFF9800.toInt(), // Orange
                selected = brushColor == 0xFFFF9800.toInt(),
                onClick = { onColorChange(0xFFFF9800.toInt()) }
            )
            ColorButton(
                color = 0xFF9C27B0.toInt(), // Purple
                selected = brushColor == 0xFF9C27B0.toInt(),
                onClick = { onColorChange(0xFF9C27B0.toInt()) }
            )
            ColorButton(
                color = 0xFF000000.toInt(), // Black
                selected = brushColor == 0xFF000000.toInt(),
                onClick = { onColorChange(0xFF000000.toInt()) }
            )
        }
    }
}

@Composable
fun BrushTypeButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected)
                MaterialTheme.colorScheme.primary
            else
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Text(text)
    }
}

@Composable
fun ColorButton(
    color: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .width(40.dp)
            .height(40.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(color)
        ),
        elevation = if (selected)
            ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
        else
            ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
    ) {
        if (selected) {
            Text("✓", color = Color.White)
        }
    }
}
