package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.components.TransactionEditorSheet
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.DataStorageScreen
import com.example.ui.screens.OverviewScreen

private data class NavDestinationItem(
    val tab: AppTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val NAV_ITEMS = listOf(
    NavDestinationItem(
        tab = AppTab.CALENDAR,
        selectedIcon = Icons.Rounded.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTag = "nav_tab_calendar",
    ),
    NavDestinationItem(
        tab = AppTab.OVERVIEW,
        selectedIcon = Icons.Rounded.BarChart,
        unselectedIcon = Icons.Outlined.BarChart,
        testTag = "nav_tab_overview",
    ),
    NavDestinationItem(
        tab = AppTab.DATA,
        selectedIcon = Icons.Rounded.FolderOpen,
        unselectedIcon = Icons.Outlined.FolderOpen,
        testTag = "nav_tab_data",
    ),
)

@Composable
fun CalFinApp(
    viewModel: FinanceViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // SAF zero-permission export/import launchers for local JSON files
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            viewModel.exportJson(uri)
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.importJson(uri)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Back gesture from secondary tabs returns smoothly to Calendar
    BackHandler(enabled = uiState.activeTab != AppTab.CALENDAR) {
        viewModel.selectTab(AppTab.CALENDAR)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                if (uiState.activeTab != AppTab.DATA) {
                    FloatingActionButton(
                        onClick = { viewModel.openAddEditor() },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("add_transaction_fab"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.action_add_transaction),
                        )
                    }
                }
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                    ) {
                        NAV_ITEMS.forEach { item ->
                            val selected = uiState.activeTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.tab.labelRes),
                                    )
                                },
                                label = { Text(stringResource(item.tab.labelRes)) },
                                modifier = Modifier.testTag(item.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets(0, 0, 0, 0)),
                    ) {
                        NAV_ITEMS.forEach { item ->
                            val selected = uiState.activeTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.tab.labelRes),
                                    )
                                },
                                label = { Text(stringResource(item.tab.labelRes)) },
                                modifier = Modifier.testTag(item.testTag),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    } else {
                        Crossfade(targetState = uiState.activeTab, label = "tab_crossfade") { tab ->
                            when (tab) {
                                AppTab.CALENDAR -> CalendarScreen(
                                    uiState = uiState,
                                    onPreviousMonth = { viewModel.shiftMonth(-1) },
                                    onNextMonth = { viewModel.shiftMonth(1) },
                                    onGoToToday = { viewModel.goToToday() },
                                    onSelectDate = { viewModel.selectDate(it) },
                                    onAddForDate = { viewModel.openAddEditor(defaultDate = it) },
                                    onEditTransaction = { viewModel.openEditEditor(it) },
                                )

                                AppTab.OVERVIEW -> OverviewScreen(
                                    uiState = uiState,
                                    onPreviousMonth = { viewModel.shiftMonth(-1) },
                                    onNextMonth = { viewModel.shiftMonth(1) },
                                    onGoToToday = { viewModel.goToToday() },
                                    onSelectOverviewType = { viewModel.setOverviewType(it) },
                                    onSearchQueryChange = { viewModel.setSearchQuery(it) },
                                    onSelectSearchFilter = { viewModel.setSearchFilter(it) },
                                    onEditTransaction = { viewModel.openEditEditor(it) },
                                    onGoToCalendar = { viewModel.selectTab(AppTab.CALENDAR) },
                                )

                                AppTab.DATA -> DataStorageScreen(
                                    uiState = uiState,
                                    onExportClick = { exportLauncher.launch("calfin_sauvegarde.json") },
                                    onImportClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                                    onPreviewJsonClick = { viewModel.openJsonPreview() },
                                    onDismissJsonPreview = { viewModel.closeJsonPreview() },
                                    onJsonCopied = {
                                        viewModel.closeJsonPreview()
                                        android.widget.Toast.makeText(
                                            context,
                                            context.getString(R.string.msg_copied),
                                            android.widget.Toast.LENGTH_SHORT,
                                        ).show()
                                    },
                                    onResetAll = { viewModel.resetAllData() },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    uiState.editorSheetState?.let { sheetState ->
        TransactionEditorSheet(
            state = sheetState,
            currency = uiState.currency,
            onDismiss = { viewModel.closeEditor() },
            onSave = { id, type, title, amount, category, date, note ->
                viewModel.saveTransaction(id, type, title, amount, category, date, note)
            },
            onDelete = { id -> viewModel.deleteTransaction(id) },
        )
    }
}
