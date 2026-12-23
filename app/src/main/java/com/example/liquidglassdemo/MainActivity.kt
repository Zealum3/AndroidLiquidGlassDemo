package com.example.liquidglassdemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.BackdropEffectScope
import com.kyant.backdrop.LayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.rememberLayerBackdrop

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                LiquidButtonsDemo()
            }
        }
    }
}

private enum class GlassPreset(val title: String) {
    FROST("Frost Blur"),
    LENS("Lens Refraction"),
    ABERRATION("Chromatic Lens"),
    TINTED("Cyan Tint")
}

@Composable
private fun LiquidButtonsDemo() {
    val backdrop = rememberLayerBackdrop()
    var lastClicked by remember { mutableStateOf("Нажмите любую кнопку") }

    Box(modifier = Modifier.fillMaxSize()) {
        // Контрастный фон, чтобы было видно преломление и размытие
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFFFF5F6D),
                            Color(0xFFFFC371),
                            Color(0xFF36D1DC),
                            Color(0xFF5B86E5)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = lastClicked,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium
            )

            GlassPreset.entries.forEach { preset ->
                LiquidButton(
                    text = preset.title,
                    backdrop = backdrop,
                    preset = preset,
                    onClick = { lastClicked = "Нажато: ${preset.title}" }
                )
            }
        }
    }
}

@Composable
private fun LiquidButton(
    text: String,
    backdrop: LayerBackdrop,
    preset: GlassPreset,
    onClick: () -> Unit,
    shape: Shape = RoundedCornerShape(24.dp)
) {
    val effects: BackdropEffectScope.() -> Unit = when (preset) {
        GlassPreset.FROST -> {
            {
                vibrancy()
                blur(14.dp.toPx())
            }
        }
        GlassPreset.LENS -> {
            {
                vibrancy()
                blur(8.dp.toPx())
                lens(
                    refractionHeight = 20.dp.toPx(),
                    refractionAmount = 28.dp.toPx(),
                    chromaticAberration = false
                )
            }
        }
        GlassPreset.ABERRATION -> {
            {
                vibrancy()
                blur(10.dp.toPx())
                lens(
                    refractionHeight = 24.dp.toPx(),
                    refractionAmount = 34.dp.toPx(),
                    chromaticAberration = true
                )
            }
        }
        GlassPreset.TINTED -> {
            {
                vibrancy()
                blur(12.dp.toPx())
            }
        }
    }

    val tint = if (preset == GlassPreset.TINTED) {
        Color(0xFF00E5FF).copy(alpha = 0.22f)
    } else {
        Color.White.copy(alpha = 0.16f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .drawBackdrop(
                backdrop = backdrop,
                shape = { shape },
                effects = effects,
                onDrawSurface = {
                    drawRect(tint)
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = Color.White)
    }
}

