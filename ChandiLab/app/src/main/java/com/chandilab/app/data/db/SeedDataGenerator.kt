package com.chandilab.app.data.db

import com.chandilab.app.domain.Calculations
import com.chandilab.app.domain.ExpenseCategories
import com.chandilab.app.domain.Formatters
import java.util.Calendar
import kotlin.math.roundToInt
import kotlin.random.Random

object SeedDataGenerator {

    fun generate(nowMillis: Long = System.currentTimeMillis()): Triple<
        List<CustomerEntity>,
        List<SampleEntity>,
        Pair<List<ExpenseEntity>, List<DaybookEntity>>
        > {
        val rng = Random(2026L)
        val dayMs = 86_400_000L

        val customerSeeds = listOf(
            Triple("Ramesh Soni", "9829011234", "Johari Bazar, Jaipur"),
            Triple("Sunita Jewellers", "9414022345", "Sanganer, Jaipur"),
            Triple("Mahesh Verma", "9828033456", "Bagru"),
            Triple("Laxmi Silver Works", "9928044567", "Chomu"),
            Triple("Prakash Saraf", "9413055678", "Bassi"),
            Triple("Kavita Patel", "9829066789", "Dausa"),
            Triple("Suresh Agarwal", "9602077890", "Sikandra"),
            Triple("Gopal Jewellers", "9784088901", "Lalsot"),
            Triple("Meena Devi", "9950099012", "Kotputli"),
            Triple("Rajesh Kothari", "9460012345", "Shahpura"),
            Triple("Anita Sharma", "9829123456", "Amer"),
            Triple("Dinesh Choudhary", "9799234567", "Renwal")
        )
        val customers = customerSeeds.mapIndexed { idx, (name, phone, village) ->
            CustomerEntity(
                id = (idx + 1).toLong(),
                name = name,
                phone = phone,
                village = village,
                notes = if (idx % 3 == 0) "Regular wholesale client" else "",
                createdAt = nowMillis - (125 - idx * 4) * dayMs
            )
        }
        val ornamentSpecs = listOf(
            Triple("Anklet/Payal", 45.0..180.0, 82.0..92.8),
            Triple("Toe Ring", 10.0..32.0, 72.0..86.0),
            Triple("Chain", 18.0..75.0, 85.0..96.0),
            Triple("Bracelet/Kada", 35.0..115.0, 80.0..93.5),
            Triple("Ring", 5.0..20.0, 78.0..94.0),
            Triple("Idol/Murti", 55.0..320.0, 62.0..92.5),
            Triple("Coin", 10.0..100.0, 99.2..99.95),
            Triple("Utensil", 120.0..580.0, 76.0..93.0)
        )
        val descriptions = mapOf(
            "Anklet/Payal" to listOf("Ghungroo payal pair", "Heavy bridal payal", "Plain fancy payal", "Jodhpuri design"),
            "Toe Ring" to listOf("Bichhiya set", "Meenakari bichhiya", "Plain ring pair"),
            "Chain" to listOf("Box chain", "Rope chain", "Hollow link chain"),
            "Bracelet/Kada" to listOf("Men's solid kada", "Baby kada pair", "Carved bangle"),
            "Ring" to listOf("Plain band", "Stone setting ring", "Gents signet"),
            "Idol/Murti" to listOf("Ganesh ji idol", "Lakshmi murti", "Small diya & idol"),
            "Coin" to listOf("Round 999 coin", "Oval Diwali coin", "Mint bar"),
            "Utensil" to listOf("Pooja thali", "Katori set", "Glass tumbler", "Deepak lamp")
        )
        val testers = listOf("Owner", "Vikram", "Sanjay")
        val year = Calendar.getInstance().apply { timeInMillis = nowMillis }.get(Calendar.YEAR)

        val offsets = (0 until 90).map { i ->
            when {
                i < 4 -> 0
                i < 8 -> 1
                i < 22 -> rng.nextInt(2, 14)
                i < 44 -> rng.nextInt(14, 30)
                else -> rng.nextInt(30, 120)
            }
        }.sortedDescending()

        val rawSamples = offsets.mapIndexed { idx, daysBack ->
            val cal = Calendar.getInstance().apply {
                timeInMillis = nowMillis - daysBack * dayMs
                set(Calendar.HOUR_OF_DAY, rng.nextInt(9, 20))
                set(Calendar.MINUTE, rng.nextInt(0, 60))
                set(Calendar.SECOND, rng.nextInt(0, 50))
            }
            val ts = minOf(cal.timeInMillis, nowMillis - 60_000L * (idx % 5 + 1))
            val custId = if (rng.nextInt(100) < 70) rng.nextInt(1, 8).toLong() else rng.nextInt(1, customers.size + 1).toLong()
            val spec = ornamentSpecs[rng.nextInt(ornamentSpecs.size)]
            val ornament = spec.first
            val gross = ((spec.second.start + rng.nextDouble() * (spec.second.endInclusive - spec.second.start)) * 100.0).roundToInt() / 100.0
            val sampleTaken = if (gross > 8.0) 1.0 else 0.5
            val keptByLab = when {
                gross >= 100.0 -> 0.5 + rng.nextInt(0, 3) * 0.25
                gross >= 25.0 -> 0.25 + rng.nextInt(0, 3) * 0.1
                else -> 0.1
            }
            val rawPurity = spec.third.start + rng.nextDouble() * (spec.third.endInclusive - spec.third.start)
            val isWeightMode = rng.nextInt(100) < 75
            val beforeTest = if (isWeightMode) sampleTaken else 0.0
            val afterTest = if (isWeightMode) ((beforeTest * rawPurity / 100.0) * 1000.0).roundToInt() / 1000.0 else 0.0
            val purity = if (isWeightMode) Calculations.purityFromWeights(beforeTest, afterTest) else rawPurity
            val fee = when {
                gross >= 250.0 -> 200.0
                gross >= 100.0 -> 150.0
                ornament == "Coin" -> 80.0
                else -> 100.0
            }
            val (mode, paid) = when {
                idx in listOf(88, 84, 72, 65, 52, 41) -> "PENDING" to 0.0
                idx in listOf(86, 78, 59, 46) -> "SPLIT" to (fee * 0.5)
                rng.nextInt(100) < 55 -> "CASH" to fee
                else -> "UPI" to fee
            }
            SampleEntity(
                reportNo = "CL-$year-${(idx + 1).toString().padStart(4, '0')}",
                customerId = custId,
                ornamentType = ornament,
                description = (descriptions[ornament] ?: listOf("Standard ornament")).random(rng),
                pieces = when (ornament) {
                    "Anklet/Payal", "Toe Ring" -> listOf(2, 2, 4)[rng.nextInt(3)]
                    "Utensil" -> listOf(1, 2, 4)[rng.nextInt(3)]
                    else -> listOf(1, 1, 2)[rng.nextInt(3)]
                },
                grossWeightG = gross,
                sampleTakenG = sampleTaken,
                keptByLabG = keptByLab,
                testMode = if (isWeightMode) "WEIGHT_BASED" else "DIRECT_PERCENT",
                beforeTestWeightG = beforeTest,
                afterTestPureSilverG = afterTest,
                purityPercent = purity,
                fineSilverG = Calculations.fineSilverG(gross, purity),
                testingFee = fee,
                amountPaid = paid,
                paymentMode = mode,
                testedBy = testers[rng.nextInt(testers.size)],
                notes = if (idx % 11 == 0) "Customer requested urgent verbal check" else "",
                createdAt = ts
            )
        }

        val expenseDefs = listOf(
            Triple("Acid/Chemicals", 1450.0, "Nitric acid 5L jar"),
            Triple("Cupels/Consumables", 920.0, "Bone-ash cupels box"),
            Triple("Electricity", 2850.0, "Shop meter bill"),
            Triple("Rent", 8500.0, "Monthly shop rent"),
            Triple("Salary", 9000.0, "Helper monthly salary"),
            Triple("Equipment", 1200.0, "Precision weight calibration"),
            Triple("Transport", 420.0, "Chemical pickup"),
            Triple("Misc", 360.0, "Report stationery & tea"),
            Triple("Acid/Chemicals", 1200.0, "Distilled water & reagents"),
            Triple("Cupels/Consumables", 680.0, "Crucibles & tongs"),
            Triple("Electricity", 2620.0, "Previous month bill"),
            Triple("Rent", 8500.0, "Previous month rent"),
            Triple("Salary", 9000.0, "Previous month salary"),
            Triple("Transport", 380.0, "Local delivery"),
            Triple("Misc", 540.0, "Display cleaning supplies")
        )
        val expenses = expenseDefs.mapIndexed { idx, (cat, amt, note) ->
            ExpenseEntity(
                category = ExpenseCategories.ALL.firstOrNull { it == cat } ?: "Misc",
                amount = amt,
                note = note,
                dateMillis = nowMillis - (idx * 6 + 2).coerceAtMost(95) * dayMs
            )
        }
        val daybooks = (1..5).map { back ->
            val opening = 2000.0 + back * 200.0
            DaybookEntity(
                dateKey = Formatters.dayKey(nowMillis - back * dayMs),
                openingCash = opening,
                closingCash = opening + (300.0 + rng.nextInt(0, 600)),
                note = "Day closed normally",
                isClosed = true
            )
        }
        return Triple(customers, rawSamples, expenses to daybooks)
    }
}
