package com.example.phtv1

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
fun WykresSwiatla(
    historiaLux: List<Float>,
    isFootCandles: Boolean,
    jednostka: String,
    modifier: Modifier = Modifier
) {
    val wartosci = historiaLux.map { if (isFootCandles) it * 0.0929f else it }
    val maxWartosc = (wartosci.maxOrNull() ?: 10f).coerceAtLeast(10f)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1E1E1E))
            .padding(12.dp)
    ) {
        Text(
            text = "Max: ${String.format(Locale.US, "%.1f", maxWartosc)} $jednostka",
            color = Color(0xFFB0B0B0),
            fontSize = 12.sp,
            modifier = Modifier.align(Alignment.TopEnd)
        )

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 18.dp, bottom = 4.dp)
        ) {
            val szerokosc = size.width
            val wysokosc = size.height

            for (i in 0..2) {
                val y = wysokosc * (i / 2f)
                drawLine(
                    color = Color(0xFF333333),
                    start = Offset(0f, y),
                    end = Offset(szerokosc, y),
                    strokeWidth = 2f
                )
            }

            if (wartosci.size >= 2) {
                val sciezka = Path()
                val krokX = szerokosc / (wartosci.size - 1).toFloat()

                wartosci.forEachIndexed { indeks, wartosc ->
                    val x = indeks * krokX
                    val procentY = (wartosc / maxWartosc).coerceIn(0f, 1f)
                    val y = wysokosc - (procentY * wysokosc)

                    if (indeks == 0) {
                        sciezka.moveTo(x, y)
                    } else {
                        sciezka.lineTo(x, y)
                    }
                }

                drawPath(
                    path = sciezka,
                    color = Color(0xFFFFD54F),
                    style = Stroke(
                        width = 6f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
    }
}