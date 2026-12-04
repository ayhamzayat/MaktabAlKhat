package sy.kazie.pos.ui.debts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import sy.kazie.pos.data.local.AppDatabase
import sy.kazie.pos.data.local.CashMovementEntity
import sy.kazie.pos.data.local.CustomerEntity

data class DebtRow(
    val id: Long,
    val name: String,
    val phone: String,
    val balance: Long,
    val overLimit: Boolean,
)

class DebtsViewModel(private val db: AppDatabase) : ViewModel() {

    private val customers = MutableStateFlow(emptyList<CustomerEntity>())
    private val movements = MutableStateFlow(emptyList<CashMovementEntity>())

    val ui = combine(customers, movements) { cs, ms ->
        cs.map { c ->
            val bal = balanceOf(c, ms)
            DebtRow(c.id, c.name, c.phone, bal, c.debtLimit > 0 && bal >= c.debtLimit)
        }.filter { it.balance > 0 }
    }.stateIn(
        viewModelScope,
        kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000),
        emptyList(),
    )

    init {
        viewModelScope.launch {
            db.customers().observeAll().collect { customers.value = it }
            db.cashMovements().observeAll().collect { movements.value = it }
        }
    }

    private fun balanceOf(c: CustomerEntity, ms: List<CashMovementEntity>): Long {
        val dep = ms.filter { it.linkedCustomerId == c.id && it.type == "DEPOSIT" }.sumOf { it.amount }
        val wit = ms.filter { it.linkedCustomerId == c.id && it.type == "WITHDRAWAL" }.sumOf { it.amount }
        return c.openingBalance - dep + wit
    }

    fun receipt(customerId: Long, amount: Long) = viewModelScope.launch {
        val c = db.customers().get(customerId) ?: return@launch
        if (amount <= 0) return@launch
        db.cashMovements().insert(
            CashMovementEntity(
                createdAt = System.currentTimeMillis(),
                type = "DEPOSIT",
                amount = amount,
                party = "قبض من ${c.name}",
                cash = true,
                note = "تسديد جزء من دين",
                linkedCustomerId = c.id,
                linkedOperationId = null,
            ),
        )
    }
}

