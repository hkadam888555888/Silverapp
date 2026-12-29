package com.chandilab.app.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "customers", indices = [Index(value = ["name"])])
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String = "",
    val village: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "samples",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["customerId"]),
        Index(value = ["createdAt"]),
        Index(value = ["reportNo"], unique = true),
        Index(value = ["ornamentType"]),
        Index(value = ["paymentMode"])
    ]
)
data class SampleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reportNo: String,
    val customerId: Long,
    val ornamentType: String,
    val description: String = "",
    val pieces: Int = 1,
    val grossWeightG: Double,
    val sampleTakenG: Double,
    val keptByLabG: Double,
    val testMode: String = "SIKAA_TITRATION",
    val beforeTestWeightG: Double = 0.0,
    val afterTestPureSilverG: Double = 0.0,
    val purityPercent: Double,
    val fineSilverG: Double,
    val testingFee: Double,
    val amountPaid: Double,
    val paymentMode: String,
    val testedBy: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val sikaaValue: Double = 100.0,
    val chemicalReading: Double = 0.0,
    val certificateRequested: Boolean = false,
    val touchAdjustment: Double = 0.0,
    val certificateNo: Int? = null
)

@Entity(
    tableName = "sample_images",
    foreignKeys = [
        ForeignKey(
            entity = SampleEntity::class,
            parentColumns = ["id"],
            childColumns = ["sampleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["sampleId"])]
)
data class SampleImageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sampleId: Long,
    val filePath: String,
    val caption: String = "",
    val isCover: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val isCertificate: Boolean = false
)

@Entity(tableName = "expenses", indices = [Index(value = ["dateMillis"]), Index(value = ["category"])])
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val amount: Double,
    val note: String = "",
    val dateMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "daybooks")
data class DaybookEntity(
    @PrimaryKey val dateKey: String,
    val openingCash: Double = 0.0,
    val closingCash: Double? = null,
    val note: String = "",
    val isClosed: Boolean = false
)

@Entity(tableName = "saved_views")
data class SavedViewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val query: String = "",
    val customerId: Long? = null,
    val ornamentType: String? = null,
    val dateStartMillis: Long? = null,
    val dateEndMillis: Long? = null,
    val purityBand: String? = null,
    val paymentStatus: String? = null,
    val sortOption: String = "NEWEST"
)
