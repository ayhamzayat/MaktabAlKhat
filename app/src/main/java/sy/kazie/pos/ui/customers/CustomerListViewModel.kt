package sy.kazie.pos.ui.customers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import sy.kazie.pos.domain.CommitEditableCustomer
import sy.kazie.pos.domain.SystemAccounts
import sy.kazie.pos.data.local.AppDatabase
import sy.kazie.pos.data.local.CustomerEntity
import sy.kazie.pos.data.local.DenominationEntity
import sy.kazie.pos.domain.Denominations
import sy.kazie.pos.domain.Operator

data class CustomerUi(
    val id: Long,
    val name: String,
    val phone: String,
    val whatsapp: String?,
    val balance: Long,
    val debtLimit: Long,
    val isSystem: Boolean,
    val overLimit: Boolean,
)

class CustomerListViewModel(private val db: AppDatabase) : ViewModel() {

    private val search = MutableStateFlow("")
    private val customers = MutableStateFlow(emptyList<CustomerEntity>())
    private val _editing = MutableStateFlow<CustomerUi?>(null)

    val ui = combine(search, customers) { s, list ->
        val term = s.lowercase()
        list.filter { c ->
            term.isEmpty() || c.name.lowercase().contains(term) || c.phone.contains(term)
        }.map { c ->
            val bal = currentBalance(c)
            CustomerUi(
                id = c.id,
                name = c.name,
                phone = c.phone,
                whatsapp = c.whatsapp,
                balance = bal,
                debtLimit = c.debtLimit,
                isSystem = c.isSystem,
                overLimit = c.debtLimit > 0 && bal >= c.debtLimit,
            )
        }
    }.stateIn(
        viewModelScope,
        kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000),
        emptyList(),
    )

    val editing = _editing.stateIn(
        viewModelScope,
        kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000),
        null,
    )

    fun edit(customer: CustomerUi) = _editing.value = customer
    fun clearEditing() = _editing.value = null

    init {
        viewModelScope.launch {
            seedSystemData()
            db.customers().observeAll().collect { customers.value = it }
        }
    }

    private suspend fun seedSystemData() {
        val existing = db.customers().observeAll().first()
        var hasGeneral = existing.any { it.name == SystemAccounts.GENERAL_CUSTOMER && it.isSystem }
        var hasSupplier = existing.any { it.name == SystemAccounts.SUPPLIER && it.isSystem }
        if (!hasGeneral) {
            db.customers().insert(
                CustomerEntity(
                    name = SystemAccounts.GENERAL_CUSTOMER,
                    kind = "CUSTOMER",
                    isSystem = true,
                    isActive = true,
                ),
            )
        }
        if (!hasSupplier) {
            db.customers().insert(
                CustomerEntity(
                    name = SystemAccounts.SUPPLIER,
                    kind = "SUPPLIER",
                    isSystem = true,
                    isActive = true,
                ),
            )
        }
        seedDenominations()
    }

    private suspend fun seedDenominations() {
        if (db.denominations().observeAll().first().isNotEmpty()) return
        val now = System.currentTimeMillis()
        for (d in Denominations.syriatel) {
            db.denominations().insert(
                DenominationEntity(
                    operator = Operator.SYRIATEL.name,
                    face = d.face,
                    price = d.price,
                    active = true,
                    updatedAt = now,
                ),
            )
        }
        for (d in Denominations.mtn) {
            db.denominations().insert(
                DenominationEntity(
                    operator = Operator.MTN.name,
                    face = d.face,
                    price = d.price,
                    active = true,
                    updatedAt = now,
                ),
            )
        }
    }

    fun setSearch(term: String) = search.value = term

    fun addOrEdit(customer: CommitEditableCustomer) = viewModelScope.launch {
        val entity = if (customer.id == null) {
            CustomerEntity(
                name = customer.name,
                phone = customer.phone,
                whatsapp = customer.whatsapp,
                note = customer.note,
                openingBalance = customer.openingBalance,
                debtLimit = customer.debtLimit,
                kind = "CUSTOMER",
                isSystem = false,
                isActive = true,
                createdAt = System.currentTimeMillis(),
            )
        } else {
            val old = db.customers().get(customer.id)!!
            old.copy(
                name = customer.name,
                phone = customer.phone,
                whatsapp = customer.whatsapp,
                note = customer.note,
                openingBalance = customer.openingBalance,
                debtLimit = customer.debtLimit,
            )
        }
        if (customer.id == null || customer.id == 0L) {
            db.customers().insert(entity)
        } else {
            db.customers().update(entity)
        }
    }

    fun delete(customerId: Long) = viewModelScope.launch {
        val c = db.customers().get(customerId) ?: return@launch
        if (c.isSystem) return@launch
        db.customers().delete(c)
    }

    private fun currentBalance(c: CustomerEntity): Long {
        return c.openingBalance
    }
}

