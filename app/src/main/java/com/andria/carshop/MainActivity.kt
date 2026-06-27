package com.andria.carshop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.andria.carshop.ui.navigation.CarShopNavigation
import com.andria.carshop.ui.theme.CarShopTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CarShopTheme {
                CarShopNavigation()
            }
        }
    }
}