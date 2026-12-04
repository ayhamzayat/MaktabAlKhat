package sy.kazie.pos.ui.customers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import sy.kazie.pos.data.local.AppDatabase
import sy.kazie.pos.data.local.CashMovementEntity
import sy.kazie.pos.data.local.CustomerEntity
import sy.kazie.pos.data.local.CustomerSavedNumberEntity
import sy.kazie.pos.domain.DebtSummary

class CustomerDetailViewModel(private val db: AppDatabase) : ViewModel() {

    private val customerId = MutableStateFlow<Long?>(null)
    private val customer = MutableStateFlow<CustomerEntity?>(null)
    private val movements = MutableStateFlow(emptyList<CashMovementEntity>())
    private val saved = MutableStateFlow(emptyList<CustomerSavedNumberEntity>())

    val ui = combine(customerId, customer, movements, saved) { id, c, m, s ->
        c to m to s
    }.stateIn(
        viewModelScope,
        kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000),
        null to emptyList() to emptyList(),
    )

    fun setCustomerId(id: Long) = viewModelScope.launch {
        customerId.value = id
        db.customers().get(id)?.let { customer.value = it }
        db.cashMovements().observeForCustomer(id).collect { movements.value = it }
        db.savedNumbers().observeForCustomer(id).collect { saved.value = it }
    }

    val current: CustomerEntity? get() = customer.value

    fun currentBalance(): Long {
        val c = customer.value ?: return 0L
        val id = c.id
        val dep = movements.value.filter { it.linkedCustomerId == id && it.type == "DEPOSIT" }
            .sumOf { it.amount }
        val wit = movements.value.filter { it.linkedCustomerId == id && it.type == "WITHDRAWAL" }
            .sumOf { it.amount }
        return c.openingBalance - dep + wit
    }

    fun addSavedNumber(number: String, city: String?, op: String?, note: String?) =
        viewModelScope.launch {
            val id = customerId.value ?: return@launch
            db.savedNumbers().insert(
                CustomerSavedNumberEntity(
                    customerId = id,
                    number = number,
                    cityCode = city.takeIf { it.isNotEmpty() },
                    operator = op.takeIf { it.isNotEmpty() },
                    note = note.takeIf { it.isNotEmpty() },
                ),
            )
        }

    fun deleteSaved(id: Long) = viewModelScope.launch {
        val item = db.savedNumbers().get(id) ?: return@launch
        db.savedNumbers().delete(item)
    }

    fun updateCustomer(name: String, phone: String, whatsapp: String?, note: String?,
                       opening: Long, limit: Long) = viewModelScope.launch {
        val id = customerId.value ?: return@launch
        val c = db.customers().get(id) ?: return@launch
        db.customers().update(
            c.copy(
                name = name,
                phone = phone,
                whatsapp = whatsapp.takeIf { it.isNotEmpty() },
                note = note.takeIf { it.isNotEmpty() },
                openingBalance = opening,
                debtLimit = limit,
            ),
        )
        customer.value = c.copy(
            name = name,
            phone = phone,
            whatsapp = whatsapp.takeIf { it.isNotEmpty() },
            note = note.takeIf { it.isNotEmpty() },
            openingBalance = opening,
            debtLimit = limit,
        )
    }

    fun debtSummary(): DebtSummary {
        val c = customer.value ?: return DebtSummary(customerId.value ?: 0, "", "", 0, null)
        return DebtSummary(c.id, c.name, c.phone, currentBalance(), null)
    }
}

