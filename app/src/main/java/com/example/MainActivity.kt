package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.AppointmentEntity
import com.example.data.ClientEntity
import com.example.data.GroomingRepository
import com.example.notifications.NotificationHelper
import com.example.ui.dialogs.AdminSettingsDialog
import com.example.ui.dialogs.AppointmentEditorDialog
import com.example.ui.dialogs.ClientEditorDialog
import com.example.ui.dialogs.PaymentDialog
import com.example.ui.screens.AgendaScreen
import com.example.ui.screens.BookingPortalScreen
import com.example.ui.screens.ClientsScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.theme.GuauSpaTheme
import com.example.util.WhatsAppHelper
import com.example.viewmodel.AppTab
import com.example.viewmodel.GuauSpaViewModel
import com.example.viewmodel.GuauSpaViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.ensureChannel(this)
        enableEdgeToEdge()

        val db = AppDatabase.getInstance(applicationContext)
        val repository = GroomingRepository(db)

        setContent {
            GuauSpaTheme {
                val vm: GuauSpaViewModel = viewModel(
                    factory = GuauSpaViewModelFactory(repository)
                )
                GuauSpaApp(viewModel = vm)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuauSpaApp(viewModel: GuauSpaViewModel) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Dialog states
    var showAppointmentDialog by remember { mutableStateOf(false) }
    var editingAppointment by remember { mutableStateOf<AppointmentEntity?>(null) }
    var preselectedClient by remember { mutableStateOf<ClientEntity?>(null) }
    var showClientDialog by remember { mutableStateOf(false) }
    var editingClient by remember { mutableStateOf<ClientEntity?>(null) }
    var paymentTarget by remember { mutableStateOf<AppointmentEntity?>(null) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var pendingNotificationAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingNotificationAction?.invoke()
        } else {
            viewModel.postFeedback("Activá los permisos de notificación para recibir recordatorios.")
        }
        pendingNotificationAction = null
    }

    fun runWithNotificationPermission(action: () -> Unit) {
        if (NotificationHelper.hasNotificationPermission(context)) {
            action()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pendingNotificationAction = action
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            action()
        }
    }

    LaunchedEffect(state.messageFeedback) {
        val msg = state.messageFeedback ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearFeedback()
    }

    BackHandler(enabled = state.currentTab != AppTab.AGENDA) {
        viewModel.selectTab(AppTab.AGENDA)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 680.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxHeight(),
                    header = {
                        IconButton(
                            onClick = { showSettingsDialog = true },
                            modifier = Modifier.padding(top = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Pets,
                                contentDescription = "Mr. Dog Grooming",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                ) {
                    Spacer(modifier = Modifier.weight(0.15f))
                    AppTab.entries.forEach { tab ->
                        val selected = state.currentTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = tabIcon(tab, selected),
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label) },
                            modifier = Modifier.testTag("nav_${tab.route}")
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    if (useNavRail) {
                        TopAppBar(
                            title = {
                                Text(
                                    text = headerTitle(state.currentTab),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background
                            ),
                            actions = {
                                IconButton(
                                    onClick = { showSettingsDialog = true },
                                    modifier = Modifier.testTag("settings_button")
                                ) {
                                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = "Admin: precios y horarios")
                                }
                            }
                        )
                    } else {
                        CenterAlignedTopAppBar(
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Pets,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = headerTitle(state.currentTab),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background
                            ),
                            actions = {
                                IconButton(
                                    onClick = { showSettingsDialog = true },
                                    modifier = Modifier.testTag("settings_button")
                                ) {
                                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = "Admin: precios y horarios")
                                }
                            }
                        )
                    }
                },
                bottomBar = {
                    if (!useNavRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = state.currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    when (state.currentTab) {
                        AppTab.AGENDA -> {
                            ExtendedFloatingActionButton(
                                onClick = {
                                    editingAppointment = null
                                    preselectedClient = null
                                    showAppointmentDialog = true
                                },
                                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                                text = { Text("Nuevo turno") },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.testTag("fab_new_appointment")
                            )
                        }
                        AppTab.CLIENTS -> {
                            ExtendedFloatingActionButton(
                                onClick = {
                                    editingClient = null
                                    showClientDialog = true
                                },
                                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                                text = { Text("Nuevo cliente") },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.testTag("fab_new_client")
                            )
                        }
                        else -> Unit
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (state.currentTab) {
                        AppTab.AGENDA -> AgendaScreen(
                            state = state,
                            onSelectDate = viewModel::selectDate,
                            onSelectStatusFilter = viewModel::setStatusFilter,
                            onNewAppointment = {
                                editingAppointment = null
                                preselectedClient = null
                                showAppointmentDialog = true
                            },
                            onEditAppointment = { appt ->
                                editingAppointment = appt
                                preselectedClient = null
                                showAppointmentDialog = true
                            },
                            onAdvanceStatus = viewModel::updateAppointmentStatus,
                            onOpenPayment = { appt -> paymentTarget = appt },
                            onSendWhatsAppReminder = { appt ->
                                val msg = WhatsAppHelper.buildReminderMessage(appt, state.settings)
                                WhatsAppHelper.openWhatsApp(context, appt.ownerPhone, msg)
                                viewModel.markWhatsappSent(appt)
                            },
                            onSchedulePushReminder = { appt ->
                                runWithNotificationPermission {
                                    val ok = NotificationHelper.scheduleAppointmentReminder(
                                        context,
                                        appt,
                                        state.settings.reminderMinutesBefore
                                    )
                                    if (ok) {
                                        viewModel.markReminderScheduled(appt, true)
                                        viewModel.postFeedback("Recordatorio push programado para ${appt.petName}")
                                    } else {
                                        viewModel.postFeedback("No se pudo programar la notificación")
                                    }
                                }
                            },
                            onDeleteAppointment = viewModel::deleteAppointment,
                            onOpenBookingPortal = { viewModel.selectTab(AppTab.BOOKING) },
                            onLoadSampleData = viewModel::loadSampleData
                        )

                        AppTab.CLIENTS -> ClientsScreen(
                            state = state,
                            onSearchChange = viewModel::updateSearchQuery,
                            onAddClient = {
                                editingClient = null
                                showClientDialog = true
                            },
                            onEditClient = { client ->
                                editingClient = client
                                showClientDialog = true
                            },
                            onDeleteClient = viewModel::deleteClient,
                            onScheduleForClient = { client ->
                                editingAppointment = null
                                preselectedClient = client
                                showAppointmentDialog = true
                            },
                            onSendBookingLink = { client ->
                                val msg = WhatsAppHelper.buildInviteMessage(
                                    settings = state.settings,
                                    clientName = client.ownerName,
                                    petName = client.petName,
                                    phone = client.phone
                                )
                                WhatsAppHelper.openWhatsApp(context, client.phone, msg)
                                viewModel.postFeedback("Abriendo WhatsApp para ${client.ownerName}")
                            }
                        )

                        AppTab.BOOKING -> BookingPortalScreen(
                            state = state,
                            onCreatePortalBooking = { owner, phone, pet, breed, size, service, date, slot, notes, onSaved ->
                                viewModel.createBookingFromPortal(
                                    owner, phone, pet, breed, size, service, date, slot, notes
                                ) { created ->
                                    runWithNotificationPermission {
                                        NotificationHelper.scheduleAppointmentReminder(
                                            context,
                                            created,
                                            state.settings.reminderMinutesBefore
                                        )
                                        viewModel.markReminderScheduled(created, true)
                                    }
                                    onSaved(created)
                                }
                            },
                            onSendWhatsAppFeedback = viewModel::postFeedback
                        )

                        AppTab.REPORTS -> ReportsScreen(
                            state = state,
                            onSelectReportDate = viewModel::selectReportDate,
                            onOpenPayment = { appt -> paymentTarget = appt },
                            onOpenSettings = { showSettingsDialog = true }
                        )
                    }
                }
            }
        }
    }

    if (showAppointmentDialog) {
        AppointmentEditorDialog(
            initial = editingAppointment,
            preselectedClient = preselectedClient,
            defaultDateKey = state.selectedDateKey,
            clients = state.clients,
            services = state.services,
            settings = state.settings,
            availableSlotsForDate = state.availableSlotsForDate,
            onDismiss = { showAppointmentDialog = false },
            onSave = { appt, scheduleReminder ->
                showAppointmentDialog = false
                viewModel.saveAppointment(appt) { persisted ->
                    if (scheduleReminder) {
                        runWithNotificationPermission {
                            NotificationHelper.scheduleAppointmentReminder(
                                context,
                                persisted,
                                state.settings.reminderMinutesBefore
                            )
                        }
                    }
                }
            }
        )
    }

    if (showClientDialog) {
        ClientEditorDialog(
            initial = editingClient,
            onDismiss = { showClientDialog = false },
            onSave = { client ->
                showClientDialog = false
                viewModel.saveClient(client)
            }
        )
    }

    paymentTarget?.let { target ->
        PaymentDialog(
            appointment = target,
            settings = state.settings,
            onDismiss = { paymentTarget = null },
            onSavePayment = { amount, method, ref ->
                paymentTarget = null
                viewModel.recordPayment(target, amount, method, ref)
            }
        )
    }

    if (showSettingsDialog) {
        AdminSettingsDialog(
            initial = state.settings,
            services = state.services,
            onDismiss = { showSettingsDialog = false },
            onSaveSettings = { updated ->
                showSettingsDialog = false
                viewModel.saveSettings(updated)
            },
            onSaveService = viewModel::saveService,
            onDeleteService = viewModel::deleteService,
            onTestNotification = {
                runWithNotificationPermission {
                    val sent = NotificationHelper.sendInstantNotification(
                        context = context,
                        title = "Recordatorio ${state.settings.salonName}",
                        message = "Ejemplo: Toby tiene baño hoy a las 14:00 hs. Tocá para confirmar por WhatsApp."
                    )
                    if (sent) {
                        viewModel.postFeedback("Notificación push de prueba enviada")
                    }
                }
            }
        )
    }
}

private fun headerTitle(tab: AppTab): String = when (tab) {
    AppTab.AGENDA -> "Mr. Dog Grooming"
    AppTab.CLIENTS -> "Clientes"
    AppTab.BOOKING -> "Reservas y WhatsApp"
    AppTab.REPORTS -> "Reportes diarios"
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.AGENDA -> if (selected) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth
    AppTab.CLIENTS -> if (selected) Icons.Rounded.People else Icons.Outlined.People
    AppTab.BOOKING -> if (selected) Icons.Rounded.Link else Icons.Outlined.Link
    AppTab.REPORTS -> if (selected) Icons.Rounded.BarChart else Icons.Outlined.BarChart
}
