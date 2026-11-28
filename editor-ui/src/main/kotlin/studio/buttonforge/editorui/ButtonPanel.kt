package studio.buttonforge.editorui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import studio.buttonforge.document.appearance.Appearance
import studio.buttonforge.document.appearance.Color
import studio.buttonforge.document.appearance.Fill
import studio.buttonforge.document.appearance.Paint
import studio.buttonforge.document.appearance.Stroke
import studio.buttonforge.geometry.math.Vec2
import studio.buttonforge.geometry.primitives.Primitives
import studio.buttonforge.geometry.primitives.roundedRectangle

/**
 * Builds a new button shape: pick the width, height and corner radius (or a preset), then add it. The result is an
 * ordinary editable path, so the points, curves and colours can be changed afterwards.
 */
@Composable
fun ButtonPanel(host: EditorHost) {
    val canvas = host.document.canvas
    var width by remember { mutableStateOf(240f) }
    var height by remember { mutableStateOf(96f) }
    var radius by remember { mutableStateOf(24f) }
    val maxRadius = minOf(width, height) / 2f
    val shownRadius = radius.coerceAtMost(maxRadius)

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("زر جديد:", Modifier.padding(top = 4.dp))
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            OutlinedButton(onClick = { radius = 24f }) { Text("مدوّر") }
            OutlinedButton(onClick = { radius = maxRadius }) { Text("قرص") }
            OutlinedButton(onClick = { radius = 0f }) { Text("حاد") }
            OutlinedButton(onClick = {
                val side = minOf(width, height)
                width = side
                height = side
                radius = side / 2f
            }) { Text("دائرة") }
        }
        LabeledSlider("العرض", width, 40f..maxOf(40f, canvas.width.toFloat())) { width = it }
        LabeledSlider("الارتفاع", height, 24f..maxOf(24f, canvas.height.toFloat())) { height = it }
        LabeledSlider("الزاوية", shownRadius, 0f..maxOf(1f, maxRadius)) { radius = it }
        Button(onClick = {
            val look = Appearance(
                fills = listOf(Fill(Paint.Solid(Color(0xFF3366FF.toInt())))),
                strokes = listOf(Stroke(Paint.Solid(Color(0xFF1B2A6B.toInt())), width = 3.0)),
            )
            host.edit { s ->
                s.addShapeLayer("زر", look) { next ->
                    Primitives.roundedRectangle(
                        Vec2(canvas.width / 2.0, canvas.height / 2.0), width.toDouble(), height.toDouble(), shownRadius.toDouble(), next,
                    )
                }
            }
        }) { Text("إضافة الزر") }
    }
}
