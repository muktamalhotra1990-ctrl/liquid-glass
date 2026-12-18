package com.example.liquidtv

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.palette.graphics.Palette
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.delay

data class TvApp(
    val name: String,
    val packageName: String,
    val banner: Drawable,
    val accentColor: Color
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val installedApps = loadTvApps(this)
        setContent {
            LiquidGlassLauncher(apps = installedApps)
        }
    }
}

@Composable
fun LiquidGlassLauncher(apps: List<TvApp>) {
    val context = LocalContext.current
    var focusedApp by remember { mutableStateOf(apps.firstOrNull()) }
    var currentTime by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
        while (true) {
            currentTime = sdf.format(Date())
            delay(1000)
        }
    }

    val targetColor = focusedApp?.accentColor ?: Color(0xFF0A84FF)
    val liquidColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(durationMillis = 550),
        label = "liquidColor"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050508))
    ) {
        // Dynamic Liquid Ambient Glow Background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            liquidColor.copy(alpha = 0.55f),
                            liquidColor.copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        radius = 1300f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 48.dp, vertical = 36.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar with Liquid Glass clock pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Liquid TV",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.12f))
                        .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(50))
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = currentTime,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Top Shelf Liquid Glass Hero Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                liquidColor.copy(alpha = 0.32f),
                                Color.White.copy(alpha = 0.08f)
                            )
                        )
                    )
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.6f),
                                liquidColor.copy(alpha = 0.45f),
                                Color.White.copy(alpha = 0.1f)
                            )
                        ),
                        shape = RoundedCornerShape(32.dp)
                    )
                    .padding(36.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                Column {
                    Text(
                        text = focusedApp?.name ?: "Welcome",
                        color = Color.White,
                        fontSize = 46.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Press OK to launch • Liquid Glass shifts color automatically",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 18.sp
                    )
                }
            }

            // Bottom Floating Liquid Glass Dock
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.15f),
                                liquidColor.copy(alpha = 0.24f)
                            )
                        )
                    )
                    .border(
                        width = 1.2.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.55f),
                                liquidColor.copy(alpha = 0.4f)
                            )
                        ),
                        shape = RoundedCornerShape(28.dp)
                    )
                    .padding(vertical = 22.dp, horizontal = 24.dp)
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(apps) { app ->
                        LiquidAppTile(
                            app = app,
                            onFocused = { focusedApp = app },
                            onClick = { launchApp(context, app.packageName) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LiquidAppTile(
    app: TvApp,
    onFocused: () -> Unit,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.15f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "tileScale"
    )

    val borderColor = if (isFocused) Color.White.copy(alpha = 0.95f) else Color.White.copy(alpha = 0.16f)

    Box(
        modifier = Modifier
            .scale(scale)
            .size(width = 190.dp, height = 110.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(app.accentColor.copy(alpha = if (isFocused) 0.45f else 0.2f))
            .border(
                width = if (isFocused) 2.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(20.dp)
            )
            .onFocusChanged { state ->
                isFocused = state.isFocused
                if (state.isFocused) onFocused()
            }
            .focusable()
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        val bitmap = remember(app.banner) {
            app.banner.toBitmap(width = 320, height = 180).asImageBitmap()
        }
        Image(
            bitmap = bitmap,
            contentDescription = app.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

private fun loadTvApps(context: Context): List<TvApp> {
    val pm = context.packageManager
    val leanbackIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
    val mainIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

    val leanbackApps = pm.queryIntentActivities(leanbackIntent, PackageManager.MATCH_ALL)
    val sourceList = if (leanbackApps.isNotEmpty()) leanbackApps else pm.queryIntentActivities(mainIntent, PackageManager.MATCH_ALL)

    return sourceList
        .filter { it.activityInfo.packageName != context.packageName }
        .distinctBy { it.activityInfo.packageName }
        .map { info ->
            val name = info.loadLabel(pm).toString()
            val pkg = info.activityInfo.packageName
            val banner = info.activityInfo.loadBanner(pm) ?: info.loadIcon(pm)

            val bitmap = banner.toBitmap(width = 96, height = 96)
            val palette = Palette.from(bitmap).generate()
            val colorInt = palette.getVibrantColor(
                palette.getDominantColor(0xFF0A84FF.toInt())
            )

            TvApp(
                name = name,
                packageName = pkg,
                banner = banner,
                accentColor = Color(colorInt)
            )
        }.sortedBy { it.name }
}

private fun launchApp(context: Context, packageName: String) {
    val intent = context.packageManager.getLeanbackLaunchIntentForPackage(packageName)
        ?: context.packageManager.getLaunchIntentForPackage(packageName)
    intent?.let { context.startActivity(it) }
}
