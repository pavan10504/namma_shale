package com.example.namma_shale.ui.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import com.example.namma_shale.data.local.prefs.UserPreferencesRepository
import com.example.namma_shale.ui.navigation.Screen
import com.example.namma_shale.ui.theme.PoppinsFamily
import com.example.namma_shale.ui.theme.SplashGradient
import com.example.namma_shale.ui.theme.SplashGradientDark
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import kotlin.math.sin

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val userPrefs: UserPreferencesRepository
) : ViewModel() {
    suspend fun isUserLoggedIn(): Boolean {
        return userPrefs.userFlow.first() != null
    }
}

@Composable
fun SplashScreen(
    navController: NavController,
    viewModel: SplashViewModel = hiltViewModel()
) {
    val isDark = isSystemInDarkTheme()

    // Animations
    val iconScale = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val subtitleAlpha = remember { Animatable(0f) }
    val taglineAlpha = remember { Animatable(0f) }

    // Wave animation
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    // Floating dots
    val dotPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_phase"
    )

    LaunchedEffect(key1 = true) {
        iconScale.animateTo(
            targetValue = 1f,
            animationSpec = tween(700, easing = FastOutSlowInEasing)
        )
        titleAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(500, easing = EaseInOut)
        )
        subtitleAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(400, easing = EaseInOut)
        )
        taglineAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(400, easing = EaseInOut)
        )
        delay(1200)

        if (viewModel.isUserLoggedIn()) {
            navController.navigate(Screen.Dashboard.route) {
                popUpTo(Screen.Splash.route) { inclusive = true }
            }
        } else {
            navController.navigate(Screen.Login.route) {
                popUpTo(Screen.Splash.route) { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDark) SplashGradientDark else SplashGradient)
    ) {
        // Animated wave background at bottom
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val width = size.width
            val height = size.height

            // Draw floating particles/dots
            val particleColor = Color.White.copy(alpha = 0.08f)
            val particlePositions = listOf(
                Offset(width * 0.15f, height * (0.15f + dotPhase * 0.05f)),
                Offset(width * 0.85f, height * (0.25f - dotPhase * 0.04f)),
                Offset(width * 0.35f, height * (0.70f + dotPhase * 0.03f)),
                Offset(width * 0.75f, height * (0.65f - dotPhase * 0.06f)),
                Offset(width * 0.50f, height * (0.85f + dotPhase * 0.04f)),
                Offset(width * 0.20f, height * (0.45f - dotPhase * 0.03f)),
                Offset(width * 0.90f, height * (0.50f + dotPhase * 0.05f)),
            )
            particlePositions.forEachIndexed { index, pos ->
                val radius = if (index % 2 == 0) 4.dp.toPx() else 6.dp.toPx()
                drawCircle(particleColor, radius, pos)
            }

            // Draw subtle wave
            val wavePath = Path()
            val waveHeight = 30.dp.toPx()
            val waveY = height * 0.82f
            wavePath.moveTo(0f, waveY)
            for (x in 0..width.toInt()) {
                val y = waveY + sin((x.toFloat() / width * 4 * Math.PI + Math.toRadians(wavePhase.toDouble())).toFloat()) * waveHeight
                wavePath.lineTo(x.toFloat(), y)
            }
            wavePath.lineTo(width, height)
            wavePath.lineTo(0f, height)
            wavePath.close()

            drawPath(
                path = wavePath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.06f),
                        Color.White.copy(alpha = 0.02f)
                    ),
                    startY = waveY - waveHeight,
                    endY = height
                )
            )
        }

        // Main Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Icon/Logo area
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .scale(iconScale.value),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Outer glow ring
                    drawCircle(
                        color = Color.White.copy(alpha = 0.12f),
                        radius = 60.dp.toPx()
                    )
                    // Inner ring
                    drawCircle(
                        color = Color.White.copy(alpha = 0.08f),
                        radius = 48.dp.toPx()
                    )
                    // Center circle
                    drawCircle(
                        color = Color.White.copy(alpha = 0.15f),
                        radius = 36.dp.toPx()
                    )
                }
                // Book/Inventory Icon using text emoji since we can't import icons easily here
                Text(
                    text = "📋",
                    fontSize = 48.sp
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // App Name
            Text(
                text = "NAMMA SHAALE",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 32.sp,
                    letterSpacing = 3.sp
                ),
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(titleAlpha.value)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "INVENTORY",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Light,
                    fontSize = 18.sp,
                    letterSpacing = 8.sp
                ),
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.alpha(subtitleAlpha.value)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Divider line
            Box(
                modifier = Modifier
                    .width(60.dp)
                    .height(2.dp)
                    .alpha(subtitleAlpha.value)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.5f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Digital Asset Auditor",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp
                ),
                color = Color.White.copy(alpha = 0.5f),
                modifier = Modifier.alpha(taglineAlpha.value)
            )

            Text(
                text = "Every Asset, Every Child",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                ),
                color = Color.White.copy(alpha = 0.4f),
                modifier = Modifier.alpha(taglineAlpha.value)
            )
        }
    }
}
