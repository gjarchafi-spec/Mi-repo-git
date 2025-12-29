package com.example.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.Brightness7
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.calculator.ui.theme.CalculatorTheme
import java.util.Locale
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalculatorApp()
        }
    }
}

@Composable
fun CalculatorApp() {
    var isDark by rememberSaveable { mutableStateOf(false) }

    CalculatorTheme(useDarkTheme = isDark) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            CalculatorScreen(
                isDark = isDark,
                onToggleTheme = { isDark = !isDark }
            )
        }
    }
}

@Composable
fun CalculatorScreen(
    isDark: Boolean,
    onToggleTheme: () -> Unit
) {
    var expression by rememberSaveable { mutableStateOf("0") }
    var result by rememberSaveable { mutableStateOf("0") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val history = remember { mutableStateListOf<String>() }

    fun reset() {
        expression = "0"
        result = "0"
        error = null
    }

    fun backspace() {
        if (error != null) {
            reset()
            return
        }
        expression = if (expression.length <= 1) "0" else expression.dropLast(1)
    }

    fun appendSymbol(symbol: String) {
        if (error != null) error = null
        if (expression == "0" && symbol != ".") {
            expression = symbol
        } else {
            val last = expression.lastOrNull()
            val isOperator = symbol in listOf("+", "-", "×", "÷")
            val lastIsOperator = last != null && last.toString() in listOf("+", "-", "×", "÷")
            expression = if (isOperator && lastIsOperator) {
                expression.dropLast(1) + symbol
            } else {
                expression + symbol
            }
        }
    }

    fun performCalculation() {
        try {
            val value = evaluateExpression(expression)
            val cleaned = formatNumber(value)
            result = cleaned
            history.add(0, "$expression = $cleaned")
            error = null
        } catch (e: IllegalArgumentException) {
            error = e.message ?: "Expresión no válida"
        } catch (e: Exception) {
            error = "No se pudo calcular"
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Calculadora",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            imageVector = if (isDark) Icons.Rounded.Brightness7 else Icons.Rounded.Brightness4,
                            contentDescription = "Cambiar tema"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = expression,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (error != null) "Error: ${'$'}{error}" else result,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = if (error != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (history.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Historial",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(start = 6.dp)
                                    )
                                }
                                IconButton(onClick = { history.clear() }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Limpiar historial"
                                    )
                                }
                            }
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                            ) {
                                items(history) { item ->
                                    Text(
                                        text = item,
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                val rows = listOf(
                    listOf("AC", "⌫", "÷"),
                    listOf("7", "8", "9", "×"),
                    listOf("4", "5", "6", "-"),
                    listOf("1", "2", "3", "+"),
                    listOf("0", ".", "=")
                )

                rows.forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { label ->
                            CalculatorButton(
                                modifier = Modifier.weight(if (label == "0") 2f else 1f),
                                label = label
                            ) {
                                when (label) {
                                    "AC" -> reset()
                                    "⌫" -> backspace()
                                    "=" -> performCalculation()
                                    "+", "-", "×", "÷" -> appendSymbol(label)
                                    else -> appendSymbol(label)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalculatorButton(
    modifier: Modifier = Modifier,
    label: String,
    onClick: () -> Unit
) {
    Button(
        modifier = modifier
            .height(64.dp),
        shape = RoundedCornerShape(14.dp),
        onClick = onClick
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}

private fun evaluateExpression(rawExpression: String): Double {
    val normalized = rawExpression.replace("×", "*").replace("÷", "/")
    val tokens = tokenize(normalized)
    val rpn = toReversePolish(tokens)
    return evaluateRpn(rpn)
}

private fun tokenize(expression: String): List<String> {
    val tokens = mutableListOf<String>()
    var currentNumber = StringBuilder()
    expression.forEach { char ->
        when (char) {
            '+', '-', '*', '/' -> {
                if (currentNumber.isNotEmpty()) {
                    tokens.add(currentNumber.toString())
                    currentNumber = StringBuilder()
                }
                tokens.add(char.toString())
            }
            ' ' -> Unit
            else -> currentNumber.append(char)
        }
    }
    if (currentNumber.isNotEmpty()) {
        tokens.add(currentNumber.toString())
    }
    return tokens
}

private fun toReversePolish(tokens: List<String>): List<String> {
    val output = mutableListOf<String>()
    val operators = ArrayDeque<String>()
    val precedence = mapOf("+" to 1, "-" to 1, "*" to 2, "/" to 2)

    tokens.forEach { token ->
        if (token.toDoubleOrNull() != null) {
            output.add(token)
        } else {
            while (operators.isNotEmpty() &&
                precedence[token]!! <= precedence[operators.peek()]!!
            ) {
                output.add(operators.pop())
            }
            operators.push(token)
        }
    }

    while (operators.isNotEmpty()) {
        output.add(operators.pop())
    }
    return output
}

private fun evaluateRpn(tokens: List<String>): Double {
    val stack = ArrayDeque<Double>()
    tokens.forEach { token ->
        val number = token.toDoubleOrNull()
        if (number != null) {
            stack.push(number)
        } else {
            val b = stack.popOrNull() ?: throw IllegalArgumentException("Expresión incompleta")
            val a = stack.popOrNull() ?: throw IllegalArgumentException("Expresión incompleta")
            val result = when (token) {
                "+" -> a + b
                "-" -> a - b
                "*" -> a * b
                "/" -> {
                    if (b == 0.0) throw IllegalArgumentException("No se puede dividir por cero")
                    a / b
                }
                else -> throw IllegalArgumentException("Operador desconocido")
            }
            stack.push(result)
        }
    }
    return stack.popOrNull() ?: throw IllegalArgumentException("Expresión incompleta")
}

private fun <T> ArrayDeque<T>.popOrNull(): T? = if (isEmpty()) null else pop()

private fun formatNumber(value: Double): String {
    val rounded = (value * 1_000_000).roundToInt() / 1_000_000.0
    val plain = if (rounded % 1.0 == 0.0) {
        rounded.roundToInt().toString()
    } else {
        String.format(Locale.getDefault(), "%.6f", rounded).trimEnd('0').trimEnd('.')
    }
    return plain
}
