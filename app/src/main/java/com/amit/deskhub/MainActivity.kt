package com.amit.deskhub

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.amit.deskhub.data.DeskHubRepository
import com.amit.deskhub.ui.DashboardScreen

class MainActivity : ComponentActivity() {

    private lateinit var repository: DeskHubRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        repository = DeskHubRepository(applicationContext)

        // Keep screen awake on the table stand & hide system bars
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())

        setContent {
            DashboardScreen(
                repo = repository,
                onNightModeChanged = { isNight ->
                    val lp = window.attributes
                    lp.screenBrightness = if (isNight) 0.08f else -1.0f
                    window.attributes = lp
                }
            )
        }
    }
}
