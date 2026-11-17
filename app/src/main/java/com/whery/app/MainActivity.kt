package com.whery.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

import com.whery.app.navigation.AppNavigation
import com.whery.app.ui.theme.WheryTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            WheryTheme {
                AppNavigation()
            }
        }
    }
}