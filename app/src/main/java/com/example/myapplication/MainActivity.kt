package com.example.kursachv2

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.graphics.Color
import android.widget.*
import androidx.appcompat.app.AlertDialog

class MainActivity : AppCompatActivity() {

    private var totalAmount = 0
    private val expensesList = mutableListOf<String>()
    private lateinit var adapter: ArrayAdapter<String>


    private val categoryColors = mapOf(
        "🚕 Такси" to "#FF5252",
        "🚌 Автобус" to "#2196F3",
        "🚇 Метро" to "#4CAF50",
        "⛽ Бензин" to "#FF9800",
        "🅿️ Парковка" to "#9C27B0"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 60, 40, 40)
            setBackgroundColor(Color.parseColor("#F5F5F5"))
        }

        val title = TextView(this).apply {
            text = "🚗 Учет транспортных расходов"
            textSize = 22f
            setTextColor(Color.parseColor("#2E7D32"))
            setPadding(0, 0, 0, 30)
            textAlignment = TextView.TEXT_ALIGNMENT_CENTER
        }

        val totalCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
            setPadding(30, 30, 30, 30)
            elevation = 5f
        }

        val totalLabel = TextView(this).apply {
            text = "ОБЩАЯ СУММА"
            textSize = 14f
            setTextColor(Color.parseColor("#757575"))
        }

        val totalText = TextView(this).apply {
            text = "$totalAmount руб"
            textSize = 28f
            setTextColor(Color.parseColor("#D32F2F"))
            setTextIsSelectable(true)
        }

        totalCard.addView(totalLabel)
        totalCard.addView(totalText)

        val inputCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
            setPadding(30, 30, 30, 30)
            elevation = 5f
        }

        val categoryLabel = TextView(this).apply {
            text = "КАТЕГОРИЯ"
            textSize = 14f
            setTextColor(Color.parseColor("#757575"))
            setPadding(0, 0, 0, 10)
        }

        val categorySpinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                arrayOf("🚕 Такси", "🚌 Автобус", "🚇 Метро", "⛽ Бензин", "🅿️ Парковка")
            )
            setPadding(20, 20, 20, 20)
        }

        val amountLabel = TextView(this).apply {
            text = "СУММА (руб)"
            textSize = 14f
            setTextColor(Color.parseColor("#757575"))
            setPadding(0, 20, 0, 10)
        }

        val amountInput = EditText(this).apply {
            hint = "Введите сумму..."
            setPadding(30, 25, 30, 25)
            setBackgroundResource(android.R.drawable.edit_text)
        }

        val quickAmountsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 10, 0, 20)
        }

        val quickAmounts = listOf(50, 100, 200, 500)
        quickAmounts.forEach { amount ->
            val quickButton = Button(this).apply {
                text = "$amount"
                setBackgroundColor(Color.parseColor("#E3F2FD"))
                setTextColor(Color.parseColor("#1976D2"))
                setPadding(15, 10, 15, 10)
                textSize = 12f
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1.0f
                ).apply { setMargins(5, 0, 5, 0) }

                setOnClickListener {
                    amountInput.setText(amount.toString())
                }
            }
            quickAmountsLayout.addView(quickButton)
        }

        val buttonsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val addButton = Button(this).apply {
            text = "➕ ДОБАВИТЬ"
            setBackgroundColor(Color.parseColor("#4CAF50"))
            setTextColor(Color.WHITE)
            setPadding(40, 25, 40, 25)
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1.0f
            ).apply { setMargins(0, 0, 10, 0) }

            setOnClickListener {
                addExpense(amountInput, categorySpinner, totalText)
            }
        }

        val statsButton = Button(this).apply {
            text = "📊 СТАТИСТИКА"
            setBackgroundColor(Color.parseColor("#2196F3"))
            setTextColor(Color.WHITE)
            setPadding(40, 25, 40, 25)
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1.0f
            ).apply { setMargins(5, 0, 5, 0) }

            setOnClickListener {
                showStatistics()
            }
        }

        val clearButton = Button(this).apply {
            text = "🗑️ ОБНУЛИТЬ"
            setBackgroundColor(Color.parseColor("#FF9800"))
            setTextColor(Color.WHITE)
            setPadding(40, 25, 40, 25)
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1.0f
            ).apply { setMargins(10, 0, 0, 0) }

            setOnClickListener {
                clearAllExpenses(totalText)
            }
        }

        buttonsLayout.addView(addButton)
        buttonsLayout.addView(statsButton)
        buttonsLayout.addView(clearButton)

        val listLabel = TextView(this).apply {
            text = "ИСТОРИЯ РАСХОДОВ"
            textSize = 16f
            setTextColor(Color.parseColor("#2E7D32"))
            setPadding(0, 30, 0, 15)
        }

        val expensesListView = ListView(this).apply {
            setBackgroundColor(Color.WHITE)
            divider = getDrawable(android.R.drawable.divider_horizontal_bright)
            dividerHeight = 2
        }

        adapter = object : ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, expensesList) {
            override fun getView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
                val view = super.getView(position, convertView, parent)
                val textView = view.findViewById<TextView>(android.R.id.text1)

                val expense = expensesList[position]
                val category = expense.substringBefore(":")
                val color = categoryColors[category] ?: "#000000"
                textView.setTextColor(Color.parseColor(color))

                textView.textSize = 16f
                textView.setPadding(30, 20, 30, 20)
                return view
            }
        }

        expensesListView.adapter = adapter

        expensesListView.onItemLongClickListener = AdapterView.OnItemLongClickListener { _, _, position, _ ->
            deleteExpense(position, totalText)
            true
        }

        inputCard.addView(categoryLabel)
        inputCard.addView(categorySpinner)
        inputCard.addView(amountLabel)
        inputCard.addView(amountInput)
        inputCard.addView(quickAmountsLayout)
        inputCard.addView(buttonsLayout)

        mainLayout.addView(title)
        mainLayout.addView(totalCard)
        mainLayout.addView(inputCard)
        mainLayout.addView(listLabel)
        mainLayout.addView(expensesListView)

        setContentView(mainLayout)
    }

    private fun addExpense(amountInput: EditText, categorySpinner: Spinner, totalText: TextView) {
        val amountText = amountInput.text.toString()
        if (amountText.isEmpty()) {
            Toast.makeText(this, "Введите сумму!", Toast.LENGTH_SHORT).show()
            return
        }

        val amount = amountText.toInt()
        val category = categorySpinner.selectedItem as String

        totalAmount += amount
        val expense = "$category: $amount руб"
        expensesList.add(0, expense)

        adapter.notifyDataSetChanged()
        totalText.text = "$totalAmount руб"
        amountInput.text.clear()

        Toast.makeText(this, "✅ Добавлено: $amount руб", Toast.LENGTH_SHORT).show()
    }

    private fun deleteExpense(position: Int, totalText: TextView) {
        val expenseText = expensesList[position]
        val amount = extractAmount(expenseText) // Используем нашу новую функцию

        totalAmount -= amount
        expensesList.removeAt(position)
        adapter.notifyDataSetChanged()
        totalText.text = "$totalAmount руб"

        Toast.makeText(this, "🗑️ Расход удален", Toast.LENGTH_SHORT).show()
    }

    private fun clearAllExpenses(totalText: TextView) {
        if (expensesList.isEmpty()) {
            Toast.makeText(this, "Нет данных для очистки!", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("⚠️ ОБНУЛЕНИЕ")
            .setMessage("Вы уверены, что хотите удалить ВСЕ расходы? (${expensesList.size} записей)")
            .setPositiveButton("ДА, УДАЛИТЬ") { dialog, _ ->
                totalAmount = 0
                expensesList.clear()
                adapter.notifyDataSetChanged()
                totalText.text = "0 руб"
                Toast.makeText(this, "✅ Все данные очищены!", Toast.LENGTH_LONG).show()
                dialog.dismiss()
            }
            .setNegativeButton("ОТМЕНА") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }


    private fun showStatistics() {
        if (expensesList.isEmpty()) {
            Toast.makeText(this, "Нет данных для статистики!", Toast.LENGTH_SHORT).show()
            return
        }

        try {

            val stats = mutableMapOf<String, Int>()
            expensesList.forEach { expense ->
                try {
                    val category = expense.substringBefore(":")
                    val amountMatch = Regex("""(\d+)\s*руб""").find(expense)
                    val amount = amountMatch?.groups?.get(1)?.value?.toIntOrNull() ?: 0
                    stats[category] = stats.getOrDefault(category, 0) + amount
                } catch (e: Exception) {

                }
            }

            val recalculatedTotal = stats.values.sum()

            val sortedStats = stats.toList().sortedByDescending { (_, amount) -> amount }

            val message = StringBuilder("📈 СТАТИСТИКА РАСХОДОВ:\n\n")
            sortedStats.forEach { (category, amount) ->
                val percentage = if (recalculatedTotal > 0)
                    String.format("%.1f", (amount * 100.0 / recalculatedTotal))
                else "0"
                message.append("• $category: $amount руб ($percentage%)\n")
            }
            message.append("\n💰 ВСЕГО: $recalculatedTotal руб")

            AlertDialog.Builder(this)
                .setTitle("📊 Статистика по категориям")
                .setMessage(message.toString())
                .setPositiveButton("OK") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        } catch (e: Exception) {
            showSimpleStatistics()
        }
    }

    private fun showSimpleStatistics() {
        val taxiTotal = expensesList.filter { it.contains("Такси") }
            .sumOf { extractAmount(it) }
        val busTotal = expensesList.filter { it.contains("Автобус") }
            .sumOf { extractAmount(it) }
        val metroTotal = expensesList.filter { it.contains("Метро") }
            .sumOf { extractAmount(it) }
        val fuelTotal = expensesList.filter { it.contains("Бензин") }
            .sumOf { extractAmount(it) }
        val parkingTotal = expensesList.filter { it.contains("Парковка") }
            .sumOf { extractAmount(it) }

        val simpleTotal = taxiTotal + busTotal + metroTotal + fuelTotal + parkingTotal
        val displayTotal = if (simpleTotal > 0) simpleTotal else totalAmount

        val message = """
            📊 СТАТИСТИКА:
            
            🚕 Такси: $taxiTotal руб
            🚌 Автобус: $busTotal руб
            🚇 Метро: $metroTotal руб
            ⛽ Бензин: $fuelTotal руб
            🅿️ Парковка: $parkingTotal руб
            
            💰 ВСЕГО: $displayTotal руб
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("📊 Статистика расходов")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun extractAmount(expense: String): Int {
        return try {
            val amountMatch = Regex("""(\d+)\s*руб""").find(expense)
            amountMatch?.groups?.get(1)?.value?.toIntOrNull() ?: 0
        } catch (e: Exception) {
            0
        }
    }
}