package sy.kazie.pos.about

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch
import sy.kazie.pos.data.local.SettingsStore

class AboutViewModel(private val settings: SettingsStore) : ViewModel() {

    val terms = settings.flow.map { it.termsText }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    fun saveTerms(text: String) = viewModelScope.launch { settings.setTerms(text) }
}

