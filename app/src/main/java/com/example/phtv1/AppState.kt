package com.example.phtv1

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class AppState {
    // Odczyt z czujnika na żywo
    var currentLux by mutableFloatStateOf(0f)
    var hasSensor by mutableStateOf(true)

    // Ustawienia (gotowe do podpięcia przez Część 2 i 3)
    var isFootCandles by mutableStateOf(false) // false = LUX, true = FC
    var minNormaLux by mutableFloatStateOf(300f)
    var maxNormaLux by mutableFloatStateOf(500f)

    // Stan sesji pomiarowej (odliczanie i statystyki)
    var isMeasuring by mutableStateOf(false)
    var secondsLeft by mutableIntStateOf(10)
    var aktualnaProba by mutableIntStateOf(0)
    var poprawneProby by mutableIntStateOf(0)

    fun resetujStatystyki() {
        aktualnaProba = 0
        poprawneProby = 0
        secondsLeft = 10
    }

    fun dodajProbe(lux: Float) {
        aktualnaProba++
        if (lux in minNormaLux..maxNormaLux) {
            poprawneProby++
        }
    }

    fun procentPoprawnych(): Int {
        if (aktualnaProba == 0) return 0
        return ((poprawneProby.toDouble() / aktualnaProba) * 100).toInt()
    }

    fun formatujWartosc(): String {
        return if (isFootCandles) {
            String.format("%.1f", currentLux * 0.0929f)
        } else {
            String.format("%.1f", currentLux)
        }
    }

    fun nazwaJednostki(): String = if (isFootCandles) "FC" else "LUX"
}