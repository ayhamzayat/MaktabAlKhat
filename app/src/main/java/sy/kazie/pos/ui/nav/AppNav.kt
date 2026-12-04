package sy.kazie.pos.ui.nav

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import sy.kazie.pos.ui.AppViewModelFactory
import sy.kazie.pos.ui.about.AboutScreen
import sy.kazie.pos.ui.about.AboutViewModel
import sy.kazie.pos.ui.backup.BackupScreen
import sy.kazie.pos.ui.backup.BackupViewModel
import sy.kazie.pos.ui.balance.BalanceScreen
import sy.kazie.pos.ui.categories.CategoriesScreen
import sy.kazie.pos.ui.cash.CashScreen
import sy.kazie.pos.ui.closing.ClosingScreen
import sy.kazie.pos.ui.commission.CommissionScreen
import sy.kazie.pos.ui.customers.CustomerDetailScreen
import sy.kazie.pos.ui.customers.CustomerDetailViewModel
import sy.kazie.pos.ui.customers.CustomerFormScreen
import sy.kazie.pos.ui.customers.CustomerListScreen
import sy.kazie.pos.ui.debts.DebtsScreen
import sy.kazie.pos.ui.home.HomeScreen
import sy.kazie.pos.ui.home.HomeViewModel
import sy.kazie.pos.ui.log.LogScreen
import sy.kazie.pos.ui.operation.OperationScreen
import sy.kazie.pos.ui.settings.SettingsScreen
import sy.kazie.pos.ui.stats.StatsScreen
import sy.kazie.pos.ui.welcome.WelcomeScreen

object Routes {
    const val WELCOME = "welcome"
    const val HOME = "home"
    const val OP = "op"
    const val LOG = "log"
    const val BAL = "bal"
    const val COMM = "comm"
    const val SET = "set"
    const val CUSTOMERS = "customers"
    const val CUSTOMER_DETAIL = "customer_detail"
    const val CUSTOMER_FORM = "customer_form"
    const val DEBTS = "debts"
    const val CASH = "cash"
    const val CATEGORIES = "categories"
    const val STATS = "stats"
    const val CLOSING = "closing"
    const val BACKUP = "backup"
    const val ABOUT = "about"
}

@Composable
fun AppNav(factory: AppViewModelFactory, hasPhonePermission: Boolean) {
    val welcomeVm: WelcomeViewModel = viewModel(factory = factory)
    val accepted by welcomeVm.accepted.collectAsStateWithLifecycle()
    val nav = rememberNavController()
    if (accepted == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    val start = remember { if (accepted == true) Routes.HOME else Routes.WELCOME }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { }

    NavHost(navController = nav, startDestination = start) {
        composable(Routes.WELCOME) {
            WelcomeScreen(
                onAccept = {
                    welcomeVm.accept()
                    nav.navigate(Routes.HOME) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                },
            )
        }
        composable(Routes.HOME) {
            val vm: HomeViewModel = viewModel(factory = factory)
            val ui by vm.ui.collectAsStateWithLifecycle()
            HomeScreen(
                demo = ui.first,
                due = ui.second,
                onNew = {
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.CALL_PHONE,
                            Manifest.permission.READ_PHONE_STATE,
                        ),
                    )
                    nav.navigate(Routes.OP)
                },
                onCustomers = { nav.navigate(Routes.CUSTOMERS) },
                onDebts = { nav.navigate(Routes.DEBTS) },
                onCash = { nav.navigate(Routes.CASH) },
                onStats = { nav.navigate(Routes.STATS) },
                onClosing = { nav.navigate(Routes.CLOSING) },
                onBackup = { nav.navigate(Routes.BACKUP) },
                onAbout = { nav.navigate(Routes.ABOUT) },
                onLog = { nav.navigate(Routes.LOG) },
                onCommission = { nav.navigate(Routes.COMM) },
                onSettings = { nav.navigate(Routes.SET) },
            )
        }
        composable(Routes.OP) {
            val vm: OperationViewModel = viewModel(factory = factory)
            val pair by vm.state.collectAsStateWithLifecycle()
            val ui = pair.first
            val settings = pair.second
            OperationScreen(
                ui = ui,
                settings = settings,
                onPhone = vm::setPhone,
                onGoService = vm::goService,
                onService = vm::chooseService,
                onAmount = vm::setAmount,
                onPickCode = vm::pickCode,
                onConfirm = { settings?.let { vm.goConfirm(it) } },
                onBack = {
                    if (ui.step == sy.kazie.pos.ui.operation.OpStep.NUMBER) {
                        vm.reset()
                        nav.popBackStack()
                    } else {
                        vm.back()
                    }
                },
                onExecute = { vm.execute(settings ?: return@OperationScreen, hasPhonePermission) },
                onMark = vm::markResult,
                onHome = {
                    vm.reset()
                    nav.popBackStack()
                },
                onPayCommission = {
                    vm.reset()
                    nav.navigate(Routes.COMM) {
                        popUpTo(Routes.HOME)
                    }
                },
            )
        }
        composable(Routes.CUSTOMERS) {
            val vm: CustomerListViewModel = viewModel(factory = factory)
            val ui by vm.ui.collectAsStateWithLifecycle()
            val editing by vm.editing.collectAsStateWithLifecycle()
            CustomerListScreen(
                ui = ui,
                onSearch = vm::setSearch,
                onAdd = { vm.clearEditing(); nav.navigate(Routes.CUSTOMER_FORM) },
                onEdit = { c -> vm.edit(c); nav.navigate(Routes.CUSTOMER_FORM) },
                onCustomerSelected = { id -> nav.navigate(Routes.CUSTOMER_DETAIL + "/$id") },
                onDelete = { vm.delete(it) },
                onBack = { nav.popBackStack() },
            )
        }
        composable(
            Routes.CUSTOMER_DETAIL + "/{customerId}",
            arguments = listOf(navArgument("customerId") { type = androidx.navigation.NavType.LongType }),
        ) {
            val id = nav.currentBackStackEntryAsSelf()!!.arguments!!.getLong("customerId")
            val vm: CustomerDetailViewModel = viewModel(factory = factory)
            LaunchedEffect(id) { vm.setCustomerId(id) }
            CustomerDetailScreen(
                vm = vm,
                onEdit = {},
                onDelete = {},
                onAddSaved = {},
                onDeleteSaved = {},
                onRecordMovement = { nav.navigate(Routes.CASH) },
                onBack = { nav.popBackStack() },
            )
        }
        composable(Routes.CUSTOMER_FORM) {
            val vm: CustomerListViewModel = viewModel(factory = factory)
            val editing by vm.editing.collectAsStateWithLifecycle()
            CustomerFormScreen(
                customer = editing,
                onSave = { c ->
                    vm.addOrEdit(c)
                    vm.clearEditing()
                    nav.popBackStack()
                },
                onDelete = null,
                onBack = { nav.popBackStack() },
            )
        }
        composable(Routes.DEBTS) {
            val vm: DebtsViewModel = viewModel(factory = factory)
            val ui by vm.ui.collectAsStateWithLifecycle()
            DebtsScreen(
                ui = ui,
                onReceipt = { id, amt -> vm.receipt(id, amt) },
                onBack = { nav.popBackStack() },
            )
        }
        composable(Routes.CASH) {
            val vm: CashViewModel = viewModel(factory = factory)
            val ui by vm.ui.collectAsStateWithLifecycle()
            CashScreen(
                ui = ui,
                customers = vm.customersList(),
                onRecord = vm::record,
                onDelete = vm::delete,
                onBack = { nav.popBackStack() },
            )
        }
        composable(Routes.CATEGORIES) {
            val vm: CategoriesViewModel = viewModel(factory = factory)
            val ui by vm.ui.collectAsStateWithLifecycle()
            CategoriesScreen(
                syriatel = vm.forOperator("SYRIATEL"),
                mtn = vm.forOperator("MTN"),
                onUpdate = vm::updateDenomination,
                onBack = { nav.popBackStack() },
            )
        }
        composable(Routes.STATS) {
            val vm: StatsViewModel = viewModel(factory = factory)
            val ui by vm.ui.collectAsStateWithLifecycle()
            StatsScreen(
                ui = ui,
                onFrom = vm::setFrom,
                onTo = vm::setTo,
                onBack = { nav.popBackStack() },
            )
        }
        composable(Routes.CLOSING) {
            val vm: ClosingViewModel = viewModel(factory = factory)
            ClosingScreen(
                confirm = vm.confirmWord,
                onConfirm = vm::setConfirm,
                backup = vm.backupConfirmed,
                onBackup = vm::setBackupConfirmed,
                onClose = vm::performClosing,
                onBack = { nav.popBackStack() },
            )
        }
        composable(Routes.BACKUP) {
            val vm: BackupViewModel = viewModel(factory = factory)
            BackupScreen(vm = vm, onBack = { nav.popBackStack() })
        }
        composable(Routes.ABOUT) {
            val vm: AboutViewModel = viewModel(factory = factory)
            val terms by vm.terms.collectAsStateWithLifecycle()
            AboutScreen(
                terms = terms,
                onSaveTerms = { t -> vm.saveTerms(t) },
                onBack = { nav.popBackStack() },
            )
        }
    }
}

