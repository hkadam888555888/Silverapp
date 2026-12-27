package com.chandilab.app.domain

import com.chandilab.app.data.db.ExpenseEntity
import kotlin.math.abs
import kotlin.math.max

object Calculations {

    fun purityFromWeights(beforeTestG: Double, afterTestG: Double): Double {
        if (beforeTestG <= 0.0 || afterTestG <= 0.0) return 0.0
        return (afterTestG / beforeTestG) * 100.0
    }

    fun fineSilverG(grossWeightG: Double, purityPercent: Double): Double {
        if (grossWeightG <= 0.0 || purityPercent <= 0.0) return 0.0
        return grossWeightG * purityPercent / 100.0
    }

    fun fineSilverInSampleG(sampleTakenG: Double, purityPercent: Double): Double {
        if (sampleTakenG <= 0.0 || purityPercent <= 0.0) return 0.0
        return sampleTakenG * purityPercent / 100.0
    }

    fun returnedToCustomerG(grossWeightG: Double, keptByLabG: Double): Double =
        max(0.0, grossWeightG - keptByLabG)

    fun retainedSilverValue(keptByLabG: Double, purityPercent: Double, silverRatePerGram: Double): Double {
        if (keptByLabG <= 0.0 || purityPercent <= 0.0 || silverRatePerGram <= 0.0) return 0.0
        return keptByLabG * (purityPercent / 100.0) * silverRatePerGram
    }

    fun amountDue(testingFee: Double, amountPaid: Double): Double =
        max(0.0, testingFee - amountPaid)

    fun weightedAvgPurity(samples: List<SampleItem>): Double {
        val totalGross = samples.sumOf { it.sample.grossWeightG }
        if (totalGross <= 0.0) return 0.0
        val totalFine = samples.sumOf { it.sample.fineSilverG }
        return (totalFine / totalGross) * 100.0
    }

    fun simpleAvgPurity(samples: List<SampleItem>): Double {
        if (samples.isEmpty()) return 0.0
        return samples.sumOf { it.sample.purityPercent } / samples.size
    }

    fun growthPercent(current: Double, previous: Double): GrowthResult {
        if (previous <= 0.0) {
            return if (current > 0.0) GrowthResult.New else GrowthResult.Flat
        }
        return GrowthResult.Percent(((current - previous) / previous) * 100.0)
    }

    fun purityBandFor(purityPercent: Double): PurityBand = when {
        purityPercent >= 99.9 -> PurityBand.FINE
        purityPercent >= 92.5 -> PurityBand.STERLING
        purityPercent >= 80.0 -> PurityBand.HIGH
        purityPercent >= 60.0 -> PurityBand.MEDIUM
        else -> PurityBand.LOW
    }

    fun validateAndCompute(
        customerName: String,
        ornamentType: String,
        pieces: Int,
        grossWeightStr: String,
        sampleTakenStr: String,
        keptByLabStr: String,
        testMode: TestMode,
        beforeTestStr: String,
        afterTestStr: String,
        directPurityStr: String,
        testingFeeStr: String,
        amountPaidStr: String,
        silverRatePerGram: Double
    ): Pair<ValidationErrors, LiveCalculationResult> {
        val gross = grossWeightStr.toDoubleOrNull()
        val sampleTaken = if (sampleTakenStr.isBlank()) 0.0 else sampleTakenStr.toDoubleOrNull()
        val keptByLab = if (keptByLabStr.isBlank()) 0.0 else keptByLabStr.toDoubleOrNull()
        val beforeTest = beforeTestStr.toDoubleOrNull()
        val afterTest = afterTestStr.toDoubleOrNull()
        val directPurity = directPurityStr.toDoubleOrNull()
        val fee = if (testingFeeStr.isBlank()) 0.0 else testingFeeStr.toDoubleOrNull()
        val paid = if (amountPaidStr.isBlank()) 0.0 else amountPaidStr.toDoubleOrNull()

        val customerErr = if (customerName.trim().isEmpty()) "Enter customer name" else null
        val ornamentErr = if (ornamentType.trim().isEmpty()) "Select or enter ornament type" else null
        val piecesErr = if (pieces < 1) "At least 1 piece required" else null

        val grossErr = when {
            grossWeightStr.isBlank() -> "Required"
            gross == null || gross <= 0.0 -> "Must be > 0"
            else -> null
        }
        val sampleErr = when {
            sampleTaken == null || sampleTaken < 0.0 -> "Invalid weight"
            gross != null && sampleTaken > gross -> "Cannot exceed gross weight"
            else -> null
        }
        val keptErr = when {
            keptByLab == null || keptByLab < 0.0 -> "Invalid weight"
            gross != null && keptByLab > gross -> "Cannot exceed gross weight"
            else -> null
        }

        var beforeErr: String? = null
        var afterErr: String? = null
        var directErr: String? = null
        var purity = 0.0

        if (testMode == TestMode.WEIGHT_BASED) {
            if (beforeTestStr.isBlank()) beforeErr = "Required"
            else if (beforeTest == null || beforeTest <= 0.0) beforeErr = "Must be > 0"
            if (afterTestStr.isBlank()) afterErr = "Required"
            else if (afterTest == null || afterTest <= 0.0) afterErr = "Must be > 0"
            else if (beforeTest != null && beforeTest > 0.0 && afterTest > beforeTest) afterErr = "Must be ≤ before weight"
            if (beforeTest != null && afterTest != null && beforeTest > 0.0 && afterTest > 0.0 && afterTest <= beforeTest) {
                purity = purityFromWeights(beforeTest, afterTest)
            }
        } else {
            if (directPurityStr.isBlank()) directErr = "Required"
            else if (directPurity == null || directPurity < 0.0 || directPurity > 100.0) directErr = "Must be 0–100%"
            else purity = directPurity
        }

        val feeErr = if (fee == null || fee < 0.0) "Invalid fee" else null
        val paidErr = when {
            paid == null || paid < 0.0 -> "Invalid amount"
            fee != null && paid > fee -> "Cannot exceed fee"
            else -> null
        }

        val errors = ValidationErrors(
            customerName = customerErr, ornamentType = ornamentErr, pieces = piecesErr,
            grossWeight = grossErr, sampleTaken = sampleErr, keptByLab = keptErr,
            beforeTest = beforeErr, afterTest = afterErr, directPurity = directErr,
            testingFee = feeErr, amountPaid = paidErr
        )
        val g = gross ?: 0.0
        val st = sampleTaken ?: 0.0
        val kl = keptByLab ?: 0.0
        val f = fee ?: 0.0
        val p = paid ?: 0.0
        val fine = fineSilverG(g, purity)
        val retainedVal = retainedSilverValue(kl, purity, silverRatePerGram)

        return errors to LiveCalculationResult(
            purityPercent = purity,
            fineSilverG = fine,
            fineSilverInSampleG = fineSilverInSampleG(st, purity),
            returnedToCustomerG = returnedToCustomerG(g, kl),
            retainedSilverValue = retainedVal,
            sampleRevenue = f + retainedVal,
            amountDue = amountDue(f, p),
            isValid = !errors.hasErrors
        )
    }

    fun computePeriodStats(
        periodSamples: List<SampleItem>,
        allSamplesBeforePeriod: List<SampleItem>,
        periodExpenses: List<ExpenseEntity>,
        silverRatePerGram: Double
    ): PeriodStats {
        val count = periodSamples.size
        val pieces = periodSamples.sumOf { it.sample.pieces }
        val gross = periodSamples.sumOf { it.sample.grossWeightG }
        val fine = periodSamples.sumOf { it.sample.fineSilverG }
        val feesBilled = periodSamples.sumOf { it.sample.testingFee }
        val feesCollected = periodSamples.sumOf { it.sample.amountPaid }
        val retainedG = periodSamples.sumOf { it.sample.keptByLabG }
        val retainedVal = periodSamples.sumOf {
            retainedSilverValue(it.sample.keptByLabG, it.sample.purityPercent, silverRatePerGram)
        }
        val totalRev = feesBilled + retainedVal
        val expTotal = periodExpenses.sumOf { it.amount }
        val dues = periodSamples.sumOf { amountDue(it.sample.testingFee, it.sample.amountPaid) }
        val custIds = periodSamples.map { it.customer.id }.toSet()
        val priorIds = allSamplesBeforePeriod.map { it.customer.id }.toSet()
        val repeatCust = periodSamples.groupBy { it.customer.id }.count { it.value.size >= 2 }

        return PeriodStats(
            sampleCount = count, totalPieces = pieces, grossWeightG = gross, fineSilverG = fine,
            weightedAvgPurity = weightedAvgPurity(periodSamples), simpleAvgPurity = simpleAvgPurity(periodSamples),
            feesBilled = feesBilled, feesCollected = feesCollected,
            retainedSilverG = retainedG, retainedSilverValue = retainedVal,
            totalRevenue = totalRev, expenses = expTotal, netProfit = totalRev - expTotal, duesOutstanding = dues,
            customersServed = custIds.size,
            newCustomers = custIds.count { it !in priorIds },
            returningCustomers = custIds.count { it in priorIds },
            repeatCustomerRate = if (custIds.isNotEmpty()) (repeatCust.toDouble() / custIds.size) * 100.0 else 0.0,
            avgSamplesPerCustomer = if (custIds.isNotEmpty()) count.toDouble() / custIds.size else 0.0,
            avgFeePerSample = if (count > 0) feesBilled / count else 0.0
        )
    }

    fun buildPlainLanguageInsight(periodLabel: String, current: PeriodStats, previous: PeriodStats): String {
        if (current.sampleCount == 0) return "$periodLabel: No samples recorded yet. Tap New Test to record your first assay."
        val growthPart = when (val g = growthPercent(current.sampleCount.toDouble(), previous.sampleCount.toDouble())) {
            is GrowthResult.Percent -> " (${if (g.value >= 0) "+" else ""}${String.format("%.0f", g.value)}% vs previous)"
            GrowthResult.New -> " (New activity)"
            GrowthResult.Flat -> ""
        }
        val fineText = if (current.fineSilverG >= 1000.0) "${String.format("%.2f", current.fineSilverG / 1000.0)} kg"
        else Formatters.grams(current.fineSilverG)
        val profitWord = if (current.netProfit >= 0) "net profit" else "net loss"
        return "$periodLabel: ${current.sampleCount} samples$growthPart, ${Formatters.rupees(current.feesCollected)} collected, " +
            "${Formatters.rupees(current.duesOutstanding)} pending, $fineText fine silver tested, " +
            "${Formatters.rupees(abs(current.netProfit))} $profitWord."
    }

    fun buildReferenceHint(samples: List<SampleItem>): ReferenceHint? {
        if (samples.isEmpty()) return null
        val recent5 = samples.sortedByDescending { it.sample.createdAt }.take(5)
        val avg = recent5.sumOf { it.sample.purityPercent } / recent5.size
        val minP = recent5.minOf { it.sample.purityPercent }
        val maxP = recent5.maxOf { it.sample.purityPercent }
        val hint = when {
            recent5.size == 1 -> "Last test was ${Formatters.purity(minP)}"
            maxP - minP <= 2.5 -> "Usually ${Formatters.purityShort(minP)}–${Formatters.purityShort(maxP)}% (very consistent)"
            else -> "Ranges ${Formatters.purityShort(minP)}–${Formatters.purityShort(maxP)}% across last ${recent5.size}"
        }
        return ReferenceHint(recent5, avg, minP, maxP, hint)
    }

    fun computeAgeingBucket(daysOld: Int): AgeingBucket = when {
        daysOld <= 7 -> AgeingBucket.DAYS_0_7
        daysOld <= 30 -> AgeingBucket.DAYS_8_30
        else -> AgeingBucket.DAYS_30_PLUS
    }
}
