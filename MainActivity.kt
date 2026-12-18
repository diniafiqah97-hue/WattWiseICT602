package com.example.wattwiseict602

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.slider.Slider
import com.google.android.material.snackbar.Snackbar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var db: BillDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = BillDatabaseHelper(this)

        val toolbar = findViewById<MaterialToolbar>(R.id.topAppBar)
        toolbar.title = getString(R.string.app_name)
        toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_history -> {
                    startActivity(Intent(this, HistoryActivity::class.java))
                    true
                }
                R.id.action_about -> {
                    startActivity(Intent(this, AboutActivity::class.java))
                    true
                }
                else -> false
            }
        }

        val spinnerMonth = findViewById<Spinner>(R.id.spinnerMonth)
        val etUnits = findViewById<EditText>(R.id.etUnits)
        val sliderRebate = findViewById<Slider>(R.id.sliderRebate)
        val tvRebateLabel = findViewById<TextView>(R.id.tvRebateLabel)
        val btnCalculate = findViewById<Button>(R.id.btnCalculate)
        val tvTotalCharges = findViewById<TextView>(R.id.tvTotalCharges)
        val tvFinalCost = findViewById<TextView>(R.id.tvFinalCost)

        spinnerMonth.adapter = ArrayAdapter.createFromResource(
            this, R.array.months_array, android.R.layout.simple_spinner_dropdown_item
        )

        sliderRebate.valueFrom = 0f
        sliderRebate.valueTo = 5f
        sliderRebate.stepSize = 0.5f
        sliderRebate.addOnChangeListener { _, value, _ ->
            tvRebateLabel.text = String.format(Locale.US, "Rebate: %.1f%%", value)
        }

        btnCalculate.setOnClickListener {
            val units = etUnits.text.toString().trim().toDoubleOrNull()
            if (units == null || units < 1.0 || units > 1000.0) {
                etUnits.error = "Enter kWh between 1 and 1000"
                Snackbar.make(btnCalculate, "Notice: Electricity usage must be 1–1000 kWh.", Snackbar.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val month = spinnerMonth.selectedItem.toString()
            val rebate = sliderRebate.value.toDouble()
            val totalCharges = BillCalculator.calculateTotalCharges(units)
            val finalCost = BillCalculator.calculateFinalCost(totalCharges, rebate)

            tvTotalCharges.text = String.format(Locale.US, "Total Charges: RM %.2f", totalCharges)
            tvFinalCost.text = String.format(Locale.US, "Final Cost: RM %.2f", finalCost)

            db.insertBill(
                BillRecord(
                    month = month,
                    unitsKwh = units,
                    rebatePercent = rebate,
                    totalCharges = totalCharges,
                    finalCost = finalCost
                )
            )
            Snackbar.make(btnCalculate, "Saved $month bill to local database.", Snackbar.LENGTH_SHORT).show()
        }
    }
}