package com.example.phtv1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private val appState = AppState()
    private lateinit var sensorController: LightSensorController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val ciemnySzary = android.graphics.Color.parseColor("#141414")
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(ciemnySzary),
            navigationBarStyle = SystemBarStyle.dark(ciemnySzary)
        )

        sensorController = LightSensorController(this, appState)

        setContent {
            var showSplash by remember { mutableStateOf(true) }
            var progress by remember { mutableFloatStateOf(0f) }
            var showChart by remember { mutableStateOf(false) }

            val bgDarkGray = Color(0xFF141414)
            val goldColor = Color(0xFFFFD54F)
            val darkTextOnGold = Color(0xFF141414)

            val goldButtonColors = ButtonDefaults.buttonColors(
                containerColor = goldColor,
                contentColor = darkTextOnGold,
                disabledContainerColor = Color(0xFF2E2E2E),
                disabledContentColor = Color(0xFF757575)
            )

            LaunchedEffect(Unit) {
                for (i in 1..100) {
                    progress = i / 100f
                    delay(20)
                }
                showSplash = false
            }

            if (showSplash) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.main_screen),
                        contentDescription = "Ekran ładowania",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 32.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Ładowanie... ${(progress * 100).toInt()}%",
                            color = Color.White,
                            fontSize = 14.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = goldColor,
                            trackColor = Color(0xFF333333)
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(bgDarkGray)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(24.dp)
                ) {
                    // Górny pasek: przełącznik jednostek po lewej i koło zębate po prawej
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "lx",
                                color = if (!appState.isFootCandles) goldColor else Color.Gray,
                                fontWeight = FontWeight.Bold
                            )

                            Switch(
                                checked = appState.isFootCandles,
                                onCheckedChange = { wlaczone ->
                                    appState.isFootCandles = wlaczone
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = darkTextOnGold,
                                    checkedTrackColor = goldColor,
                                    uncheckedThumbColor = goldColor,
                                    uncheckedTrackColor = Color(0xFF2C2C2C),
                                    uncheckedBorderColor = Color(0xFF444444)
                                )
                            )

                            Text(
                                text = "fc",
                                color = if (appState.isFootCandles) goldColor else Color.Gray,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        PrzyciskUstawien(
                            onClick = {
                                // TODO: przejście do ekranu ustawień
                            }
                        )
                    }

                    // Środek ekranu: wyłącznie ilość światła
                    Box(
                        modifier = Modifier.align(Alignment.Center),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!appState.hasSensor) {
                            Text(
                                text = "Brak czujnika światła w urządzeniu!",
                                fontSize = 20.sp,
                                color = Color.White
                            )
                        } else {
                            Text(
                                text = "${appState.formatujWartosc()} " +
                                        appState.nazwaJednostki(),
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    // Dół ekranu: opcjonalny wykres + 4 równe złote przyciski obok siebie
                    if (appState.hasSensor) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                        ) {
                            if (showChart) {
                                WykresSwiatla(
                                    historiaLux = appState.historiaLux,
                                    isFootCandles = appState.isFootCandles,
                                    jednostka = appState.nazwaJednostki(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(150.dp)
                                )

                                Spacer(modifier = Modifier.height(16.dp))
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { showChart = !showChart },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp),
                                    colors = goldButtonColors
                                ) {
                                    Text(
                                        text = "Wykres",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }

                                Button(
                                    onClick = { sensorController.startSession(10) },
                                    enabled = !appState.isMeasuring,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp),
                                    colors = goldButtonColors
                                ) {
                                    Text(
                                        text = "Start",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }

                                Button(
                                    onClick = { sensorController.resetSession() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp),
                                    colors = goldButtonColors
                                ) {
                                    Text(
                                        text = "Reset",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }

                                Button(
                                    onClick = { appState.przelaczPauze() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp),
                                    colors = if (appState.isPaused) {
                                        ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFD32F2F),
                                            contentColor = Color.White
                                        )
                                    } else {
                                        goldButtonColors
                                    }
                                ) {
                                    Text(
                                        text = if (appState.isPaused) "Wznów" else "Hold",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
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