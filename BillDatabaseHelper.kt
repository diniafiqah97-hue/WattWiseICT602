package com.example.wattwiseict602

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class BillDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "electricity_bills.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE bills (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                month TEXT NOT NULL,
                units_kwh REAL NOT NULL,
                rebate_percent REAL NOT NULL,
                total_charges REAL NOT NULL,
                final_cost REAL NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS bills")
        onCreate(db)
    }

    fun insertBill(record: BillRecord): Long {
        val values = ContentValues().apply {
            put("month", record.month)
            put("units_kwh", record.unitsKwh)
            put("rebate_percent", record.rebatePercent)
            put("total_charges", record.totalCharges)
            put("final_cost", record.finalCost)
        }
        return writableDatabase.insert("bills", null, values)
    }

    fun getAllBills(): List<BillRecord> {
        val list = mutableListOf<BillRecord>()
        readableDatabase.rawQuery("SELECT * FROM bills ORDER BY id DESC", null).use { c ->
            while (c.moveToNext()) {
                list.add(
                    BillRecord(
                        id = c.getLong(c.getColumnIndexOrThrow("id")),
                        month = c.getString(c.getColumnIndexOrThrow("month")),
                        unitsKwh = c.getDouble(c.getColumnIndexOrThrow("units_kwh")),
                        rebatePercent = c.getDouble(c.getColumnIndexOrThrow("rebate_percent")),
                        totalCharges = c.getDouble(c.getColumnIndexOrThrow("total_charges")),
                        finalCost = c.getDouble(c.getColumnIndexOrThrow("final_cost"))
                    )
                )
            }
        }
        return list
    }

    fun getBillById(id: Long): BillRecord? {
        readableDatabase.rawQuery("SELECT * FROM bills WHERE id = ?", arrayOf(id.toString())).use { c ->
            if (!c.moveToFirst()) return null
            return BillRecord(
                id = c.getLong(c.getColumnIndexOrThrow("id")),
                month = c.getString(c.getColumnIndexOrThrow("month")),
                unitsKwh = c.getDouble(c.getColumnIndexOrThrow("units_kwh")),
                rebatePercent = c.getDouble(c.getColumnIndexOrThrow("rebate_percent")),
                totalCharges = c.getDouble(c.getColumnIndexOrThrow("total_charges")),
                finalCost = c.getDouble(c.getColumnIndexOrThrow("final_cost"))
            )
        }
    }

    fun updateBill(record: BillRecord): Int {
        val values = ContentValues().apply {
            put("month", record.month)
            put("units_kwh", record.unitsKwh)
            put("rebate_percent", record.rebatePercent)
            put("total_charges", record.totalCharges)
            put("final_cost", record.finalCost)
        }
        return writableDatabase.update("bills", values, "id = ?", arrayOf(record.id.toString()))
    }

    fun deleteBill(id: Long): Int {
        return writableDatabase.delete("bills", "id = ?", arrayOf(id.toString()))
    }
}