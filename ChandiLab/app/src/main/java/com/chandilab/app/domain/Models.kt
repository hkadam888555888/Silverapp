package com.chandilab.app.domain

import com.chandilab.app.data.db.CustomerEntity
import com.chandilab.app.data.db.DaybookEntity
import com.chandilab.app.data.db.ExpenseEntity
import com.chandilab.app.data.db.SampleEntity
import com.chandilab.app.data.db.SampleImageEntity
import com.chandilab.app.data.db.SavedViewEntity

object OrnamentTypes {
    val PRESETS = listOf(
        "Anklet/Payal",
        "Toe Ring",
        "Chain",
        "Bracelet/Kada",
        "Ring",
        "Idol/Murti",
        "Coin",
        "Utensil"
    )
}

object ExpenseCategories {
    val ALL = listOf(
        "Acid/Chemicals",
        "Cupels/Consumables",
        "Rent",
        "Electricity",
        "Salary",
        "Equipment",
        "Transport",
        "Misc"
    )
}

enum class TestMode(val label: String) {
    SIKAA_TITRATION("Sikaa Chemical Test"),
    WEIGHT_BASED("Weight Method (Legacy)"),
    DIRECT_PERCENT("Direct % (Legacy)");

    companion object {
        fun fromString(value: String): TestMode =
            entries.firstOrNull { it.name == value } ?: SIKAA_TITRATION
    }
}

enum class PaymentMode(val label: String) {
    CASH("Cash"),
    UPI("UPI"),
    PENDING("Pending"),
    SPLIT("Split");

    companion object {
        fun fromString(value: String): PaymentMode =
            entries.firstOrNull { it.name == value } ?: CASH
    }
}

enum class PaymentStatus(val label: String) {
    PAID("Paid"),
    PARTIAL("Partial"),
    PENDING("Pending")
}

enum class PurityBand(val label: String) {
    FINE("≥99.9% Fine"),
    STERLING("92.5–99.89% Sterling"),
    HIGH("80–92.49%"),
    MEDIUM("60–79.99%"),
    LOW("<60%")
}

enum class SortOption(val label: String) {
    NEWEST("Newest"),
    OLDEST("Oldest"),
    PURITY_HIGH("Purity High"),
    PURITY_LOW("Purity Low"),
    WEIGHT_HIGH("Weight High"),
    FEE_HIGH("Fee High")
}

enum class PeriodType(val label: String) {
    TODAY("Today"),
    YESTERDAY("Yesterday"),
    THIS_WEEK("This Week"),
    THIS_MONTH("This Month"),
    LAST_MONTH("Last Month"),
    THIS_YEAR("This Year"),
    ALL_TIME("All Time"),
    CUSTOM("Custom")
}

enum class AgeingBucket(val label: String) {
    DAYS_0_7("0–7 days"),
    DAYS_8_30("8–30 days"),
    DAYS_30_PLUS("30+ days")
}

data class DateRange(val startMillis: Long, val endMillis: Long, val label: String)

sealed class GrowthResult {
    data class Percent(val value: Double) : GrowthResult()
    data object New : GrowthResult()
    data object Flat : GrowthResult()
}

data class LiveCalculationResult(
    val purityPercent: Double,
    val fineSilverG: Double,
    val fineSilverInSampleG: Double,
    val returnedToCustomerG: Double,
    val retainedSilverValue: Double,
    val sampleRevenue: Double,
    val amountDue: Double,
    val isValid: Boolean,
    val basePurityPercent: Double = 0.0,
    val touchAdjustment: Double = 0.0
)

data class ValidationErrors(
    val customerName: String? = null,
    val ornamentType: String? = null,
    val pieces: String? = null,
    val grossWeight: String? = null,
    val sampleTaken: String? = null,
    val keptByLab: String? = null,
    val sikaa: String? = null,
    val testWeight: String? = null,
    val chemicalReading: String? = null,
    val touchAdjustment: String? = null,
    val purityRange: String? = null,
    val testingFee: String? = null,
    val amountPaid: String? = null
) {
    val hasErrors: Boolean
        get() = listOf(
            customerName, ornamentType, pieces, grossWeight, sampleTaken,
            keptByLab, sikaa, testWeight, chemicalReading, touchAdjustment, purityRange, testingFee, amountPaid
        ).any { it != null }
}

data class SampleItem(
    val sample: SampleEntity,
    val customer: CustomerEntity,
    val images: List<SampleImageEntity>,
    val silverRateAtView: Double
) {
    val id: Long get() = sample.id
    val coverImage: SampleImageEntity?
        get() = images.firstOrNull { it.isCover } ?: images.firstOrNull { !it.isCertificate } ?: images.firstOrNull()
    val certificateImages: List<SampleImageEntity>
        get() = images.filter { it.isCertificate }
    val testMode: TestMode get() = TestMode.fromString(sample.testMode)
    val paymentMode: PaymentMode get() = PaymentMode.fromString(sample.paymentMode)
    val amountDue: Double get() = Calculations.amountDue(sample.testingFee, sample.amountPaid)
    val returnedToCustomerG: Double get() = Calculations.returnedToCustomerG(sample.grossWeightG, sample.keptByLabG)
    val fineSilverInSampleG: Double get() = Calculations.fineSilverInSampleG(sample.sampleTakenG, sample.purityPercent)
    val retainedSilverValue: Double
        get() = Calculations.retainedSilverValue(sample.keptByLabG, sample.purityPercent, silverRateAtView)
    val sampleRevenue: Double get() = sample.testingFee + retainedSilverValue
    val paymentStatus: PaymentStatus
        get() = when {
            amountDue <= 0.001 -> PaymentStatus.PAID
            sample.amountPaid > 0.0 -> PaymentStatus.PARTIAL
            else -> PaymentStatus.PENDING
        }
    val purityBand: PurityBand get() = Calculations.purityBandFor(sample.purityPercent)
    val hasTouchAdjustment: Boolean
        get() = kotlin.math.abs(sample.touchAdjustment) >= 0.0001
    val realPurityPercent: Double
        get() {
            if (sample.testMode == "SIKAA_TITRATION" &&
                sample.sikaaValue > 0.0 &&
                sample.chemicalReading > 0.0
            ) {
                val wt = sample.beforeTestWeightG.takeIf { it > 0.0 } ?: sample.sampleTakenG
                if (wt > 0.0) {
                    return Calculations.touchFromSikaa(sample.sikaaValue, wt, sample.chemicalReading)
                }
            }
            return (sample.purityPercent - sample.touchAdjustment).coerceAtLeast(0.0)
        }
}

data class SampleFilter(
    val query: String = "",
    val customerId: Long? = null,
    val ornamentType: String? = null,
    val dateStartMillis: Long? = null,
    val dateEndMillis: Long? = null,
    val purityBand: PurityBand? = null,
    val paymentStatus: PaymentStatus? = null,
    val certificateOnly: Boolean = false,
    val sort: SortOption = SortOption.NEWEST
) {
    val activeFilterCount: Int
        get() = listOfNotNull(
            customerId,
            ornamentType,
            dateStartMillis ?: dateEndMillis,
            purityBand,
            paymentStatus,
            if (certificateOnly) true else null
        ).size
}

data class PeriodStats(
    val sampleCount: Int,
    val totalPieces: Int,
    val grossWeightG: Double,
    val fineSilverG: Double,
    val weightedAvgPurity: Double,
    val simpleAvgPurity: Double,
    val feesBilled: Double,
    val feesCollected: Double,
    val retainedSilverG: Double,
    val retainedSilverValue: Double,
    val totalRevenue: Double,
    val expenses: Double,
    val netProfit: Double,
    val duesOutstanding: Double,
    val customersServed: Int,
    val newCustomers: Int,
    val returningCustomers: Int,
    val repeatCustomerRate: Double,
    val avgSamplesPerCustomer: Double,
    val avgFeePerSample: Double
)

data class DailyBucket(
    val dateKey: String,
    val label: String,
    val startMillis: Long,
    val endMillis: Long,
    val sampleCount: Int,
    val grossWeightG: Double,
    val fineSilverG: Double,
    val feesCollected: Double,
    val feesBilled: Double,
    val retainedSilverValue: Double,
    val expenses: Double,
    val dues: Double
)

data class MonthlyBucket(
    val monthKey: String,
    val label: String,
    val startMillis: Long,
    val endMillis: Long,
    val sampleCount: Int,
    val grossWeightG: Double,
    val fineSilverG: Double,
    val feesCollected: Double,
    val feesBilled: Double,
    val retainedSilverValue: Double,
    val expenses: Double,
    val dues: Double
) {
    val totalRevenue: Double get() = feesBilled + retainedSilverValue
}

data class OrnamentStat(
    val ornamentType: String,
    val count: Int,
    val avgPurity: Double,
    val fineSilverG: Double
)

data class CustomerSummary(
    val customer: CustomerEntity,
    val sampleCount: Int,
    val totalFineSilverG: Double,
    val totalRevenue: Double,
    val totalFeesBilled: Double,
    val totalDues: Double,
    val avgPurity: Double,
    val mostCommonOrnament: String,
    val firstVisitMillis: Long?,
    val lastVisitMillis: Long?
)

data class DueCustomerGroup(
    val customer: CustomerEntity,
    val samples: List<SampleItem>,
    val totalDue: Double,
    val oldestDays: Int,
    val bucket: AgeingBucket
)

data class RegisterRow(
    val key: String,
    val label: String,
    val startMillis: Long,
    val endMillis: Long,
    val sampleCount: Int,
    val grossWeightG: Double,
    val fineSilverG: Double,
    val feesCollected: Double,
    val retainedSilverValue: Double,
    val expenses: Double,
    val net: Double,
    val dues: Double
)

data class AppSettings(
    val labName: String = "ChandiLab Silver Testing",
    val ownerName: String = "Lab Owner",
    val phone: String = "",
    val address: String = "",
    val logoPath: String = "",
    val defaultSikaa: Double = 100.0,
    val defaultKeptTestOnlyG: Double = 2.5,
    val defaultKeptWithCertG: Double = 4.5,
    val defaultTestingFee: Double = 0.0,
    val defaultSampleWeightG: Double = 1.0,
    val silverRatePerGram: Double = 98.50,
    val silverRateUpdatedAt: Long = System.currentTimeMillis(),
    val monthlySampleTarget: Int = 150,
    val monthlyRevenueTarget: Double = 25000.0,
    val isDarkTheme: Boolean = true,
    val hideFinancials: Boolean = false,
    val earconsEnabled: Boolean = false,
    val pinEnabled: Boolean = false,
    val pinHash: String = "",
    val pinSalt: String = "",
    val seedInitialized: Boolean = false,
    val nextCertificateNo: Int = 1000
)

data class ReferenceHint(
    val samples: List<SampleItem>,
    val avgPurity: Double,
    val minPurity: Double,
    val maxPurity: Double,
    val hintText: String
)

data class UndoEvent(val message: String, val action: suspend () -> Unit)

data class FullDataSnapshot(
    val customers: List<CustomerEntity>,
    val samples: List<SampleEntity>,
    val images: List<SampleImageEntity>,
    val expenses: List<ExpenseEntity>,
    val daybooks: List<DaybookEntity>,
    val savedViews: List<SavedViewEntity>
)
