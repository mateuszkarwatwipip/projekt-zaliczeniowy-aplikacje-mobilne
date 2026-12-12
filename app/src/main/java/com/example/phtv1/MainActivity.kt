package com.example.phtv1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Switch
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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                Row(
                    modifier = Modifier.align(Alignment.TopStart),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("lx")

                    Switch(
                        checked = appState.isFootCandles,
                        onCheckedChange = { wlaczone ->
                            appState.isFootCandles = wlaczone
                        }
                    )

                    Text("fc")
                }

                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (!appState.hasSensor) {
                        Text(
                            text = "Brak czujnika światła w urządzeniu!",
                            fontSize = 20.sp
                        )
                    } else {
                        Text(
                            text = "${appState.formatujWartosc()} " +
                                    appState.nazwaJednostki(),
                            fontSize = 40.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Pozostały czas: ${appState.secondsLeft} s",
                            fontSize = 18.sp
                        )

                        Text(
                            text = "Próby: ${appState.aktualnaProba} | " +
                                    "W normie: ${appState.procentPoprawnych()}%",
                            fontSize = 18.sp
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = {
                                    sensorController.startSession(10)
                                },
                                enabled = !appState.isMeasuring
                            ) {
                                Text("Start (10s)")
                            }

                            Button(
                                onClick = {
                                    sensorController.resetSession()
                                }
                            ) {
                                Text("Reset")
                            }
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
        sensorController.stopListening()
        super.onPause()
    }
}