package com.example.phtv1

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

class AppState {
    // Odczyt z czujnika na żywo; czujnik zwraca luksy.
    var currentLux by mutableFloatStateOf(0f)
    var hasSensor by mutableStateOf(true)

    // Historia ostatnich 40 odczytów do wykresu na żywo.
    val historiaLux = mutableStateListOf<Float>()

    // Przełącznik jednostki: false = lx, true = fc.
    var isFootCandles by mutableStateOf(false)

    // Tryb Hold / Pauza (zamrożenie odczytu).
    var isPaused by mutableStateOf(false)

    // Normy pozostają zapisane w luksach.
    var minNormaLux by mutableFloatStateOf(300f)
    var maxNormaLux by mutableFloatStateOf(500f)

    // Stan sesji pomiarowej.
    var isMeasuring by mutableStateOf(false)
    var secondsLeft by mutableIntStateOf(10)
    var aktualnaProba by mutableIntStateOf(0)
    var poprawneProby by mutableIntStateOf(0)

    fun przelaczPauze() {
        isPaused = !isPaused
    }

    fun aktualizujOdczyt(noweLux: Float) {
        if (!isPaused) {
            currentLux = noweLux
            historiaLux.add(noweLux)
            if (historiaLux.size > 40) {
                historiaLux.removeAt(0)
            }
        }
    }

    fun opisWarunkow(): String = when {
        currentLux < 10f -> "Bardzo ciemno (noc / mrok)"
        currentLux < 50f -> "Ciemne pomieszczenie"
        currentLux < 200f -> "Oświetlenie domowe"
        currentLux < 500f -> "Biuro / miejsce do nauki"
        currentLux < 1000f -> "Jasne wnętrze / pochmurny dzień"
        currentLux < 10000f -> "Światło dzienne (cień)"
        else -> "Pełne słońce"
    }

    fun resetujStatystyki() {
        aktualnaProba = 0
        poprawneProby = 0
        secondsLeft = 10
        historiaLux.clear()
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

    fun przeliczNaJednostke(lux: Float): Float {
        return if (isFootCandles) lux * 0.0929f else lux
    }

    fun formatujWartosc(): String {
        val wartosc = przeliczNaJednostke(currentLux)
        return String.format(Locale.US, "%.1f", wartosc)
    }

    fun nazwaJednostki(): String = if (isFootCandles) "fc" else "lx"
}