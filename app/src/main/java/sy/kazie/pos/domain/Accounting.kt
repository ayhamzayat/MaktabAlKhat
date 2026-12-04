package sy.kazie.pos.domain

/** حسابات أساسية لا تُحذف. */
object SystemAccounts {
    const val GENERAL_CUSTOMER = "زبون عام"
    const val SUPPLIER = "المورّد"
    const val CASHBOX = "صندوق"
}

/** عميل / مورد للاستخدام في واجهة المحاسبة. */
data class Customer(
    val id: Long,
    val name: String,
    val phone: String,
    val whatsapp: String?,
    val note: String?,
    val openingBalance: Long,
    val debtLimit: Long,
    val kind: String,
    val isSystem: Boolean,
    val isActive: Boolean,
    /** الرصيد الحالي: موجب = عليه دين، سالب = له رصيد دائن. يُحسب من الحركات. */
    var currentBalance: Long = 0,
)

/** ملخص деون للعملاء في قائمة الديون. */
data class DebtSummary(
    val id: Long,
    val name: String,
    val phone: String,
    val balance: Long,
    val lastMovement: String?,
)

/** حركة صندوق. */
data class CashMovement(
    val id: Long,
    val createdAt: Long,
    val type: String,
    val amount: Long,
    val party: String,
    val cash: Boolean,
    val note: String?,
    val linkedCustomerId: Long?,
    val linkedOperationId: Long?,
)

/** فئة تعبئة محفوظة محلياً. */
data class StoredDenomination(
    val id: Long,
    val operator: String,
    val face: Long,
    val price: Double,
    val active: Boolean,
    val updatedAt: Long,
)

/** إحصائيات فترة. */
data class PeriodStats(
    val sales: Long = 0,
    val purchases: Long = 0,
    val profit: Long = 0,
    val cost: Long = 0,
    val transfers: Int = 0,
)

/** بيانات عميل غير محفوظة بعد (من نموذج الإضافة/التعديل). */
data class CommitEditableCustomer(
    val id: Long? = null,
    val name: String = "",
    val phone: String = "",
    val whatsapp: String? = null,
    val note: String? = null,
    val openingBalance: Long = 0,
    val debtLimit: Long = 0,
)

