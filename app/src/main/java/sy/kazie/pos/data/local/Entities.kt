package sy.kazie.pos.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "operations")
data class OperationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val createdAt: Long,
    val recipient: String,
    val operator: String,
    val service: String,
    val amount: Long,
    val commission: Long,
    val commissionPercent: Double,
    val codeId: String,
    val ussd: String,
    val ussdMode: String,
    val simSubscriptionId: Int,
    val simLabel: String,
    val status: String,
    val ussdResponse: String,
    val demo: Boolean,
    val commissionState: String,
    val commissionSentAt: Long?,
)

@Entity(tableName = "commission_batches")
data class CommissionBatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val createdAt: Long,
    val amount: Long,
    val destination: String,
    val simLabel: String,
    val note: String,
    val state: String,
)

/** نوع الحساب الأساسي: زبون عادي، مورّد، أو صندوق. */
enum class AccountKind(val arabicName: String) {
    CUSTOMER("زبون"),
    SUPPLIER("مورد"),
    CASHBOX("صندوق"),
}

/** نوع الحركة المحاسبية. */
enum class MovementType(val arabicName: String) {
    DEPOSIT("إيداع"),
    WITHDRAWAL("دفعة"),
}

/** حساب أساسي لا يُحذف إن كان نظامياً (زبون عام، المورّد، الصندوق). */
@Entity(
    tableName = "customers",
    indices = [Index(value = ["phone"], unique = true)],
)
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String = "",
    val whatsapp: String? = null,
    val note: String? = null,
    val openingBalance: Long = 0,
    val debtLimit: Long = 0,
    val createdAt: Long = 0,
    val kind: String = "CUSTOMER",
    val isSystem: Boolean = false,
    val isActive: Boolean = true,
)

@Entity(
    tableName = "customer_saved_numbers",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("customerId")],
)
data class CustomerSavedNumberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val number: String,
    val cityCode: String? = null,
    val operator: String? = null,
    val note: String? = null,
)

@Entity(tableName = "cash_movements")
data class CashMovementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val createdAt: Long,
    val type: String,
    val amount: Long,
    val party: String,
    val cash: Boolean,
    val note: String? = null,
    val linkedCustomerId: Long? = null,
    val linkedOperationId: Long? = null,
)

@Entity(
    tableName = "denominations",
    indices = [Index(value = ["operator", "face"], unique = true)],
)
data class DenominationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val operator: String,
    val face: Long,
    val price: Double,
    val active: Boolean = true,
    val updatedAt: Long = 0,
)

