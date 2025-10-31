package com.example.homework_24

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class HistoryActivity : AppCompatActivity() {

    private lateinit var heartButton: ImageButton
    private lateinit var nextButton: Button
    private lateinit var dropdown: Spinner
    private lateinit var historyList: ListView
    private lateinit var emptyHistoryText: TextView
    private lateinit var backButton: ImageButton
    private var isHeartFilled = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        initializeViews()
        setupDropdown()
        setupClickListeners()
        setupHistoryList()
    }

    private fun initializeViews() {
        heartButton = findViewById(R.id.heartButton)
        nextButton = findViewById(R.id.nextButton)
        dropdown = findViewById(R.id.dropdown)
        historyList = findViewById(R.id.historyList)
        emptyHistoryText = findViewById(R.id.emptyHistoryText)
        backButton = findViewById(R.id.backButton)
    }

    private fun setupDropdown() {
        val items = arrayOf("All Calculations", "Recent", "Favorites")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, items)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dropdown.adapter = adapter

        dropdown.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                filterHistory(items[position])
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupClickListeners() {
        // Кнопка сердечка
        heartButton.setOnClickListener {
            toggleHeart()
        }

        // Кнопка Next - уничтожает все активности
        nextButton.setOnClickListener {
            finishAffinity() // Закрывает все активности приложения
        }

        // Кнопка назад
        backButton.setOnClickListener {
            finish() // Возврат к калькулятору
        }
    }

    private fun setupHistoryList() {
        val calculations = CalculationHistory.getCalculations()

        if (calculations.isEmpty()) {
            emptyHistoryText.visibility = View.VISIBLE
            historyList.visibility = View.GONE
        } else {
            emptyHistoryText.visibility = View.GONE
            historyList.visibility = View.VISIBLE

            val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, calculations)
            historyList.adapter = adapter

            historyList.setOnItemClickListener { parent, view, position, id ->
                val selectedCalculation = calculations[position]
                Toast.makeText(this, "Selected: $selectedCalculation", Toast.LENGTH_SHORT).show()

                // Можно добавить функционал для повторного использования вычисления
            }
        }
    }

    private fun filterHistory(filter: String) {
        val allCalculations = CalculationHistory.getCalculations()
        val filteredCalculations = when (filter) {
            "Recent" -> allCalculations.take(3) // Последние 3 вычисления
            "Favorites" -> allCalculations.filter { it.contains("❤") }
            else -> allCalculations
        }

        if (filteredCalculations.isEmpty()) {
            emptyHistoryText.visibility = View.VISIBLE
            historyList.visibility = View.GONE
            when (filter) {
                "Favorites" -> emptyHistoryText.text = "No favorite calculations\n\nAdd favorites by tapping the heart!"
                "Recent" -> emptyHistoryText.text = "No recent calculations\n\nPerform some calculations first!"
                else -> emptyHistoryText.text = "No calculations yet\n\nPerform some calculations in the calculator!"
            }
        } else {
            emptyHistoryText.visibility = View.GONE
            historyList.visibility = View.VISIBLE

            val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, filteredCalculations)
            historyList.adapter = adapter
        }
    }

    private fun toggleHeart() {
        isHeartFilled = !isHeartFilled

        if (isHeartFilled) {
            heartButton.setImageResource(R.drawable.ic_heart_filled)
            heartButton.setColorFilter(Color.RED)
            Toast.makeText(this, "Added to favorites! ❤", Toast.LENGTH_SHORT).show()

            // Добавляем текущее вычисление в избранное
            val currentCalculations = CalculationHistory.getCalculations()
            if (currentCalculations.isNotEmpty()) {
                val lastCalculation = currentCalculations.first()
                if (!lastCalculation.contains("❤")) {
                    CalculationHistory.addCalculation("$lastCalculation ❤")
                }
            }
        } else {
            heartButton.setImageResource(R.drawable.ic_heart_outline)
            heartButton.setColorFilter(Color.GRAY)
            Toast.makeText(this, "Removed from favorites", Toast.LENGTH_SHORT).show()
        }

        // Обновляем список если выбран фильтр Favorites
        if (dropdown.selectedItem == "Favorites") {
            filterHistory("Favorites")
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        // Плавный возврат к калькулятору
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }
}