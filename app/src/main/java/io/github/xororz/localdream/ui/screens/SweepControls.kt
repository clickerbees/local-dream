package io.github.xororz.localdream.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import java.util.Locale
import kotlin.math.roundToInt

internal enum class SweepAxis(val title: String, val precision: Int, val scale: Int, val min: Int, val max: Int) {
    Steps("Steps", 2, 100, 100, 5000),
    Cfg("CFG", 4, 10000, 1, 300000),
    Denoise("Image denoise", 1, 10, 0, 100);

    fun format(ticks: Int) = "%.${precision}f".format(Locale.ROOT, ticks.toDouble() / scale)
    fun parse(text: String): Int? {
        val decimal = text.trim().replace(',', '.').toBigDecimalOrNull() ?: return null
        if (decimal.scale() !in 0..precision || decimal.signum() < 0 ||
            decimal > max.toBigDecimal().movePointLeft(precision)) return null
        return decimal.movePointRight(precision).toInt()
    }
    fun ticks(value: Float) = (value * scale).roundToInt().coerceIn(min, max)
    fun move(current: Int, change: Int) = (current + change).coerceIn(min, max)
}

internal data class SweepRule(val amount: String, val sign: Int = 0)
internal enum class SweepSeed { Random, Fixed, Series }

@Composable
internal fun SweepField(axis: SweepAxis, text: String, edit: (String) -> Unit, rule: SweepRule, update: (SweepRule) -> Unit) {
    val value = axis.parse(text)?.takeIf { it in axis.min..axis.max }
    val delta = axis.parse(rule.amount)?.takeIf { it > 0 }
    val keyboard = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    Column {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            OutlinedTextField(text, edit, Modifier.weight(1f), singleLine = true, isError = value == null,
                label = { Text(axis.title) }, keyboardOptions = keyboard)
            for (sign in listOf(-1, 1)) {
                TextButton(enabled = value != null && delta != null, onClick = {
                    edit(axis.format(axis.move(requireNotNull(value), sign * requireNotNull(delta))))
                }) { Text(if (sign < 0) "−" else "+") }
            }
        }
        val hint = when (axis) {
            SweepAxis.Steps -> "1.00–50.00 · renders ${value?.let { (it + 50) / 100 } ?: "?"} whole steps"
            SweepAxis.Cfg -> "0.0001–30.0000"
            SweepAxis.Denoise -> "0.0–10.0 · 10.0 is full strength"
        }
        Text(hint, style = MaterialTheme.typography.bodySmall)
        OutlinedTextField(rule.amount, { update(rule.copy(amount = it)) }, Modifier.fillMaxWidth(),
            label = { Text("${axis.title} change per image") }, isError = delta == null,
            singleLine = true, keyboardOptions = keyboard)
        Row {
            listOf(0 to "Hold", 1 to "+", -1 to "−").forEach { (sign, label) ->
                FilterChip(selected = rule.sign == sign, onClick = { update(rule.copy(sign = sign)) },
                    label = { Text(label) })
            }
        }
    }
}
