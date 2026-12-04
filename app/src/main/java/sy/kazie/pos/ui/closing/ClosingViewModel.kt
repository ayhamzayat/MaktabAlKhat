package sy.kazie.pos.closing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import sy.kazie.pos.data.local.AppDatabase

class ClosingViewModel(private val db: AppDatabase) : ViewModel() {

    private val _confirmWord = MutableStateFlow("")
    var confirmWord: String get() = _confirmWord.value
        private set

    private val _backupConfirmed = MutableStateFlow(false)
    var backupConfirmed: Boolean get() = _backupConfirmed.value
        private set

    fun setConfirm(word: String) = viewModelScope.launch { _confirmWord.value = word }
    fun setBackupConfirmed(v: Boolean) = viewModelScope.launch { _backupConfirmed.value = v }

    fun performClosing() = viewModelScope.launch {
        if (confirmWord != "موافق") return@launch
        if (!backupConfirmed) return@launch
        val customers = db.customers().observeAll().first()
        for (c in customers) {
            val movements = db.cashMovements().observeForCustomer(c.id).first()
            val dep = movements.filter { it.type == "DEPOSIT" }.sumOf { it.amount }
            val wit = movements.filter { it.type == "WITHDRAWAL" }.sumOf { it.amount }
            val current = c.openingBalance - dep + wit
            db.customers().update(c.copy(openingBalance = current))
        }
        db.cashMovements().deleteAll()
        _confirmWord.value = ""
        _backupConfirmed.value = false
    }
}

