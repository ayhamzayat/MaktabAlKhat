package sy.kazie.pos.ui.cash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import sy.kazie.pos.data.local.AppDatabase
import sy.kazie.pos.data.local.CashMovementEntity
import sy.kazie.pos.data.local.CustomerEntity

data class CashUi(
    val movements: List<CashMovementEntity>,
    val boxBalance: Long,
)

class CashViewModel(private val db: AppDatabase) : ViewModel() {

    private val movements = MutableStateFlow(emptyList<CashMovementEntity>())
    private val customers = MutableStateFlow(emptyList<CustomerEntity>())

    val ui = combine(movements, customers) { m, c ->
        val balance = m.fold(0L) { acc, it ->
            acc + (if (it.type == "DEPOSIT") it.amount else -it.amount)
        }
        CashUi(m, balance)
    }.stateIn(
        viewModelScope,
        kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000),
        CashUi(emptyList(), 0),
    )

    init {
        viewModelScope.launch {
            db.cashMovements().observeAll().collect { movements.value = it }
            db.customers().observeAll().collect { customers.value = it }
        }
    }

    fun customersList(): List<CustomerEntity> = customers.value

    fun record(type: String, amount: Long, party: String, cash: Boolean,
               note: String?, linkedCustomerId: Long?) = viewModelScope.launch {
        if (amount <= 0 || party.isBlank()) return@launch
        db.cashMovements().insert(
            CashMovementEntity(
                createdAt = System.currentTimeMillis(),
                type = type,
                amount = amount,
                party = party,
                cash = cash,
                note = note.takeIf { it.isNotEmpty() },
                linkedCustomerId = linkedCustomerId,
                linkedOperationId = null,
            ),
        )
    }

    fun delete(id: Long) = viewModelScope.launch {
        val item = db.cashMovements().get(id) ?: return@launch
        db.cashMovements().delete(item)
    }
}

