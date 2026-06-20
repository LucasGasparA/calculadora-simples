package com.example.calculadorasimples

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    CalculatorScreen()
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen() {
    var display by remember { mutableStateOf("0") }
    var operand by remember { mutableStateOf<Double?>(null) }
    var pendingOperator by remember { mutableStateOf<String?>(null) }
    var startNewNumber by remember { mutableStateOf(false) }

    fun applyOperator(a: Double, b: Double, operator: String): Double = when (operator) {
        "+" -> a + b
        "-" -> a - b
        "×" -> a * b
        "÷" -> if (b != 0.0) a / b else Double.NaN
        else -> b
    }

    fun formatResult(value: Double): String {
        if (value.isNaN()) return "Erro"
        return if (value == value.toLong().toDouble()) {
            value.toLong().toString()
        } else {
            value.toString()
        }
    }

    fun onDigit(digit: String) {
        display = when {
            startNewNumber || display == "0" -> digit
            else -> display + digit
        }
        startNewNumber = false
    }

    fun onDot() {
        if (startNewNumber) {
            display = "0."
            startNewNumber = false
        } else if (!display.contains(".")) {
            display += "."
        }
    }

    fun onClear() {
        display = "0"
        operand = null
        pendingOperator = null
        startNewNumber = false
    }

    fun onOperator(operator: String) {
        val current = display.toDoubleOrNull() ?: 0.0
        operand = if (operand != null && pendingOperator != null) {
            applyOperator(operand!!, current, pendingOperator!!)
        } else {
            current
        }
        display = formatResult(operand!!)
        pendingOperator = operator
        startNewNumber = true
    }

    fun onEquals() {
        val current = display.toDoubleOrNull() ?: 0.0
        if (operand != null && pendingOperator != null) {
            val result = applyOperator(operand!!, current, pendingOperator!!)
            display = formatResult(result)
            operand = null
            pendingOperator = null
            startNewNumber = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = display,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp),
            textAlign = TextAlign.End,
            fontSize = 56.sp
        )

        val rows = listOf(
            listOf("7", "8", "9", "÷"),
            listOf("4", "5", "6", "×"),
            listOf("1", "2", "3", "-"),
            listOf("C", "0", ".", "+")
        )

        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { label ->
                    CalculatorButton(
                        label = label,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f),
                        onClick = {
                            when (label) {
                                "C" -> onClear()
                                "+", "-", "×", "÷" -> onOperator(label)
                                "." -> onDot()
                                else -> onDigit(label)
                            }
                        }
                    )
                }
            }
        }

        Button(
            onClick = { onEquals() },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(top = 8.dp)
        ) {
            Text(text = "=", fontSize = 24.sp)
        }
    }
}

@Composable
fun CalculatorButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val isOperator = label in listOf("+", "-", "×", "÷", "C")
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = if (isOperator) {
            ButtonDefaults.buttonColors()
        } else {
            ButtonDefaults.filledTonalButtonColors()
        }
    ) {
        Text(text = label, fontSize = 24.sp)
    }
}
