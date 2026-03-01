package com.matthew.lab1

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.*

class MainActivity : Activity() {

    companion object {
        private const val NO_PERIOD_MSG = "Выберите период"
        private const val NO_BROWSER_MSG = "Не найдено приложение для открытия ссылки"
        private const val BASE_URL = "https://www.gismeteo.ru/weather-"


        private val CITY_CODE_MAP = mapOf(
            "Нижний Новгород" to "nizhny-novgorod-4355",
            "Москва" to "moscow-4368",
            "Санкт-Петербург" to "sankt-peterburg-4079",
            "Казань" to "kazan-4364",
            "Краснодар" to "krasnodar-5136",
            "Сочи" to "sochi-5233"
        )

        private val PERIOD_PATH_MAP = mapOf(
            "Сегодня" to "",
            "Завтра" to "tomorrow/",
            "На 3 дня" to "3-days/",
            "На 10 дней" to "10-days/"
        )

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupSpinner()
        setupListeners()
    }

    private fun setupSpinner() {
        val spinner = findViewById<Spinner>(R.id.citySpinner)
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            CITY_CODE_MAP.keys.toTypedArray()
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        spinner.adapter = adapter
    }

    private fun setupListeners() {
        val startButton = findViewById<Button>(R.id.startButton)
        startButton.setOnClickListener {
            handleStartButtonClick()
        }
    }

    private fun handleStartButtonClick() {
        val selectedCity = getSelectedCity()
        val selectedPeriod = getSelectedPeriod()

        if (selectedPeriod == null) {
            Toast.makeText(this, NO_PERIOD_MSG, Toast.LENGTH_SHORT).show()
            return
        }

        val url = buildWeatherUrl(selectedCity, selectedPeriod)
        openUrl(url)
    }

    private fun getSelectedCity(): String {
        val spinner = findViewById<Spinner>(R.id.citySpinner)
        return spinner.selectedItem.toString()
    }

    private fun getSelectedPeriod(): String? {
        val radioGroup = findViewById<RadioGroup>(R.id.periodRadioGroup)
        val selectedPeriodId = radioGroup.checkedRadioButtonId

        return if (selectedPeriodId != -1) {
            findViewById<RadioButton>(selectedPeriodId).text.toString()
        } else {
            null
        }
    }

    private fun buildWeatherUrl(city: String, period: String): String? {
        val cityCode = CITY_CODE_MAP[city] ?: return null
        val periodPath = PERIOD_PATH_MAP[period] ?: return null
        return "$BASE_URL$cityCode/$periodPath"
    }

    private fun openUrl(url: String?) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        intent.addCategory(Intent.CATEGORY_BROWSABLE)

        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent)
        } else {
            Toast.makeText(this, NO_BROWSER_MSG, Toast.LENGTH_SHORT).show()
        }
    }
}