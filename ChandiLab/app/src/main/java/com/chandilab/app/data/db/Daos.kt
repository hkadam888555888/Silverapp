package com.chandilab.app.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers ORDER BY name COLLATE NOCASE ASC")
    suspend fun getAll(): List<CustomerEntity>

    @Query("SELECT * FROM customers WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): CustomerEntity?

    @Query("SELECT * FROM customers WHERE LOWER(TRIM(name)) = LOWER(TRIM(:name)) LIMIT 1")
    suspend fun findByExactName(name: String): CustomerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(customer: CustomerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(customers: List<CustomerEntity>)

    @Update
    suspend fun update(customer: CustomerEntity)

    @Delete
    suspend fun delete(customer: CustomerEntity)

    @Query("DELETE FROM customers")
    suspend fun deleteAll()
}

@Dao
interface SampleDao {
    @Query("SELECT * FROM samples ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<SampleEntity>>

    @Query("SELECT * FROM samples ORDER BY createdAt DESC")
    suspend fun getAll(): List<SampleEntity>

    @Query("SELECT * FROM samples WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SampleEntity?

    @Query("SELECT * FROM samples WHERE customerId = :customerId ORDER BY createdAt DESC")
    suspend fun getByCustomerId(customerId: Long): List<SampleEntity>

    @Query("SELECT reportNo FROM samples WHERE reportNo LIKE :prefix || '%'")
    suspend fun getReportNosWithPrefix(prefix: String): List<String>

    @Query("SELECT certificateNo FROM samples WHERE certificateNo IS NOT NULL")
    suspend fun getAllCertificateNos(): List<Int>

    @Query("UPDATE samples SET certificateNo = :certNo, certificateRequested = 1 WHERE id = :id")
    suspend fun setCertificateNo(id: Long, certNo: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(sample: SampleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(samples: List<SampleEntity>)

    @Update
    suspend fun update(sample: SampleEntity)

    @Query("UPDATE samples SET amountPaid = testingFee, paymentMode = CASE WHEN paymentMode = 'PENDING' THEN 'CASH' ELSE paymentMode END WHERE id IN (:ids)")
    suspend fun markPaidByIds(ids: List<Long>)

    @Query("DELETE FROM samples WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM samples WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)

    @Query("DELETE FROM samples")
    suspend fun deleteAll()
}

@Dao
interface SampleImageDao {
    @Query("SELECT * FROM sample_images ORDER BY isCover DESC, createdAt ASC")
    fun observeAll(): Flow<List<SampleImageEntity>>

    @Query("SELECT * FROM sample_images ORDER BY createdAt ASC")
    suspend fun getAll(): List<SampleImageEntity>

    @Query("SELECT * FROM sample_images WHERE sampleId = :sampleId ORDER BY isCover DESC, createdAt ASC")
    suspend fun getForSample(sampleId: Long): List<SampleImageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(image: SampleImageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(images: List<SampleImageEntity>)

    @Query("UPDATE sample_images SET isCover = 0 WHERE sampleId = :sampleId")
    suspend fun clearCoverForSample(sampleId: Long)

    @Query("UPDATE sample_images SET isCover = 1 WHERE id = :imageId")
    suspend fun setCoverImage(imageId: Long)

    @Query("UPDATE sample_images SET caption = :caption WHERE id = :imageId")
    suspend fun updateCaption(imageId: Long, caption: String)

    @Delete
    suspend fun delete(image: SampleImageEntity)

    @Query("DELETE FROM sample_images WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM sample_images")
    suspend fun deleteAll()
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY dateMillis DESC")
    fun observeAll(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses ORDER BY dateMillis DESC")
    suspend fun getAll(): List<ExpenseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: ExpenseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(expenses: List<ExpenseEntity>)

    @Update
    suspend fun update(expense: ExpenseEntity)

    @Delete
    suspend fun delete(expense: ExpenseEntity)

    @Query("DELETE FROM expenses")
    suspend fun deleteAll()
}

@Dao
interface DaybookDao {
    @Query("SELECT * FROM daybooks ORDER BY dateKey DESC")
    fun observeAll(): Flow<List<DaybookEntity>>

    @Query("SELECT * FROM daybooks ORDER BY dateKey DESC")
    suspend fun getAll(): List<DaybookEntity>

    @Query("SELECT * FROM daybooks WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getByDateKey(dateKey: String): DaybookEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(daybook: DaybookEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(daybooks: List<DaybookEntity>)

    @Query("DELETE FROM daybooks")
    suspend fun deleteAll()
}

@Dao
interface SavedViewDao {
    @Query("SELECT * FROM saved_views ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<SavedViewEntity>>

    @Query("SELECT * FROM saved_views ORDER BY name COLLATE NOCASE ASC")
    suspend fun getAll(): List<SavedViewEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(view: SavedViewEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(views: List<SavedViewEntity>)

    @Query("DELETE FROM saved_views WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM saved_views")
    suspend fun deleteAll()
}
