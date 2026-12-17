package com.pocketfix.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pocketfix.app.ui.repairlog.AddEditLogScreen
import com.pocketfix.app.ui.repairlog.RepairLogScreen
import com.pocketfix.app.ui.repairlog.RepairLogViewModel
import com.pocketfix.app.ui.scanner.ScannerScreen
import com.pocketfix.app.ui.theme.PocketFixTheme

private enum class AppTab {
    SCANNER,
    REPAIR_LOG
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PocketFixTheme {
                var currentTab by remember { mutableStateOf(AppTab.SCANNER) }
                var isEditingLog by remember { mutableStateOf(false) }
                val repairLogViewModel: RepairLogViewModel = viewModel()

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    bottomBar = {
                        if (!isEditingLog) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                NavigationBarItem(
                                    selected = currentTab == AppTab.SCANNER,
                                    onClick = { currentTab = AppTab.SCANNER },
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Default.QrCodeScanner,
                                            contentDescription = "Scanner"
                                        )
                                    },
                                    label = { Text("Scanner") }
                                )
                                NavigationBarItem(
                                    selected = currentTab == AppTab.REPAIR_LOG,
                                    onClick = { currentTab = AppTab.REPAIR_LOG },
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Default.Build,
                                            contentDescription = "Repair Log"
                                        )
                                    },
                                    label = { Text("Repair Log") }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    when {
                        currentTab == AppTab.REPAIR_LOG && isEditingLog -> {
                            Box(Modifier.padding(bottom = innerPadding.calculateBottomPadding())) {
                                AddEditLogScreen(
                                    viewModel = repairLogViewModel,
                                    onNavigateBack = { isEditingLog = false }
                                )
                            }
                        }
                        currentTab == AppTab.REPAIR_LOG -> {
                            Box(Modifier.padding(bottom = innerPadding.calculateBottomPadding())) {
                                RepairLogScreen(
                                    viewModel = repairLogViewModel,
                                    onAddLog = {
                                        repairLogViewModel.startNewEntry()
                                        isEditingLog = true
                                    },
                                    onEditLog = { logId ->
                                        repairLogViewModel.loadEntryForEdit(logId)
                                        isEditingLog = true
                                    }
                                )
                            }
                        }
                        else -> {
                            ScannerScreen(
                                modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
                            )
                        }
                    }
                }
            }
        }
    }
}
