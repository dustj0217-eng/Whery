package com.whery.app
//로그인이 안되어 있을 시 로그인 화면으로 이동, 네트 워크 연결이 안
class MainActivity {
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