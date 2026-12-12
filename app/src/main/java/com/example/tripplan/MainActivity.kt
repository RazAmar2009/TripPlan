package com.example.tripplan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.tripplan.navigation.AppNavigation
import com.example.tripplan.ui.theme.TripPlanTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TripPlanTheme {
                AppNavigation()   // the navigation decides which screen to show
            }
        }
    }
}