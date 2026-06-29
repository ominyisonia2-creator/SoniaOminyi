package com.example.soniaominyi

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import net.objecthunter.exp4j.ExpressionBuilder
import java.lang.Exception

class MainActivity : AppCompatActivity() {

    // Display views
    private lateinit var tvDisplay: TextView
    private lateinit var tvHistory: TextView
    private lateinit var modeSpinner: Spinner

    // Layout panels
    private lateinit var layoutStandard: View
    private lateinit var layoutMatrix: View
    private lateinit var layoutStatistics: View

    // State trackers for standard/scientific parser
    private var lastNumeric: Boolean = false
    private var stateError: Boolean = false
    private var lastDot: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Initialize display components
        tvDisplay = findViewById(R.id.tvDisplay)
        tvHistory = findViewById(R.id.tvHistory)
        modeSpinner = findViewById(R.id.modeSpinner)

        // 2. Initialize layout panel views
        layoutStandard = findViewById(R.id.layoutStandard)
        layoutMatrix = findViewById(R.id.layoutMatrix)
        layoutStatistics = findViewById(R.id.layoutStatistics)

        // 3. Set up the Mode Toggle (Spinner) Controller
        setupModeSelector()

        // 4. Initialize all feature click-listeners
        setNumericOnClickListener()
        setOperatorOnClickListener()
        setupMatrixCalculations()
        setupStatisticsCalculations()
    }

    private fun setupModeSelector() {
        modeSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                // Hide all panels initially
                layoutStandard.visibility = View.GONE
                layoutMatrix.visibility = View.GONE
                layoutStatistics.visibility = View.GONE

                // Show selected panel
                when (position) {
                    0 -> layoutStandard.visibility = View.VISIBLE
                    1 -> layoutMatrix.visibility = View.VISIBLE
                    2 -> layoutStatistics.visibility = View.VISIBLE
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setNumericOnClickListener() {
        val listener = View.OnClickListener { v ->
            val button = v as Button
            if (stateError) {
                tvDisplay.text = button.text
                stateError = false
            } else {
                if (tvDisplay.text.toString() == "0") {
                    tvDisplay.text = button.text
                } else {
                    tvDisplay.append(button.text)
                }
            }
            lastNumeric = true
        }
        val ids = intArrayOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )
        for (id in ids) {
            findViewById<Button>(id).setOnClickListener(listener)
        }
    }

    private fun setOperatorOnClickListener() {
        val listener = View.OnClickListener { v ->
            val button = v as Button
            val text = button.text.toString()

            when (text) {
                "C" -> {
                    tvDisplay.text = "0"
                    tvHistory.text = ""
                    lastNumeric = false
                    stateError = false
                    lastDot = false
                }
                "=" -> onEqual()
                "." -> {
                    if (lastNumeric && !stateError && !lastDot) {
                        tvDisplay.append(".")
                        lastNumeric = false
                        lastDot = true
                    }
                }
                else -> {
                    if (lastNumeric && !stateError) {
                        tvDisplay.append(text)
                        lastNumeric = false
                        lastDot = false
                    }
                }
            }
        }
        val ids = intArrayOf(
            R.id.btnC, R.id.btnLeftParenthesis, R.id.btnRightParenthesis,
            R.id.btnDiv, R.id.btnMul, R.id.btnSub, R.id.btnAdd,
            R.id.btnDot, R.id.btnEqual
        )
        for (id in ids) {
            findViewById<Button>(id).setOnClickListener(listener)
        }
    }

    private fun onEqual() {
        if (lastNumeric && !stateError) {
            val txt = tvDisplay.text.toString().replace("x", "*")
            val expression = ExpressionBuilder(txt).build()
            try {
                val result = expression.evaluate()
                tvHistory.text = tvDisplay.text
                tvDisplay.text = result.toString()
                lastDot = true // Result might have a dot
            } catch (ex: Exception) {
                tvDisplay.text = "Error"
                stateError = true
                lastNumeric = false
            }
        }
    }

    private fun setupMatrixCalculations() {
        val btnCalc = findViewById<Button>(R.id.btnCalcDeterminant)
        btnCalc.setOnClickListener {
            try {
                val m = Array(3) { DoubleArray(3) }
                m[0][0] = findViewById<EditText>(R.id.m00).text.toString().toDouble()
                m[0][1] = findViewById<EditText>(R.id.m01).text.toString().toDouble()
                m[0][2] = findViewById<EditText>(R.id.m02).text.toString().toDouble()
                m[1][0] = findViewById<EditText>(R.id.m10).text.toString().toDouble()
                m[1][1] = findViewById<EditText>(R.id.m11).text.toString().toDouble()
                m[1][2] = findViewById<EditText>(R.id.m12).text.toString().toDouble()
                m[2][0] = findViewById<EditText>(R.id.m20).text.toString().toDouble()
                m[2][1] = findViewById<EditText>(R.id.m21).text.toString().toDouble()
                m[2][2] = findViewById<EditText>(R.id.m22).text.toString().toDouble()

                val det = m[0][0] * (m[1][1] * m[2][2] - m[1][2] * m[2][1]) -
                        m[0][1] * (m[1][0] * m[2][2] - m[1][2] * m[2][0]) +
                        m[0][2] * (m[1][0] * m[2][1] - m[1][1] * m[2][0])

                tvDisplay.text = det.toString()
                tvHistory.text = "Determinant"
            } catch (e: Exception) {
                tvDisplay.text = "Input Error"
            }
        }
    }

    private fun setupStatisticsCalculations() {
        val btnCalc = findViewById<Button>(R.id.btnCalcStats)
        val etInput = findViewById<EditText>(R.id.etStatsInput)
        btnCalc.setOnClickListener {
            try {
                val input = etInput.text.toString()
                val nums = input.split(",").filter { it.isNotBlank() }.map { it.trim().toDouble() }.sorted()
                if (nums.isEmpty()) return@setOnClickListener

                val mean = nums.average()
                val median = if (nums.size % 2 == 0) {
                    (nums[nums.size / 2] + nums[nums.size / 2 - 1]) / 2.0
                } else {
                    nums[nums.size / 2]
                }

                tvDisplay.text = "Mean: %.2f".format(mean)
                tvHistory.text = "Median: %.2f".format(median)
            } catch (e: Exception) {
                tvDisplay.text = "Input Error"
            }
        }
    }
}
