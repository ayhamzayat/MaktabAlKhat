package sy.kazie.pos.pin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import sy.kazie.pos.data.local.SettingsStore

class PinViewModel(private val settings: SettingsStore) : ViewModel() {

    private val input = MutableStateFlow("")
    private val stored = MutableStateFlow<String?>(null)

    val ui = combine(stored, input) { pin, entered ->
        PinUi(pin, entered)
    }.stateIn(
        viewModelScope,
        kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000),
        PinUi(null, ""),
    )

    init {
        viewModelScope.launch { settings.pinFlow().collect { stored.value = it } }
    }

    fun setInput(v: String) = input.value = v.filter { it.isDigit() }.take(4)

    fun attempt() = viewModelScope.launch {
        val pin = stored.value
        if (pin == null || pin.isEmpty()) {
            // لا يوجد رمز: يُفتح التطبيق ويُعرض الإعداد لتعيين رمز
            _unlock.value = true
        } else if (pin == input.value) {
            _unlock.value = true
        } else {
            _error.value = "الرمز غير صحيح"
        }
    }

    private val _unlock = MutableStateFlow(false)
    val unlock = _unlock.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000), false)

    private val _error = MutableStateFlow("")
    val error = _error.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000), "")

    fun setPin(pin: String) = viewModelScope.launch { settings.setPin(pin) }
    fun clearPin() = viewModelScope.launch { settings.clearPin() }
}

data class PinUi(val stored: String?, val input: String)

