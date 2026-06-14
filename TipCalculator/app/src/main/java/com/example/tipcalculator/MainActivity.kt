package com.example.tipcalculator

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * Главный экран приложения «Калькулятор чаевых».
 *
 * Считывает данные из полей ввода, вызывает [TipCalculator] и отображает
 * результат либо сообщение об ошибке.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var editBill: EditText
    private lateinit var editPercent: EditText
    private lateinit var editPeople: EditText
    private lateinit var radioRounding: RadioGroup
    private lateinit var buttonCalculate: Button

    private lateinit var textError: TextView
    private lateinit var textTip: TextView
    private lateinit var textTotal: TextView
    private lateinit var textPerPerson: TextView

    // Формат с двумя знаками после запятой и запятой в качестве разделителя.
    private val formatter: DecimalFormat = DecimalFormat(
        "0.00",
        DecimalFormatSymbols(Locale("ru", "RU")).apply { decimalSeparator = ',' }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        editBill = findViewById(R.id.editBill)
        editPercent = findViewById(R.id.editPercent)
        editPeople = findViewById(R.id.editPeople)
        radioRounding = findViewById(R.id.radioRounding)
        buttonCalculate = findViewById(R.id.buttonCalculate)

        textError = findViewById(R.id.textError)
        textTip = findViewById(R.id.textTip)
        textTotal = findViewById(R.id.textTotal)
        textPerPerson = findViewById(R.id.textPerPerson)

        buttonCalculate.setOnClickListener { onCalculate() }
    }

    /**
     * Обработчик нажатия кнопки «Рассчитать».
     */
    private fun onCalculate() {
        try {
            val bill: BigDecimal = TipCalculator.parseBill(editBill.text.toString())
            val percent: Int = TipCalculator.parsePercent(editPercent.text.toString())
            val people: Int = TipCalculator.parsePeople(editPeople.text.toString())
            val rounding = selectedRounding()

            val result = TipCalculator.calculate(bill, percent, people, rounding)

            showResult(result)
        } catch (e: ValidationException) {
            showError(e.message ?: "Некорректные данные")
        }
    }

    /**
     * Определяет выбранный пользователем способ округления.
     */
    private fun selectedRounding(): RoundingMode2 = when (radioRounding.checkedRadioButtonId) {
        R.id.radioDown -> RoundingMode2.DOWN
        R.id.radioUp -> RoundingMode2.UP
        else -> RoundingMode2.NEAREST
    }

    /**
     * Отображает результаты расчёта и скрывает блок ошибки.
     */
    private fun showResult(result: TipResult) {
        textError.visibility = TextView.GONE

        textTip.text = getString(R.string.result_tip, formatter.format(result.tip))
        textTotal.text = getString(R.string.result_total, formatter.format(result.total))
        textPerPerson.text =
            getString(R.string.result_per_person, formatter.format(result.perPerson))

        textTip.visibility = TextView.VISIBLE
        textTotal.visibility = TextView.VISIBLE
        textPerPerson.visibility = TextView.VISIBLE
    }

    /**
     * Отображает сообщение об ошибке и скрывает блок результатов.
     */
    private fun showError(message: String) {
        textTip.visibility = TextView.GONE
        textTotal.visibility = TextView.GONE
        textPerPerson.visibility = TextView.GONE

        textError.text = message
        textError.visibility = TextView.VISIBLE
    }
}
