package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.GoldenRatioAmber
import com.example.ui.theme.HollowViolet
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ShokoEmerald
import com.example.ui.theme.SixEyesCyan

@DrawableRes
fun resolvePostDrawable(imageKey: String?): Int? = when (imageKey) {
    "tokyo_night" -> R.drawable.img_post_tokyo_night_1796067129737
    "jujutsu_shrine" -> R.drawable.img_post_jujutsu_shrine_1796067129733
    "ramen_shop" -> R.drawable.img_post_ramen_shop_1796067132839
    "sweets_cafe" -> R.drawable.img_post_sweets_cafe_1796067134527
    "cursed_domain" -> R.drawable.img_post_cursed_domain_1796067131563
    else -> null
}

val postScenePresets: List<Pair<String, String>> = listOf(
    "tokyo_night" to "Ночной Сибуя",
    "jujutsu_shrine" to "Святилище техникума",
    "ramen_shop" to "Раменная Токио",
    "sweets_cafe" to "Кафе с моти",
    "cursed_domain" to "Расширение Территории"
)

@Composable
fun PostVisualMedia(
    imageKey: String?,
    imageUri: String?,
    visualTheme: String,
    location: String,
    modifier: Modifier = Modifier,
    aspectRatio: Float = 4f / 3f
) {
    val drawableRes = resolvePostDrawable(imageKey)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(aspectRatio)
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianDeep)
    ) {
        when {
            !imageUri.isNullOrBlank() -> {
                AsyncImage(
                    model = imageUri,
                    contentDescription = location,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            drawableRes != null -> {
                Image(
                    painter = painterResource(id = drawableRes),
                    contentDescription = location,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            visualTheme == "ratio_73" -> {
                NanamiRatioPoster()
            }

            visualTheme == "rct_pulse" -> {
                ShokoMedicalPoster()
            }

            else -> {
                CursedEnergyQuotePoster(location = location)
            }
        }

        // Subtle cinematic vignette at bottom for depth
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            ObsidianDeep.copy(alpha = 0.55f)
                        )
                    )
                )
        )
    }
}

@Composable
private fun NanamiRatioPoster() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF1A140B), Color(0xFF0E131A), Color(0xFF231808))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val splitX = size.width * 0.7f
            // Subtle architectural grid
            for (i in 1..9) {
                val x = size.width * (i / 10f)
                drawLine(
                    color = GoldenRatioAmber.copy(alpha = if (i == 7) 0.85f else 0.12f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = if (i == 7) 3.dp.toPx() else 1.dp.toPx()
                )
            }
            // Golden 7:3 target crosshair
            drawCircle(
                color = GoldenRatioAmber.copy(alpha = 0.35f),
                radius = size.minDimension * 0.24f,
                center = Offset(splitX, size.height * 0.5f),
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
                color = GoldenRatioAmber,
                radius = 6.dp.toPx(),
                center = Offset(splitX, size.height * 0.5f)
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "RATIO TECHNIQUE · 7:3",
                style = MaterialTheme.typography.labelMedium,
                color = GoldenRatioAmber
            )
            Text(
                text = "18:00",
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 42.sp),
                color = Color.White
            )
            Text(
                text = "ОФИЦИАЛЬНОЕ ОКОНЧАНИЕ\nРАБОЧЕГО ДНЯ",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFFD6D3D1)
            )
        }
    }
}

@Composable
private fun ShokoMedicalPoster() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF071B18), Color(0xFF0B1120), Color(0xFF0A2420))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val midY = size.height * 0.62f
            val ecg = Path().apply {
                moveTo(0f, midY)
                lineTo(size.width * 0.22f, midY)
                lineTo(size.width * 0.28f, midY - size.height * 0.08f)
                lineTo(size.width * 0.34f, midY + size.height * 0.14f)
                lineTo(size.width * 0.42f, midY - size.height * 0.26f)
                lineTo(size.width * 0.49f, midY + size.height * 0.16f)
                lineTo(size.width * 0.55f, midY)
                lineTo(size.width, midY)
            }
            drawPath(
                path = ecg,
                color = ShokoEmerald.copy(alpha = 0.85f),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "● RCT INFIRMARY LOG",
                    style = MaterialTheme.typography.labelMedium,
                    color = ShokoEmerald
                )
            }
            Text(
                text = "МЕДБЛОК ТОКИО",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Text(
                text = "Статус: Обратная техника активна · Кофеин: 92%",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFA7F3D0)
            )
        }
    }
}

@Composable
private fun CursedEnergyQuotePoster(location: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF150E2A), Color(0xFF0A1628), Color(0xFF0B0B14))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(SixEyesCyan.copy(alpha = 0.25f), Color.Transparent)
                ),
                radius = size.minDimension * 0.55f,
                center = Offset(size.width * 0.25f, size.height * 0.3f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(HollowViolet.copy(alpha = 0.28f), Color.Transparent)
                ),
                radius = size.minDimension * 0.6f,
                center = Offset(size.width * 0.78f, size.height * 0.72f)
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "✦ STARGRAM TOKYO",
                style = MaterialTheme.typography.labelMedium,
                color = SixEyesCyan
            )
            Text(
                text = location,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}
