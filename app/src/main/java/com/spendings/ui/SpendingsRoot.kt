package com.spendings.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.navArgument
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.spendings.R
import com.spendings.domain.model.Completion
import com.spendings.ui.addexpense.AddExpenseScreen
import com.spendings.ui.components.MessagePane
import com.spendings.ui.components.readableWidth
import com.spendings.ui.dashboard.DashboardScreen
import com.spendings.ui.pin.ChangePinScreen
import com.spendings.ui.pin.PinGate
import com.spendings.ui.pin.PinLockViewModel
import com.spendings.ui.savings.SavingsScreen
import com.spendings.ui.settings.SettingsScreen
import com.spendings.ui.spending.SpendingScreen
import com.spendings.ui.statistics.StatisticsScreen
import com.spendings.ui.theme.Manrope
import com.spendings.ui.theme.SpendingsColors
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import java.time.LocalDate
import kotlinx.coroutines.launch

private object Routes {
    const val Dashboard = "dashboard"
    const val Spending = "spending"
    const val Savings = "savings"
    const val Statistics = "statistics"
    const val AddExpense = "add-expense?day={day}"
    const val EditExpense = "edit-expense/{id}"
    const val Settings = "settings"
    const val ChangePin = "change-pin"

    fun addExpense(day: Long) = "add-expense?day=$day"
    fun editExpense(id: Long) = "edit-expense/$id"
}

private val tabRoutes = setOf(Routes.Dashboard, Routes.Spending, Routes.Savings, Routes.Statistics)

@Composable
fun SpendingsRoot() {
    val pinViewModel: PinLockViewModel = hiltViewModel()
    val unlocked by pinViewModel.unlocked.collectAsStateWithLifecycle()
    val configured by pinViewModel.configured.collectAsStateWithLifecycle()
    if (configured != true || !unlocked) {
        Box(
            Modifier
                .fillMaxSize()
                .background(SpendingsColors.Background)
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            PinGate(pinViewModel)
        }
        return
    }
    UnlockedSpendings()
}

@Composable
private fun UnlockedSpendings(viewModel: FinanceViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val saving by viewModel.saving.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val backStack by navController.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val showBar = route == null || route in tabRoutes
    val snapshot = (state as? FinanceUiState.Ready)?.snapshot
    val failed = state is FinanceUiState.Error
    var expenseDay by rememberSaveable { mutableLongStateOf(LocalDate.now().toEpochDay()) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.onForeground()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (!granted) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is FinanceEvent.Failed -> snackbarHostState.showSnackbar(
                    context.getString(event.failure.messageRes()),
                )
                is FinanceEvent.Completed -> {
                    val message = when (event.kind) {
                        Completion.Expense -> R.string.saved
                        Completion.ExpenseUpdated -> R.string.expense_updated
                        Completion.Settings -> R.string.settings_saved
                        Completion.Savings -> R.string.savings_added
                        Completion.SavingsUpdated -> R.string.amounts_updated
                        Completion.Payday -> R.string.payday_done_snack
                    }
                    snackbarHostState.showSnackbar(context.getString(message))
                    val staysOpen = event.kind == Completion.Savings ||
                        event.kind == Completion.SavingsUpdated ||
                        event.kind == Completion.Payday
                    if (!staysOpen) {
                        navController.popBackStack()
                    }
                }
            }
        }
    }

    Scaffold(
        containerColor = SpendingsColors.Background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = SpendingsColors.CardSecondary,
                    contentColor = SpendingsColors.TextPrimary,
                    shape = RoundedCornerShape(16.dp),
                )
            }
        },
        floatingActionButton = {
            if (showBar && !failed) {
                FloatingActionButton(
                    onClick = {
                        val day = if (route == Routes.Spending) {
                            expenseDay
                        } else {
                            LocalDate.now().toEpochDay()
                        }
                        navController.navigate(Routes.addExpense(day))
                    },
                    containerColor = SpendingsColors.Emerald,
                    contentColor = SpendingsColors.OnEmerald,
                    shape = CircleShape,
                    modifier = Modifier.size(60.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = stringResource(R.string.add_expense_cd),
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
        },
        bottomBar = {
            if (showBar && !failed) {
                SpendingsBottomBar(
                    current = route ?: Routes.Dashboard,
                    onSelect = { destination ->
                        navController.navigate(destination) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        },
    ) { padding ->
        Box(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .statusBarsPadding()
                .then(if (showBar) Modifier else Modifier.navigationBarsPadding()),
            contentAlignment = Alignment.TopCenter,
        ) {
            if (failed) {
                MessagePane(
                    message = stringResource(R.string.data_error),
                    action = stringResource(R.string.retry),
                    onAction = viewModel::retry,
                    modifier = Modifier.readableWidth(),
                )
            } else {
                NavHost(
                    navController = navController,
                    startDestination = Routes.Dashboard,
                    modifier = Modifier.readableWidth().fillMaxSize(),
                ) {
                    composable(Routes.Dashboard) {
                        DashboardScreen(
                            snapshot = snapshot,
                            onSalary = { navController.navigate(Routes.Settings) },
                            onSavings = {
                                navController.navigate(Routes.Savings) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onDetails = {
                                navController.navigate(Routes.Spending) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onMenu = { navController.navigate(Routes.Settings) },
                            onPayday = viewModel::receivePayday,
                            saving = saving,
                        )
                    }
                    composable(Routes.Spending) {
                        SpendingScreen(
                            snapshot = snapshot,
                            onBack = { navController.popBackStack() },
                            onMenu = { navController.navigate(Routes.Settings) },
                            onAdd = { day -> navController.navigate(Routes.addExpense(day.toEpochDay())) },
                            onEdit = { id -> navController.navigate(Routes.editExpense(id)) },
                            onDelete = viewModel::deleteExpense,
                            onSelectedDay = { expenseDay = it },
                        )
                    }
                    composable(Routes.Savings) {
                        SavingsScreen(
                            snapshot = snapshot,
                            onMenu = { navController.navigate(Routes.Settings) },
                            onAdd = viewModel::addExtraSavings,
                            onDeleteExtra = viewModel::deleteExtraSavings,
                            onSaveAmounts = viewModel::updateCycleAmounts,
                            onPayday = viewModel::receivePayday,
                            saving = saving,
                        )
                    }
                    composable(Routes.Statistics) {
                        StatisticsScreen(
                            snapshot = snapshot,
                            onMenu = { navController.navigate(Routes.Settings) },
                        )
                    }
                    composable(
                        route = Routes.AddExpense,
                        arguments = listOf(
                            navArgument("day") {
                                type = NavType.LongType
                                defaultValue = -1L
                            },
                        ),
                    ) { entry ->
                        AddExpenseScreen(
                            balance = snapshot?.balance ?: 0L,
                            saving = saving,
                            presetEpochDay = entry.arguments?.getLong("day") ?: -1L,
                            onBack = { navController.popBackStack() },
                            onSave = viewModel::addExpense,
                        )
                    }
                    composable(
                        route = Routes.EditExpense,
                        arguments = listOf(navArgument("id") { type = NavType.LongType }),
                    ) { entry ->
                        val id = entry.arguments?.getLong("id")
                        val expense = snapshot?.expenses?.firstOrNull { it.id == id }
                        when {
                            snapshot == null -> com.spendings.ui.components.LoadingPane()
                            expense == null -> LaunchedEffect(id) { navController.popBackStack() }
                            else -> {
                                val adjusted = snapshot.balance +
                                    if (snapshot.currentCycle.includes(expense.date)) expense.amount else 0L
                                AddExpenseScreen(
                                    balance = adjusted,
                                    saving = saving,
                                    initial = expense,
                                    onBack = { navController.popBackStack() },
                                    onSave = { viewModel.updateExpense(expense.id, it) },
                                )
                            }
                        }
                    }
                    composable(Routes.Settings) {
                        SettingsScreen(
                            settings = snapshot?.settings,
                            saving = saving,
                            onBack = { navController.popBackStack() },
                            onSave = viewModel::saveSettings,
                            onChangePin = { navController.navigate(Routes.ChangePin) },
                        )
                    }
                    composable(Routes.ChangePin) {
                        ChangePinScreen(
                            onBack = { navController.popBackStack() },
                            onChanged = {
                                navController.popBackStack()
                                scope.launch {
                                    snackbarHostState.showSnackbar(context.getString(R.string.pin_changed))
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpendingsBottomBar(
    current: String,
    onSelect: (String) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(SpendingsColors.BackgroundSecondary)
            .border(width = 1.dp, color = SpendingsColors.Border)
            .navigationBarsPadding()
            .height(64.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NavItem(
            selected = current == Routes.Dashboard,
            icon = Icons.Outlined.Home,
            selectedIcon = Icons.Filled.Home,
            label = stringResource(R.string.nav_home),
            onClick = { onSelect(Routes.Dashboard) },
            modifier = Modifier.weight(1f),
        )
        NavItem(
            selected = current == Routes.Spending,
            icon = Icons.Outlined.AccountBalanceWallet,
            selectedIcon = Icons.Filled.AccountBalanceWallet,
            label = stringResource(R.string.nav_expenses),
            onClick = { onSelect(Routes.Spending) },
            modifier = Modifier.weight(1f),
        )
        NavItem(
            selected = current == Routes.Savings,
            icon = Icons.Outlined.Savings,
            selectedIcon = Icons.Filled.Savings,
            label = stringResource(R.string.nav_savings),
            onClick = { onSelect(Routes.Savings) },
            modifier = Modifier.weight(1f),
        )
        NavItem(
            selected = current == Routes.Statistics,
            icon = Icons.Outlined.BarChart,
            selectedIcon = Icons.Filled.BarChart,
            label = stringResource(R.string.nav_stats),
            onClick = { onSelect(Routes.Statistics) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun NavItem(
    selected: Boolean,
    icon: ImageVector,
    selectedIcon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = if (selected) SpendingsColors.Emerald else SpendingsColors.TextSecondary
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .selectable(selected = selected, onClick = onClick, role = Role.Tab),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            color = color,
            fontFamily = Manrope,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            fontSize = 11.sp,
            maxLines = 1,
        )
    }
}
