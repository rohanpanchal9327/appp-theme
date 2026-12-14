package com.glasskit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { Demo() }
    }
}

@Composable
private fun Demo() {
    var tab by remember { mutableIntStateOf(0) }
    GlassScreen {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Glass", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Bold)
            GlassCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    Text("Frosted card", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    Text("Blur, tint and a light edge.", color = Color.White.copy(0.8f))
                }
            }
            GlassCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    Text("Tab ${tab + 1} selected", color = Color.White, fontSize = 20.sp)
                }
            }
        }
        GlassDock(
            listOf("Home", "Music", "Settings"), tab, { tab = it },
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp)
        )
    }
}
