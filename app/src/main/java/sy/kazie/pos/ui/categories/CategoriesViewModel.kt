package sy.kazie.pos.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import sy.kazie.pos.data.local.AppDatabase
import sy.kazie.pos.data.local.DenominationEntity

class CategoriesViewModel(private val db: AppDatabase) : ViewModel() {

    private val items = MutableStateFlow(emptyList<DenominationEntity>())

    val ui = items.stateIn(
        viewModelScope,
        kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000),
        emptyList(),
    )

    init {
        viewModelScope.launch { db.denominations().observeAll().collect { items.value = it } }
    }

    fun forOperator(op: String): List<DenominationEntity> =
        items.value.filter { it.operator == op }

    fun updateDenomination(id: Long, price: Double, active: Boolean) = viewModelScope.launch {
        val item = db.denominations().getById(id) ?: return@launch
        db.denominations().update(item.copy(price = price, active = active))
    }
}

