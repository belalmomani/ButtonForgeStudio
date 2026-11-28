package studio.buttonforge.editorui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import studio.buttonforge.document.appearance.Appearance
import studio.buttonforge.document.layers.ShapeLayer
import studio.buttonforge.document.layers.findLayer
import studio.buttonforge.editorcore.appearance.AppearanceEditing
import studio.buttonforge.editorcore.appearance.AppearanceEditing.Kind
import studio.buttonforge.editorcore.appearance.AppearanceEditing.Target
import studio.buttonforge.editorcore.appearance.ColorMath

/**
 * Entry point of the design panel: first the button builder, then the colours for the selected shape: fill or outline, none / solid / linear or radial gradient, opacity and outline width.
 * Every change goes through the session as one undoable step; dragging a slider is a single step, not hundreds.
 * It edits the main (first) fill and the main (first) outline of the shape.
 */
@Composable
fun ColorPanel(host: EditorHost) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ButtonPanel(host)
        ShapeColors(host)
    }
}

@Composable
private fun ShapeColors(host: EditorHost) {
    val layerId = host.editorState.selectedLayer ?: return
    val layer = host.document.findLayer(layerId) as? ShapeLayer ?: return
    var target by remember(layerId) { mutableStateOf(Target.Fill) }
    val look = layer.shape.appearance
    val kind = AppearanceEditing.kindOf(look, target)
    val bounds = remember(layer.shape.geometry) { AppearanceEditing.boundsOf(layer.shape.geometry) }
    val defaultColor = if (target == Target.Fill) AppearanceEditing.DEFAULT_FILL else AppearanceEditing.DEFAULT_STROKE

    fun change(key: String, edit: (Appearance) -> Appearance) {
        host.edit { s ->
            val current = (s.document.findLayer(layerId) as? ShapeLayer)?.shape?.appearance
            current?.let { s.setAppearance(layerId, edit(it), "$key-$target", System.currentTimeMillis()) }
        }
    }

    fun currentColor(a: Appearance): Int =
        AppearanceEditing.solidColor(a, target) ?: AppearanceEditing.gradientColors(a, target)?.first ?: defaultColor

    fun darker(argb: Int): Int {
        val h = ColorMath.argbToHsv(argb)
        return ColorMath.hsvToArgb(h.h, h.s, h.v * 0.6, argb ushr 24)
    }

    fun toGradient(a: Appearance, newKind: Kind): Appearance {
        val colors = AppearanceEditing.gradientColors(a, target)
        val start = colors?.first ?: currentColor(a)
        val end = colors?.second ?: darker(start)
        return AppearanceEditing.setGradient(a, target, newKind, start, end, bounds)
    }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("اللون:", Modifier.padding(top = 10.dp))
            Choice("التعبئة", target == Target.Fill) { target = Target.Fill }
            Choice("الحد", target == Target.Stroke) { target = Target.Stroke }
        }
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Choice("بلا", kind == Kind.None) { change("kind") { AppearanceEditing.setNone(it, target) } }
            Choice("لون", kind == Kind.Solid) { change("kind") { AppearanceEditing.setSolid(it, target, currentColor(it)) } }
            Choice("تدرج خطي", kind == Kind.Linear) { change("kind") { toGradient(it, Kind.Linear) } }
            Choice("تدرج دائري", kind == Kind.Radial) { change("kind") { toGradient(it, Kind.Radial) } }
        }

        if (kind == Kind.Solid) {
            val color = AppearanceEditing.solidColor(look, target) ?: defaultColor
            val hsv = ColorMath.argbToHsv(color)
            var hue by remember(layerId, target) { mutableStateOf(hsv.h.toFloat()) }
            // Hue means nothing for grey, white or black, so only follow the colour when it has one.
            LaunchedEffect(color) { if (hsv.s > 0.02 && hsv.v > 0.02) hue = hsv.h.toFloat() }
            val alpha = color ushr 24

            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for (argb in AppearanceEditing.PALETTE) {
                    Swatch(argb, argb == color) { change("color") { AppearanceEditing.setSolid(it, target, argb) } }
                }
            }
            LabeledSlider("الصبغة", hue, 0f..360f) { h ->
                hue = h
                change("color") { AppearanceEditing.setSolid(it, target, ColorMath.hsvToArgb(h.toDouble(), hsv.s, hsv.v, alpha)) }
            }
            LabeledSlider("التشبع", hsv.s.toFloat(), 0f..1f) { v ->
                change("color") { AppearanceEditing.setSolid(it, target, ColorMath.hsvToArgb(hue.toDouble(), v.toDouble(), hsv.v, alpha)) }
            }
            LabeledSlider("السطوع", hsv.v.toFloat(), 0f..1f) { v ->
                change("color") { AppearanceEditing.setSolid(it, target, ColorMath.hsvToArgb(hue.toDouble(), hsv.s, v.toDouble(), alpha)) }
            }
        }

        val colors = AppearanceEditing.gradientColors(look, target)
        if (colors != null && (kind == Kind.Linear || kind == Kind.Radial)) {
            Text("لون البداية")
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for (argb in AppearanceEditing.PALETTE) {
                    Swatch(argb, argb == colors.first) {
                        change("gradient") { a ->
                            val cur = AppearanceEditing.gradientColors(a, target) ?: return@change a
                            AppearanceEditing.setGradient(a, target, kind, argb, cur.second, bounds)
                        }
                    }
                }
            }
            Text("لون النهاية")
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for (argb in AppearanceEditing.PALETTE) {
                    Swatch(argb, argb == colors.second) {
                        change("gradient") { a ->
                            val cur = AppearanceEditing.gradientColors(a, target) ?: return@change a
                            AppearanceEditing.setGradient(a, target, kind, cur.first, argb, bounds)
                        }
                    }
                }
            }
        }

        if (kind != Kind.None) {
            LabeledSlider("الشفافية", AppearanceEditing.opacityOf(look, target).toFloat(), 0f..1f) { v ->
                change("opacity") { AppearanceEditing.setOpacity(it, target, v.toDouble()) }
            }
        }
        if (target == Target.Stroke && kind != Kind.None) {
            LabeledSlider("سماكة الحد", AppearanceEditing.strokeWidthOf(look).toFloat(), 0f..40f) { v ->
                change("width") { AppearanceEditing.setStrokeWidth(it, v.toDouble()) }
            }
        }
    }
}

@Composable
internal fun Choice(text: String, selected: Boolean, onClick: () -> Unit) {
    if (selected) {
        FilledTonalButton(onClick = onClick) { Text(text) }
    } else {
        OutlinedButton(onClick = onClick) { Text(text) }
    }
}

@Composable
private fun Swatch(argb: Int, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .size(36.dp)
            .background(Color(argb), CircleShape)
            .border(if (selected) 3.dp else 1.dp, if (selected) Color(0xFF1565C0) else Color(0x55000000), CircleShape)
            .clickable(onClick = onClick),
    )
}

@Composable
internal fun LabeledSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.width(76.dp))
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            modifier = Modifier.weight(1f),
        )
    }
}
