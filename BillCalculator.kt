package com.example.wattwiseict602

object BillCalculator {
    fun calculateTotalCharges(units: Double): Double {
        var remaining = units.coerceAtLeast(0.0)
        var total = 0.0

        val b1 = minOf(remaining, 200.0)
        total += b1 * 0.218
        remaining -= b1

        if (remaining > 0.0) {
            val b2 = minOf(remaining, 100.0)
            total += b2 * 0.334
            remaining -= b2
        }
        if (remaining > 0.0) {
            val b3 = minOf(remaining, 300.0)
            total += b3 * 0.516
            remaining -= b3
        }
        if (remaining > 0.0) {
            total += remaining * 0.546
        }
        return total
    }

    fun calculateFinalCost(totalCharges: Double, rebatePercent: Double): Double {
        val clampedRebate = rebatePercent.coerceIn(0.0, 5.0)
        return totalCharges - (totalCharges * (clampedRebate / 100.0))
    }
}