package com.example.androidnumber

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.sqrt

class MainActivity : AppCompatActivity() {

    private lateinit var etNumberInput: EditText
    private lateinit var rbOdd: RadioButton
    private lateinit var rbPrime: RadioButton
    private lateinit var rbPerfect: RadioButton
    private lateinit var rbEven: RadioButton
    private lateinit var rbSquare: RadioButton
    private lateinit var rbFibonacci: RadioButton

    private lateinit var lvResults: ListView
    private lateinit var tvNoResults: TextView
    private lateinit var adapter: ArrayAdapter<Int>
    private val numbersList = mutableListOf<Int>()

    private var programmaticChange = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etNumberInput = findViewById(R.id.etNumberInput)
        rbOdd = findViewById(R.id.rbOdd)
        rbPrime = findViewById(R.id.rbPrime)
        rbPerfect = findViewById(R.id.rbPerfect)
        rbEven = findViewById(R.id.rbEven)
        rbSquare = findViewById(R.id.rbSquare)
        rbFibonacci = findViewById(R.id.rbFibonacci)

        lvResults = findViewById(R.id.lvResults)
        tvNoResults = findViewById(R.id.tvNoResults)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, numbersList)
        lvResults.adapter = adapter

        val radios = listOf(rbOdd, rbPrime, rbPerfect, rbEven, rbSquare, rbFibonacci)

        if (!radios.any { it.isChecked }) {
            rbOdd.isChecked = true
        }

        radios.forEach { rb ->
            rb.setOnCheckedChangeListener { _, isChecked ->
                if (programmaticChange) return@setOnCheckedChangeListener
                if (isChecked) {
                    programmaticChange = true
                    radios.filter { it != rb }.forEach { it.isChecked = false }
                    programmaticChange = false

                    updateNumberList()
                } else {
                    if (!radios.any { it.isChecked }) {
                        programmaticChange = true
                        rbOdd.isChecked = true
                        programmaticChange = false
                        updateNumberList()
                    }
                }
            }
        }

        etNumberInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateNumberList()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        updateNumberList()
    }

    private fun updateNumberList() {
        val inputText = etNumberInput.text.toString()
        val limit = inputText.toIntOrNull() ?: 0

        numbersList.clear()

        val selectedType = when {
            rbOdd.isChecked -> "odd"
            rbEven.isChecked -> "even"
            rbPrime.isChecked -> "prime"
            rbSquare.isChecked -> "square"
            rbPerfect.isChecked -> "perfect"
            rbFibonacci.isChecked -> "fibo"
            else -> "odd"
        }

        if (limit > 0) {
            for (i in 1 until limit) {
                val isTypeMatch = when (selectedType) {
                    "odd" -> isOdd(i)
                    "even" -> isEven(i)
                    "prime" -> isPrime(i)
                    "square" -> isSquare(i)
                    "perfect" -> isPerfect(i)
                    "fibo" -> isFibonacci(i)
                    else -> false
                }
                if (isTypeMatch) numbersList.add(i)
            }
        }

        if (numbersList.isEmpty()) {
            lvResults.visibility = View.GONE
            tvNoResults.visibility = View.VISIBLE
        } else {
            lvResults.visibility = View.VISIBLE
            tvNoResults.visibility = View.GONE
        }
        adapter.notifyDataSetChanged()
    }

    private fun isOdd(n: Int): Boolean = n % 2 != 0
    private fun isEven(n: Int): Boolean = n % 2 == 0

    private fun isPrime(n: Int): Boolean {
        if (n <= 1) return false
        val r = sqrt(n.toDouble()).toInt()
        for (i in 2..r) if (n % i == 0) return false
        return true
    }

    private fun isSquare(n: Int): Boolean {
        if (n < 1) return false
        val r = sqrt(n.toDouble()).toInt()
        return r * r == n
    }

    private fun isPerfect(n: Int): Boolean {
        if (n <= 1) return false
        var sum = 1
        val r = sqrt(n.toDouble()).toInt()
        for (i in 2..r) {
            if (n % i == 0) {
                sum += i
                if (i * i != n) sum += n / i
            }
        }
        return sum == n
    }

    private fun isFibonacci(n: Int): Boolean {
        if (n < 0) return false
        fun isSquareLong(x: Long): Boolean {
            if (x < 0) return false
            val s = sqrt(x.toDouble()).toLong()
            return s * s == x
        }
        val x1 = 5L * n * n + 4
        val x2 = 5L * n * n - 4
        return isSquareLong(x1) || isSquareLong(x2)
    }
}
