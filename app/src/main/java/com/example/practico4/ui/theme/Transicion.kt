package com.example.practico4.ui.theme

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

class Transicion : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val username = intent.getStringExtra("username") ?: ""
        
        setContent {
            Practico4Theme {
                TransicionScreen(username) {
                    val intentMain = Intent(this, com.example.practico4.MainActivity::class.java)
                    intentMain.putExtra("username", username)
                    startActivity(intentMain)
                    finish()
                }
            }
        }
    }
}

@Composable
fun TransicionScreen(username: String, onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2000)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0033FF)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Bienvenido, $username",
            fontSize = 32.sp,
            fontWeight = FontWeight.Light,
            color = Color.White,
            letterSpacing = 2.sp
        )
    }
}
