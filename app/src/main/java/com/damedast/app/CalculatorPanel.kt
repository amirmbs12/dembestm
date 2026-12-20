package com.damedast.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.DecimalFormat

@Composable
fun CalculatorPanel() {
    var expression by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("0") }
    var error by remember { mutableStateOf(false) }
    val rows = listOf(
        listOf("7", "8", "9", "÷"),
        listOf("4", "5", "6", "×"),
        listOf("1", "2", "3", "−"),
        listOf("0", ".", "(", "+"),
        listOf(")", "⌫", "C", "=")
    )
    fun press(key: String) {
        when (key) {
            "C" -> { expression = ""; result = "0"; error = false }
            "⌫" -> { expression = expression.dropLast(1); error = false }
            "=" -> {
                runCatching {
                    val value = CalculatorParser(expression).parse()
                    if (!value.isFinite()) error("Invalid")
                    result = DecimalFormat("0.##########").format(value)
                    error = false
                }.onFailure { result = "عبارت نامعتبر"; error = true }
            }
            else -> { expression += when (key) { "×" -> "*"; "÷" -> "/"; "−" -> "-"; else -> key }; error = false }
        }
    }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("ماشین حساب", style = MaterialTheme.typography.titleLarge)
            Text(expression.ifBlank { "0" }, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End, fontSize = 25.sp, maxLines = 2)
            Text(result, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End, fontSize = 30.sp, color = if (error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
            rows.forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    row.forEach { key ->
                        val modifier = Modifier.weight(1f).height(54.dp)
                        if (key == "=") Button(onClick = { press(key) }, modifier = modifier) { Text(key, fontSize = 20.sp) }
                        else OutlinedButton(onClick = { press(key) }, modifier = modifier) { Text(key, fontSize = 18.sp) }
                    }
                }
            }
            Text("عملیات پایه، پرانتز و اعداد اعشاری پشتیبانی می‌شوند.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}

private class CalculatorParser(private val source: String) {
    private var pos = 0
    fun parse(): Double {
        require(source.isNotBlank()) { "Empty" }
        val value = expression()
        skipSpaces()
        require(pos == source.length) { "Unexpected input" }
        return value
    }
    private fun expression(): Double {
        var value = term()
        while (true) {
            skipSpaces()
            value = when {
                take('+') -> value + term()
                take('-') -> value - term()
                else -> return value
            }
        }
    }
    private fun term(): Double {
        var value = factor()
        while (true) {
            skipSpaces()
            value = when {
                take('*') -> value * factor()
                take('/') -> { val divisor = factor(); require(divisor != 0.0) { "Divide by zero" }; value / divisor }
                else -> return value
            }
        }
    }
    private fun factor(): Double {
        skipSpaces()
        if (take('+')) return factor()
        if (take('-')) return -factor()
        if (take('(')) {
            val value = expression()
            skipSpaces()
            require(take(')')) { "Missing closing parenthesis" }
            return value
        }
        val start = pos
        var dots = 0
        while (pos < source.length && (source[pos].isDigit() || source[pos] == '.')) {
            if (source[pos] == '.') dots++
            require(dots <= 1) { "Invalid number" }
            pos++
        }
        require(pos > start) { "Number expected" }
        return source.substring(start, pos).toDouble()
    }
    private fun take(char: Char): Boolean {
        if (pos < source.length && source[pos] == char) { pos++; return true }
        return false
    }
    private fun skipSpaces() { while (pos < source.length && source[pos].isWhitespace()) pos++ }
}
