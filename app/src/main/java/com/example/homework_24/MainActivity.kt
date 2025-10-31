package com.example.homework_24

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {

    private lateinit var display: TextView
    private lateinit var historyButton: Button
    private lateinit var clearButton: Button

    private var currentInput = StringBuilder()
    private var result: Double = 0.0
    private var lastOperator: String = ""
    private var shouldResetInput = false
    private var isNewCalculation = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initializeViews()
        setupNumberButtons()
        setupOperatorButtons()
        setupActionButtons()
    }

    private fun initializeViews() {
        display = findViewById(R.id.display)
        historyButton = findViewById(R.id.historyButton)
        clearButton = findViewById(R.id.btnClear)
        historyButton.visibility = View.GONE
    }

    private fun setupNumberButtons() {
        val numberButtons = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnDot
        )

        numberButtons.forEach { buttonId ->
            findViewById<Button>(buttonId).setOnClickListener {
                onNumberClicked((it as Button).text.toString())
                hideHistoryButton()
            }
        }
    }

    private fun setupOperatorButtons() {
        findViewById<Button>(R.id.btnPlus).setOnClickListener { onOperatorClicked("+") }
        findViewById<Button>(R.id.btnMinus).setOnClickListener { onOperatorClicked("−") }
        findViewById<Button>(R.id.btnMultiply).setOnClickListener { onOperatorClicked("×") }
        findViewById<Button>(R.id.btnDivide).setOnClickListener { onOperatorClicked("÷") }
        findViewById<Button>(R.id.btnEquals).setOnClickListener { onEqualsClicked() }

        // Кнопка истории - УБЕРИТЕ ДУБЛИРУЮЩИЙСЯ setOnClickListener ОТСЮДА
        // historyButton.setOnClickListener { openHistoryActivity() } // УДАЛИТЕ ЭТУ СТРОКУ
    }

    private fun setupActionButtons() {
        clearButton.setOnClickListener { onClearClicked() }

        findViewById<Button>(R.id.btnPlusMinus).setOnClickListener { onPlusMinusClicked() }
        findViewById<Button>(R.id.btnPercent).setOnClickListener { onPercentClicked() }

        // Кнопка истории - ДОБАВЬТЕ ЗДЕСЬ (только один раз)
        historyButton.setOnClickListener {
            openHistoryActivity()
        }
    }

    private fun onNumberClicked(number: String) {
        if (isNewCalculation) {
            currentInput.clear()
            isNewCalculation = false
        }

        if (shouldResetInput) {
            currentInput.clear()
            shouldResetInput = false
        }

        // Проверка на множественные точки
        if (number == "." && currentInput.contains(".")) {
            return
        }

        // Не позволяем начинать с нескольких нулей
        if (number == "0" && currentInput.toString() == "0") {
            return
        }

        // Если текущий ввод "0", заменяем его на новое число
        if (currentInput.toString() == "0" && number != ".") {
            currentInput.clear()
        }

        currentInput.append(number)
        updateDisplay()
        updateClearButton()
    }

    private fun onOperatorClicked(operator: String) {
        if (currentInput.isNotEmpty()) {
            calculatePartial()
            lastOperator = operator
            shouldResetInput = true
        } else if (result != 0.0) {
            // Позволяем продолжить вычисления с предыдущим результатом
            lastOperator = operator
            shouldResetInput = true
        }
        hideHistoryButton()
    }

    private fun onEqualsClicked() {
        if (currentInput.isNotEmpty() && lastOperator.isNotEmpty()) {
            calculateFinal()
            showHistoryButton()
        }
    }

    private fun onClearClicked() {
        if (currentInput.isNotEmpty()) {
            currentInput.clear()
            display.text = "0"
            clearButton.text = "AC"
        } else {
            // Полный сброс
            currentInput.clear()
            result = 0.0
            lastOperator = ""
            display.text = "0"
            isNewCalculation = true
            hideHistoryButton()
        }
        updateClearButton()
    }

    private fun onPlusMinusClicked() {
        if (currentInput.isNotEmpty()) {
            val currentValue = currentInput.toString().toDouble()
            val newValue = -currentValue
            currentInput.clear()
            currentInput.append(formatNumber(newValue))
            updateDisplay()
        }
        hideHistoryButton()
    }

    private fun onPercentClicked() {
        if (currentInput.isNotEmpty()) {
            val currentValue = currentInput.toString().toDouble()
            val newValue = currentValue / 100
            currentInput.clear()
            currentInput.append(formatNumber(newValue))
            updateDisplay()
        }
        hideHistoryButton()
    }

    private fun calculatePartial() {
        val currentNumber = currentInput.toString().toDouble()

        when (lastOperator) {
            "+" -> result += currentNumber
            "−" -> result -= currentNumber
            "×" -> result *= currentNumber
            "÷" -> {
                if (currentNumber != 0.0) {
                    result /= currentNumber
                } else {
                    display.text = "Error"
                    return
                }
            }
            else -> result = currentNumber
        }
    }

    private fun calculateFinal() {
        calculatePartial()
        currentInput.clear()

        val formattedResult = formatNumber(result)
        currentInput.append(formattedResult)
        display.text = formattedResult
        lastOperator = ""
        shouldResetInput = true
        isNewCalculation = true

        // Сохраняем результат для истории
        CalculationHistory.addCalculation("= $formattedResult")
    }

    private fun formatNumber(number: Double): String {
        return if (number % 1 == 0.0) {
            number.toLong().toString()
        } else {
            // Ограничиваем количество знаков после запятой
            val df = DecimalFormat("#.#####")
            df.format(number)
        }
    }

    private fun updateDisplay() {
        display.text = currentInput.toString()
    }

    private fun updateClearButton() {
        clearButton.text = if (currentInput.isNotEmpty()) "C" else "AC"
    }

    private fun showHistoryButton() {
        historyButton.visibility = View.VISIBLE
        historyButton.text = "📊 ${display.text}"
    }

    private fun hideHistoryButton() {
        historyButton.visibility = View.GONE
    }

    // УБЕДИТЕСЬ ЧТО ЭТОТ МЕТОД ОБЪЯВЛЕН ТОЛЬКО ОДИН РАЗ
    private fun openHistoryActivity() {
        val intent = Intent(this, HistoryActivity::class.java)
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }
}