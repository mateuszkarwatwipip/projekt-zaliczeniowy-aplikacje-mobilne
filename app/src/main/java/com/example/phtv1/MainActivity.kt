package com.example.phtv1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {

    private val appState = AppState()
    private lateinit var sensorController: LightSensorController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorController = LightSensorController(this, appState)

        setContent {
            // Surowy widok testowy dla Części 1 (do zastąpienia przez Część 2)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!appState.hasSensor) {
                    Text("Brak czujnika światła w urządzeniu!", fontSize = 20.sp)
                } else {
                    Text(
                        text = "${appState.formatujWartosc()} ${appState.nazwaJednostki()}",
                        fontSize = 40.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Pozostały czas: ${appState.secondsLeft} s", fontSize = 18.sp)
                    Text(
                        text = "Próby: ${appState.aktualnaProba} | W normie: ${appState.procentPoprawnych()}%",
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { sensorController.startSession(10) },
                            enabled = !appState.isMeasuring
                        ) {
                            Text("Start (10s)")
                        }
                        Button(onClick = { sensorController.resetSession() }) {
                            Text("Reset")
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        sensorController.startListening()
    }

    override fun onPause() {
        super.onPause()
        sensorController.stopListening()
    }
}