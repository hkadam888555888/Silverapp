package com.chandilab.app.domain

import com.chandilab.app.data.db.ExpenseEntity
import kotlin.math.abs
import kotlin.math.max

object Calculations {

    fun parseFiniteDouble(value: String): Double? =
        value.trim().toDoubleOrNull()?.takeIf { it.isFinite() }

    /**
     * Parses signed touch adjustment strings such as "+.80", "-.40", "+0.8", "-1.25".
     * Incomplete typing prefixes ("+", "-", ".", "+.", "-.") resolve to 0.0 for smooth live preview.
     * Returns null only for malformed non-numeric text.
     */
    fun parseSignedAdjustment(value: String): Double? {
        val t = value.trim()
        if (t.isEmpty() || t == "+" || t == "-" || t == "." || t == "+." || t == "-.") return 0.0
        return t.toDoubleOrNull()?.takeIf { it.isFinite() }
    }

    fun formatTouchAdjustment(adj: Double): String {
        if (!adj.isFinite() || abs(adj) < 0.0001) return "0"
        val sign = if (adj > 0.0) "+" else "-"
        return "$sign${String.format(java.util.Locale.US, "%.2f", abs(adj))}"
    }

    /**
     * Shifts the decimal point so a positive raw touch calculation places the decimal
     * after the first 2 digits (in the 10.00..100.00 range).
     * Examples: 4907 -> 49.07, 490.7 -> 49.07, 49.07 -> 49.07, 4.907 -> 49.07, 1000 -> 100.00.
     */
    fun normalizeTouchAfterTwoDigits(raw: Double): Double {
        if (!raw.isFinite() || raw <= 0.0) return 0.0
        var v = raw
        var guard = 0
        while (v > 100.0 && guard < 20) {
            v /= 10.0
            guard++
        }
        while (v < 10.0 && guard < 20) {
            v *= 10.0
            guard++
        }
        return if (v.isFinite() && v > 0.0) v else 0.0
    }

    /**
     * Single lab method (unit-less simple formula):
     * Base Touch = (Sikaa * Reading) / Weight, decimal placed after the first 2 digits.
     * Final Touch = Base Touch + Adjustment (e.g. +.80, -.40)
     */
    fun touchFromSikaa(sikaa: Double, testWeight: Double, reading: Double): Double {
        if (!sikaa.isFinite() || !testWeight.isFinite() || !reading.isFinite()) return 0.0
        if (sikaa <= 0.0 || testWeight <= 0.0 || reading <= 0.0) return 0.0
        val raw = (sikaa * reading) / testWeight
        return normalizeTouchAfterTwoDigits(raw)
    }

    fun fineSilverG(grossWeightG: Double, purityPercent: Double): Double {
        if (!grossWeightG.isFinite() || !purityPercent.isFinite()) return 0.0
        if (grossWeightG <= 0.0 || purityPercent <= 0.0) return 0.0
        return grossWeightG * purityPercent / 100.0
    }

    fun fineSilverInSampleG(sampleTakenG: Double, purityPercent: Double): Double {
        if (!sampleTakenG.isFinite() || !purityPercent.isFinite()) return 0.0
        if (sampleTakenG <= 0.0 || purityPercent <= 0.0) return 0.0
        return sampleTakenG * purityPercent / 100.0
    }

    fun returnedToCustomerG(grossWeightG: Double, keptByLabG: Double): Double {
        if (!grossWeightG.isFinite() || !keptByLabG.isFinite()) return 0.0
        return max(0.0, grossWeightG - keptByLabG)
    }

    fun retainedSilverValue(keptByLabG: Double, purityPercent: Double, silverRatePerGram: Double): Double {
        if (!keptByLabG.isFinite() || !purityPercent.isFinite() || !silverRatePerGram.isFinite()) return 0.0
        if (keptByLabG <= 0.0 || purityPercent <= 0.0 || silverRatePerGram <= 0.0) return 0.0
        return keptByLabG * (purityPercent / 100.0) * silverRatePerGram
    }

    fun amountDue(testingFee: Double, amountPaid: Double): Double {
        if (!testingFee.isFinite() || !amountPaid.isFinite()) return 0.0
        return max(0.0, testingFee - amountPaid)
    }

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

    fun validateAndComputeSikaa(
        customerName: String,
        ornamentType: String,
        pieces: Int,
        grossWeightStr: String,
        sampleTakenStr: String,
        keptByLabStr: String,
        sikaaStr: String,
        testWeightStr: String,
        chemicalReadingStr: String,
        testingFeeStr: String,
        amountPaidStr: String,
        silverRatePerGram: Double,
        touchAdjustmentStr: String = ""
    ): Pair<ValidationErrors, LiveCalculationResult> {
        val gross = parseFiniteDouble(grossWeightStr)
        val sampleTaken = if (sampleTakenStr.isBlank()) 0.0 else parseFiniteDouble(sampleTakenStr)
        val keptByLab = if (keptByLabStr.isBlank()) 0.0 else parseFiniteDouble(keptByLabStr)
        val sikaa = parseFiniteDouble(sikaaStr)
        val testWeight = parseFiniteDouble(testWeightStr)
        val chemReading = parseFiniteDouble(chemicalReadingStr)
        val touchAdj = parseSignedAdjustment(touchAdjustmentStr)
        val fee = if (testingFeeStr.isBlank()) 0.0 else parseFiniteDouble(testingFeeStr)
        val paid = if (amountPaidStr.isBlank()) 0.0 else parseFiniteDouble(amountPaidStr)

        val customerErr = if (customerName.trim().isEmpty()) "Enter customer name" else null
        val ornamentErr = if (ornamentType.trim().isEmpty()) "Enter ornament name" else null
        val piecesErr = if (pieces < 1) "At least 1 piece required" else null

        val grossErr = when {
            grossWeightStr.isBlank() -> "Required"
            gross == null || gross <= 0.0 -> "Must be > 0"
            else -> null
        }
        val sampleErr = when {
            sampleTakenStr.isBlank() -> null
            sampleTaken == null || sampleTaken < 0.0 -> "Invalid value"
            gross != null && sampleTaken > gross -> "Cannot exceed gross weight"
            else -> null
        }
        val keptErr = when {
            keptByLab == null || keptByLab < 0.0 -> "Invalid weight"
            gross != null && keptByLab > gross -> "Cannot exceed gross weight"
            else -> null
        }

        val sikaaErr = when {
            sikaaStr.isBlank() -> "Enter Sikaa value"
            sikaa == null || sikaa <= 0.0 -> "Must be > 0"
            else -> null
        }
        val testWeightErr = when {
            testWeightStr.isBlank() -> "Enter weight value"
            testWeight == null || testWeight <= 0.0 -> "Must be > 0"
            else -> null
        }
        val chemErr = when {
            chemicalReadingStr.isBlank() -> "Enter reading value"
            chemReading == null || chemReading <= 0.0 -> "Must be > 0"
            else -> null
        }
        val adjErr = if (touchAdj == null) "Use e.g. +.80 or -.40" else null

        val baseTouch = if (sikaa != null && testWeight != null && chemReading != null &&
            sikaa > 0.0 && testWeight > 0.0 && chemReading > 0.0
        ) {
            touchFromSikaa(sikaa, testWeight, chemReading)
        } else 0.0

        val adjVal = touchAdj ?: 0.0
        val adjustedRaw = if (baseTouch > 0.0) baseTouch + adjVal else 0.0

        val rawProductFinite = if (sikaa != null && testWeight != null && chemReading != null &&
            sikaa > 0.0 && testWeight > 0.0 && chemReading > 0.0
        ) ((sikaa * chemReading) / testWeight).isFinite() && adjustedRaw.isFinite() else true

        val purityErr = when {
            !rawProductFinite -> "Touch reading overflow — check reading"
            baseTouch > 0.0 && adjustedRaw < 0.0 -> "Adjusted touch cannot be below 0%"
            adjustedRaw > 100.0 -> "Touch ${Formatters.purity(adjustedRaw)} exceeds 100% — check inputs"
            else -> null
        }

        val feeErr = if (fee == null || fee < 0.0) "Invalid fee" else null
        val paidErr = when {
            paid == null || paid < 0.0 -> "Invalid amount"
            fee != null && paid > fee -> "Cannot exceed fee"
            else -> null
        }

        val errors = ValidationErrors(
            customerName = customerErr,
            ornamentType = ornamentErr,
            pieces = piecesErr,
            grossWeight = grossErr,
            sampleTaken = sampleErr,
            keptByLab = keptErr,
            sikaa = sikaaErr,
            testWeight = testWeightErr,
            chemicalReading = chemErr,
            touchAdjustment = adjErr,
            purityRange = purityErr,
            testingFee = feeErr,
            amountPaid = paidErr
        )

        val g = gross ?: 0.0
        val st = sampleTaken ?: 0.0
        val kl = keptByLab ?: 0.0
        val f = fee ?: 0.0
        val p = paid ?: 0.0
        val purity = if (adjustedRaw.isFinite()) adjustedRaw.coerceAtLeast(0.0) else 0.0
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
            isValid = !errors.hasErrors,
            basePurityPercent = baseTouch,
            touchAdjustment = adjVal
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
        return "$periodLabel: ${current.sampleCount} samples$growthPart, ${Formatters.rupees(current.retainedSilverValue)} retained silver, " +
            "${Formatters.rupees(current.duesOutstanding)} pending, $fineText fine tested, " +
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
