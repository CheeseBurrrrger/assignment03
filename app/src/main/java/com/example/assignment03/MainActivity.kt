package com.example.assignment03

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.Button
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.DecimalFormat
class MainActivity : AppCompatActivity() {
    private lateinit var tvDisplay: TextView
    private lateinit var tvOperation: TextView
    private var currentNumber = ""
    private var previousNumber = ""
    private var operator = ""
    private var isNewOperation = true
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        initViews()
        setupClickListeners()
    }
    private fun initViews() {
        tvDisplay = findViewById(R.id.tvDisplay)
        tvOperation = findViewById(R.id.tvOperation)
    }
    private fun setupClickListeners() {
        val numberButtons = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )
        numberButtons.forEach { id ->
            findViewById<Button>(id).setOnClickListener { view ->
                val number = (view as Button).text.toString()
                onNumberPressed(number)
            }
        }
        findViewById<Button>(R.id.btnPlus).setOnClickListener { onOperatorPressed("+") }
        findViewById<Button>(R.id.btnMinus).setOnClickListener { onOperatorPressed("-") }
        findViewById<Button>(R.id.btnMultiply).setOnClickListener { onOperatorPressed("×") }
        findViewById<Button>(R.id.btnDivide).setOnClickListener { onOperatorPressed("÷") }
        findViewById<Button>(R.id.btnEquals).setOnClickListener { onEqualsPressed() }
        findViewById<Button>(R.id.btnClear).setOnClickListener { onClearPressed() }
        findViewById<Button>(R.id.btnDot).setOnClickListener { onDotPressed() }
        findViewById<Button>(R.id.btnPlusMinus).setOnClickListener { onPlusMinusPressed() }
        findViewById<Button>(R.id.btnPercent).setOnClickListener { onPercentPressed() }
    }
    private fun onNumberPressed(number: String) {
        if (isNewOperation) {
            currentNumber = number
            isNewOperation = false
        } else {
            currentNumber += number
        }
        updateDisplay()
    }
    private fun onOperatorPressed(op: String) {
        if (currentNumber.isNotEmpty()) {
            if (previousNumber.isNotEmpty() && operator.isNotEmpty() && !isNewOperation) {
                calculate()
            }
            operator = op
            previousNumber = currentNumber
            isNewOperation = true
            updateOperationDisplay()
        }
    }
    private fun onEqualsPressed() {
        if (previousNumber.isNotEmpty() && currentNumber.isNotEmpty() && operator.isNotEmpty()) {
            calculate()
            operator = ""
            previousNumber = ""
            isNewOperation = true
            updateOperationDisplay()
        }
    }
    private fun calculate() {
        try {
            val prev = previousNumber.toDouble()
            val curr = currentNumber.toDouble()
            val result = when (operator) {
                "+" -> prev + curr
                "-" -> prev - curr
                "×" -> prev * curr
                "÷" -> {
                    if (curr != 0.0) prev / curr
                    else {
                        showError("Error")
                        return
                    }
                }
                else -> curr
            }
            currentNumber = formatResult(result)
            updateDisplay()
        } catch (e: Exception) {
            showError("Error")
        }
    }
    private fun onClearPressed() {
        currentNumber = ""
        previousNumber = ""
        operator = ""
        isNewOperation = true
        tvDisplay.text = "0"
        updateOperationDisplay()
    }
    private fun onDotPressed() {
        if (isNewOperation) {
            currentNumber = "0."
            isNewOperation = false
        } else if (!currentNumber.contains(".")) {
            currentNumber += "."
        }
        updateDisplay()
    }
    private fun onPlusMinusPressed() {
        if (currentNumber.isNotEmpty() && currentNumber != "0") {
            currentNumber = if (currentNumber.startsWith("-")) {
                currentNumber.substring(1)
            } else {
                "-$currentNumber"
            }
            updateDisplay()
        }
    }
    private fun onPercentPressed() {
        if (currentNumber.isNotEmpty()) {
            try {
                val number = currentNumber.toDouble()
                currentNumber = formatResult(number / 100)
                updateDisplay()
                isNewOperation = true
            } catch (e: Exception) {
                showError("Error")
            }
        }
    }
    private fun updateDisplay() {
        val displayText = if (currentNumber.isEmpty()) "0" else currentNumber
        tvDisplay.text = displayText
    }
    private fun formatResult(result: Double): String {
        return if (result == result.toLong().toDouble()) {
            result.toLong().toString()
        } else {
            val df = DecimalFormat("#.##########")
            df.format(result)
        }
    }
    private fun showError(message: String) {
        tvDisplay.text = message
        currentNumber = ""
        previousNumber = ""
        operator = ""
        isNewOperation = true
        updateOperationDisplay()
    }
    private fun updateOperationDisplay() {
        val operationText = if (previousNumber.isNotEmpty() && operator.isNotEmpty()) {
            "$previousNumber $operator"
        } else {
            ""
        }
        tvOperation.text = operationText
    }
}