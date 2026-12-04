package sy.kazie.pos.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface OperationDao {
    @Insert
    suspend fun insert(item: OperationEntity): Long

    @Update
    suspend fun update(item: OperationEntity)

    @Query("SELECT * FROM operations ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<OperationEntity>>

    @Query("SELECT * FROM operations WHERE id = :id")
    suspend fun get(id: Long): OperationEntity?

    @Query(
        """
        SELECT COALESCE(SUM(commission), 0) FROM operations
        WHERE demo = 0 AND status = 'SUCCESS' AND commissionState = 'DUE'
        """,
    )
    fun observeDueCommission(): Flow<Long>

    @Query(
        """
        SELECT * FROM operations
        WHERE demo = 0 AND status = 'SUCCESS' AND commissionState = 'DUE'
        ORDER BY createdAt ASC
        """,
    )
    suspend fun dueOperations(): List<OperationEntity>

    @Query(
        """
        UPDATE operations SET commissionState = :state, commissionSentAt = :sentAt
        WHERE id IN (:ids)
        """,
    )
    suspend fun markCommission(ids: List<Long>, state: String, sentAt: Long)
}

@Dao
interface CommissionBatchDao {
    @Insert
    suspend fun insert(item: CommissionBatchEntity): Long

    @Query("SELECT * FROM commission_batches ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<CommissionBatchEntity>>
}

/** العملاء والموردون والحسابات الأساسية. */
@Dao
interface CustomerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CustomerEntity): Long

    @Update
    suspend fun update(item: CustomerEntity)

    @Delete
    suspend fun delete(item: CustomerEntity)

    @Query("SELECT * FROM customers WHERE isActive = 1 ORDER BY name COLLATE UNICODE ASC")
    fun observeAll(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE id = :id")
    suspend fun get(id: Long): CustomerEntity?

    @Query("SELECT * FROM customers WHERE phone = :phone")
    suspend fun getByPhone(phone: String): CustomerEntity?

    /** رصيد العميل الحالي = الافتتاحي + مبيعات بالدين - مدفوعات مستلمة (يُحسب في الـ ViewModel). */
    @Query("SELECT * FROM customers WHERE id = :id AND isSystem = 1")
    suspend fun getSystem(id: Long): CustomerEntity?

    @Query("DELETE FROM customers WHERE isSystem = 0")
    suspend fun deleteAllNonSystem()
}

/** أرقام هواتف محفوظة لكل زبون. */
@Dao
interface SavedNumberDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CustomerSavedNumberEntity): Long

    @Update
    suspend fun update(item: CustomerSavedNumberEntity)

    @Delete
    suspend fun delete(item: CustomerSavedNumberEntity)

    @Query("SELECT * FROM customer_saved_numbers WHERE customerId = :customerId ORDER BY id DESC")
    fun observeForCustomer(customerId: Long): Flow<List<CustomerSavedNumberEntity>>

    @Query("SELECT * FROM customer_saved_numbers WHERE id = :id")
    suspend fun get(id: Long): CustomerSavedNumberEntity?

    @Query("DELETE FROM customer_saved_numbers WHERE customerId = :customerId")
    suspend fun deleteForCustomer(customerId: Long)
}

/** حركة صندوق (إيداع / دفعة). */
@Dao
interface CashMovementDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CashMovementEntity): Long

    @Update
    suspend fun update(item: CashMovementEntity)

    @Delete
    suspend fun delete(item: CashMovementEntity)

    @Query("SELECT * FROM cash_movements ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<CashMovementEntity>>

    @Query("SELECT * FROM cash_movements WHERE id = :id")
    suspend fun get(id: Long): CashMovementEntity?

    @Query("SELECT * FROM cash_movements WHERE linkedCustomerId = :customerId ORDER BY createdAt DESC")
    fun observeForCustomer(customerId: Long): Flow<List<CashMovementEntity>>

    @Query("SELECT COALESCE(SUM(CASE WHEN type = 'DEPOSIT' THEN amount ELSE -amount END), 0) FROM cash_movements")
    fun observeBoxBalance(): Flow<Long>

    @Query("SELECT * FROM cash_movements WHERE createdAt >= :from AND createdAt <= :to ORDER BY createdAt DESC")
    suspend fun inRange(from: Long, to: Long): List<CashMovementEntity>
}

/** فئات التعبئة (وحدات / كاش) لكل شركة، تُحدّث محلياً. */
@Dao
interface DenominationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: DenominationEntity): Long

    @Update
    suspend fun update(item: DenominationEntity)

    @Delete
    suspend fun delete(item: DenominationEntity)

    @Query("SELECT * FROM denominations ORDER BY operator, face")
    fun observeAll(): Flow<List<DenominationEntity>>

    @Query("SELECT * FROM denominations WHERE operator = :op AND active = 1 ORDER BY face")
    fun observeForOperator(op: String): Flow<List<DenominationEntity>>

    @Query("SELECT * FROM denominations WHERE operator = :op AND face = :face")
    suspend fun get(op: String, face: Long): DenominationEntity?

    @Query("SELECT * FROM denominations WHERE id = :id")
    suspend fun getById(id: Long): DenominationEntity?

    @Query("DELETE FROM denominations")
    suspend fun deleteAll()
}

