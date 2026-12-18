package com.example.wattwiseict602

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class HistoryActivity : AppCompatActivity() {

    private lateinit var db: BillDatabaseHelper
    private lateinit var listView: ListView
    private var records: List<BillRecord> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)
        title = "Saved Bills"

        db = BillDatabaseHelper(this)
        listView = findViewById(R.id.lvBills)

        listView.setOnItemClickListener { _, _, position, _ ->
            val selected = records[position]
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("bill_id", selected.id)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        records = db.getAllBills()
        val items = records.map { String.format(Locale.US, "%s  -  RM %.2f", it.month, it.finalCost) }
        listView.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, items)
    }
}