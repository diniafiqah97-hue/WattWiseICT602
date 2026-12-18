package com.example.wattwiseict602

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.slider.Slider
import java.util.Locale

class DetailActivity : AppCompatActivity() {

    private lateinit var db: BillDatabaseHelper
    private var billId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)
        title = "Bill Details"

        db = BillDatabaseHelper(this)
        billId = intent.getLongExtra("bill_id", -1L)

        val spinnerMonth = findViewById<Spinner>(R.id.spinnerDetailMonth)
        val etUnits = findViewById<EditText>(R.id.etDetailUnits)
        val sliderRebate = findViewById<Slider>(R.id.sliderDetailRebate)
        val tvRebate = findViewById<TextView>(R.id.tvDetailRebate)
        val tvTotal = findViewById<TextView>(R.id.tvDetailTotal)
        val tvFinal = findViewById<TextView>(R.id.tvDetailFinal)
        val btnUpdate = findViewById<Button>(R.id.btnUpdateBill)
        val btnDelete = findViewById<Button>(R.id.btnDeleteBill)

        val months = resources.getStringArray(R.array.months_array)
        spinnerMonth.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, months)

        sliderRebate.valueFrom = 0f
        sliderRebate.valueTo = 5f
        sliderRebate.stepSize = 0.5f

        val record = db.getBillById(billId)
        if (record == null) {
            Toast.makeText(this, "Record not found.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val monthIndex = months.indexOf(record.month).coerceAtLeast(0)
        spinnerMonth.setSelection(monthIndex)
        etUnits.setText(record.unitsKwh.toString())
        val initialSlider = record.rebatePercent.toFloat().coerceIn(0f, 5f)
        sliderRebate.value = initialSlider
        tvRebate.text = String.format(Locale.US, "Rebate: %.1f%%", initialSlider)
        tvTotal.text = String.format(Locale.US, "Total Charges: RM %.2f", record.totalCharges)
        tvFinal.text = String.format(Locale.US, "Final Cost: RM %.2f", record.finalCost)

        sliderRebate.addOnChangeListener { _, value, _ ->
            tvRebate.text = String.format(Locale.US, "Rebate: %.1f%%", value)
        }

        btnUpdate.setOnClickListener {
            val units = etUnits.text.toString().trim().toDoubleOrNull()
            if (units == null || units < 1.0 || units > 1000.0) {
                etUnits.error = "Enter kWh between 1 and 1000"
                return@setOnClickListener
            }
            val month = spinnerMonth.selectedItem.toString()
            val rebate = sliderRebate.value.toDouble()
            val totalCharges = BillCalculator.calculateTotalCharges(units)
            val finalCost = BillCalculator.calculateFinalCost(totalCharges, rebate)

            db.updateBill(
                BillRecord(
                    id = billId,
                    month = month,
                    unitsKwh = units,
                    rebatePercent = rebate,
                    totalCharges = totalCharges,
                    finalCost = finalCost
                )
            )
            tvTotal.text = String.format(Locale.US, "Total Charges: RM %.2f", totalCharges)
            tvFinal.text = String.format(Locale.US, "Final Cost: RM %.2f", finalCost)
            Toast.makeText(this, "Updated $month bill.", Toast.LENGTH_SHORT).show()
        }

        btnDelete.setOnClickListener {
            db.deleteBill(billId)
            Toast.makeText(this, "Deleted bill record.", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}