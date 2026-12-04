package sy.kazie.pos.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import sy.kazie.pos.data.local.AppDatabase
import sy.kazie.pos.domain.Operator

data class OpStat(
    val operator: String,
    val service: String,
    val count: Int,
    val amount: Long,
    val commission: Long,
)

class StatsViewModel(private val db: AppDatabase) : ViewModel() {

    private val from = MutableStateFlow("")
    private val to = MutableStateFlow("")
    private val ops = MutableStateFlow(emptyList<sy.kazie.pos.data.local.OperationEntity>())

    val ui = combine(from, to, ops) { f, t, list ->
        val ff = f.toLongOrNull() ?: 0L
        val tt = t.toLongOrNull() ?: Long.MAX_VALUE
        val filtered = list.filter { it.createdAt >= ff && it.createdAt <= tt && !it.demo }
        val success = filtered.filter { it.status == "SUCCESS" }
        val byOperator = success.groupBy { it.operator }.map { (op, items) ->
            OpStat(op, "", items.size, items.sumOf { it.amount }, items.sumOf { it.commission })
        }
        val byService = success.groupBy { it.service }.map { (svc, items) ->
            OpStat("", svc, items.size, items.sumOf { it.amount }, items.sumOf { it.commission })
        }
        OpStatResult(
            totalSales = success.sumOf { it.amount },
            totalCommission = success.sumOf { it.commission },
            dueCommission = success.filter { it.commissionState == "DUE" }.sumOf { it.commission },
            transferCount = success.size,
            byOperator = byOperator,
            byService = byService,
        )
    }.stateIn(
        viewModelScope,
        kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000),
        OpStatResult(),
    )

    init {
        viewModelScope.launch { db.operations().observeAll().collect { ops.value = it } }
    }

    fun setFrom(v: String) = from.value = v
    fun setTo(v: String) = to.value = v
}

data class OpStatResult(
    val totalSales: Long = 0,
    val totalCommission: Long = 0,
    val dueCommission: Long = 0,
    val transferCount: Int = 0,
    val byOperator: List<OpStat> = emptyList(),
    val byService: List<OpStat> = emptyList(),
)

