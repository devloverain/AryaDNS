package com.example.aryadns

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.aryadns.ui.theme.AryaDNSTheme
import com.example.aryadns.ui.theme.GreenAccent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            AryaDNSTheme {
                SplashScreen {
                    startActivity(Intent(this@SplashActivity, MainActivity::class.java))
                    finish()
                }
            }
        }
    }
}

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    val context = LocalContext.current
    val view = LocalView.current
    val window = (context as? android.app.Activity)?.window

    var progress by remember { mutableStateOf(0f) }
    var contentAlpha by remember { mutableStateOf(0f) }
    var isInitialPhase by remember { mutableStateOf(true) }
    
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 5000, easing = LinearEasing),
        label = "Progress"
    )

    val alpha by animateFloatAsState(
        targetValue = contentAlpha,
        animationSpec = tween(durationMillis = 1000),
        label = "FadeIn"
    )

    val systemBarColor by animateColorAsState(
        targetValue = if (isInitialPhase) Color.Black else Color.Transparent,
        animationSpec = tween(durationMillis = 1000),
        label = "SystemBarColor"
    )

    var dots by remember { mutableStateOf("") }
    
    LaunchedEffect(Unit) {
        progress = 1f
        contentAlpha = 1f
        
        launch {
            delay(1000)
            isInitialPhase = false
        }

        // Dot animation loop
        launch {
            while (true) {
                dots = ""
                delay(500)
                dots = "."
                delay(500)
                dots = ".."
                delay(500)
                dots = "..."
                delay(500)
            }
        }

        delay(5000)
        onTimeout()
    }

    SideEffect {
        window?.let { w ->
            w.statusBarColor = systemBarColor.toArgb()
            w.navigationBarColor = systemBarColor.toArgb()
            
            val controller = WindowCompat.getInsetsController(w, view)
            if (isInitialPhase) {
                controller.hide(WindowInsetsCompat.Type.statusBars())
            } else {
                controller.show(WindowInsetsCompat.Type.statusBars())
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Black
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    this.alpha = alpha
                }
        ) {
            Image(
                painter = painterResource(id = R.drawable.splash),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 64.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "در حال بارگذاری$dots",
                    color = Color.White,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(6.dp),
                    color = GreenAccent,
                    trackColor = Color.White.copy(alpha = 0.2f),
                )
            }
        }
    }
}
