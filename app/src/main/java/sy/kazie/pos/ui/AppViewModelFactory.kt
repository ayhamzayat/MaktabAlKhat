package sy.kazie.pos.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import sy.kazie.pos.AppContainer
import sy.kazie.pos.ui.about.AboutViewModel
import sy.kazie.pos.ui.backup.BackupViewModel
import sy.kazie.pos.ui.balance.BalanceViewModel
import sy.kazie.pos.ui.categories.CategoriesViewModel
import sy.kazie.pos.ui.cash.CashViewModel
import sy.kazie.pos.ui.closing.ClosingViewModel
import sy.kazie.pos.ui.commission.CommissionViewModel
import sy.kazie.pos.ui.customers.CustomerDetailViewModel
import sy.kazie.pos.ui.customers.CustomerListViewModel
import sy.kazie.pos.ui.debts.DebtsViewModel
import sy.kazie.pos.ui.home.HomeViewModel
import sy.kazie.pos.ui.log.LogViewModel
import sy.kazie.pos.ui.operation.OperationViewModel
import sy.kazie.pos.ui.pin.PinViewModel
import sy.kazie.pos.ui.settings.SettingsViewModel
import sy.kazie.pos.ui.stats.StatsViewModel
import sy.kazie.pos.ui.welcome.WelcomeViewModel

class AppViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(WelcomeViewModel::class.java) ->
                WelcomeViewModel(container.settings) as T
            modelClass.isAssignableFrom(HomeViewModel::class.java) ->
                HomeViewModel(container.db, container.settings) as T
            modelClass.isAssignableFrom(OperationViewModel::class.java) ->
                OperationViewModel(container.db, container.settings, container.sims, container.ussd, container.secrets) as T
            modelClass.isAssignableFrom(BalanceViewModel::class.java) ->
                BalanceViewModel(container.settings, container.sims, container.ussd, container.secrets) as T
            modelClass.isAssignableFrom(LogViewModel::class.java) ->
                LogViewModel(container.db) as T
            modelClass.isAssignableFrom(CommissionViewModel::class.java) ->
                CommissionViewModel(container.db, container.settings, container.sims, container.ussd, container.secrets) as T
            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(container.settings, container.sims, container.secrets) as T
            modelClass.isAssignableFrom(CustomerListViewModel::class.java) ->
                CustomerListViewModel(container.db) as T
            modelClass.isAssignableFrom(CustomerDetailViewModel::class.java) ->
                CustomerDetailViewModel(container.db) as T
            modelClass.isAssignableFrom(DebtsViewModel::class.java) ->
                DebtsViewModel(container.db) as T
            modelClass.isAssignableFrom(CashViewModel::class.java) ->
                CashViewModel(container.db) as T
            modelClass.isAssignableFrom(CategoriesViewModel::class.java) ->
                CategoriesViewModel(container.db) as T
            modelClass.isAssignableFrom(StatsViewModel::class.java) ->
                StatsViewModel(container.db) as T
            modelClass.isAssignableFrom(ClosingViewModel::class.java) ->
                ClosingViewModel(container.db) as T
            modelClass.isAssignableFrom(BackupViewModel::class.java) ->
                BackupViewModel(container.appContext, container.db) as T
            modelClass.isAssignableFrom(AboutViewModel::class.java) ->
                AboutViewModel(container.settings) as T
            modelClass.isAssignableFrom(PinViewModel::class.java) ->
                PinViewModel(container.settings) as T
            else -> throw IllegalArgumentException("Unknown VM ${modelClass.name}")
        }
    }
}

