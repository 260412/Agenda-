package com.example.ui.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.DogSize
import com.example.data.SalonSettingsEntity
import com.example.data.ServiceEntity
import com.example.data.calculatePrice
import com.example.ui.components.LocalModeBanner
import com.example.ui.theme.SpaTealContainer
import com.example.ui.theme.SpaTealOnContainer
import com.example.util.DateFormatUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminSettingsDialog(
    initial: SalonSettingsEntity,
    services: List<ServiceEntity>,
    onDismiss: () -> Unit,
    onSaveSettings: (SalonSettingsEntity) -> Unit,
    onSaveService: (ServiceEntity) -> Unit,
    onDeleteService: (ServiceEntity) -> Unit,
    onTestNotification: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Precios, 1 = Horarios, 2 = Salón

    // Salon fields
    var salonName by remember { mutableStateOf(initial.salonName) }
    var whatsapp by remember { mutableStateOf(initial.whatsappNumber) }
    var address by remember { mutableStateOf(initial.address) }
    var bookingUrl by remember { mutableStateOf(initial.bookingBaseUrl) }
    var paymentUrl by remember { mutableStateOf(initial.paymentLinkUrl) }
    var currency by remember { mutableStateOf(initial.currencySymbol) }
    var welcomeMessage by remember { mutableStateOf(initial.welcomeMessage) }

    // Schedule fields
    var openHour by remember { mutableIntStateOf(initial.openHour.coerceIn(6, 14)) }
    var closeHour by remember { mutableIntStateOf(initial.closeHour.coerceIn((initial.openHour + 2).coerceAtMost(22), 22)) }
    var intervalMinutes by remember { mutableIntStateOf(initial.slotIntervalMinutes) }
    var workingDays by remember { mutableStateOf(DateFormatUtils.parseWorkingDays(initial.workingDays)) }
    var reminderMinText by remember { mutableStateOf(initial.reminderMinutesBefore.toString()) }

    // Size multipliers
    var multSmallText by remember { mutableStateOf(initial.sizeSmallMultiplier.toString()) }
    var multMediumText by remember { mutableStateOf(initial.sizeMediumMultiplier.toString()) }
    var multLargeText by remember { mutableStateOf(initial.sizeLargeMultiplier.toString()) }
    var multGiantText by remember { mutableStateOf(initial.sizeGiantMultiplier.toString()) }

    // Inline service editor dialog state
    var editingService by remember { mutableStateOf<ServiceEntity?>(null) }
    var showNewServiceDialog by remember { mutableStateOf(false) }

    val draftSettings = remember(
        salonName, whatsapp, address, bookingUrl, paymentUrl, currency,
        openHour, closeHour, intervalMinutes, workingDays, reminderMinText,
        multSmallText, multMediumText, multLargeText, multGiantText, welcomeMessage
    ) {
        val safeOpen = openHour.coerceIn(6, 18)
        val safeClose = closeHour.coerceIn((safeOpen + 1).coerceAtMost(22), 23)
        initial.copy(
            salonName = salonName.trim().ifEmpty { "GuauSpa Peluquería Canina" },
            whatsappNumber = whatsapp.trim(),
            address = address.trim(),
            bookingBaseUrl = bookingUrl.trim().ifEmpty { "https://guauspa.app/reservar" },
            paymentLinkUrl = paymentUrl.trim(),
            currencySymbol = currency.trim().ifEmpty { "$" },
            openHour = safeOpen,
            closeHour = safeClose,
            slotIntervalMinutes = intervalMinutes.coerceIn(30, 120),
            workingDays = workingDays.sorted().joinToString(",").ifEmpty { "2,3,4,5,6,7" },
            sizeSmallMultiplier = multSmallText.replace(",", ".").toDoubleOrNull()?.coerceIn(0.5, 5.0) ?: 1.0,
            sizeMediumMultiplier = multMediumText.replace(",", ".").toDoubleOrNull()?.coerceIn(0.5, 5.0) ?: 1.25,
            sizeLargeMultiplier = multLargeText.replace(",", ".").toDoubleOrNull()?.coerceIn(0.5, 5.0) ?: 1.55,
            sizeGiantMultiplier = multGiantText.replace(",", ".").toDoubleOrNull()?.coerceIn(0.5, 5.0) ?: 1.9,
            reminderMinutesBefore = reminderMinText.toIntOrNull()?.coerceIn(5, 1440) ?: 60,
            welcomeMessage = welcomeMessage.trim()
        )
    }

    val previewSlots = remember(openHour, closeHour, intervalMinutes) {
        DateFormatUtils.generateTimeSlots(openHour, closeHour, intervalMinutes)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text("Panel administrador", style = MaterialTheme.typography.titleLarge)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cerrar")
                    }
                }

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf("Precios", "Horarios", "Salón").forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3),
                            modifier = Modifier.testTag("admin_tab_$idx")
                        ) {
                            Text(label, maxLines = 1)
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (selectedTab) {
                        0 -> PricesAdminTab(
                            services = services,
                            settings = draftSettings,
                            multSmallText = multSmallText,
                            multMediumText = multMediumText,
                            multLargeText = multLargeText,
                            multGiantText = multGiantText,
                            onMultSmallChange = { multSmallText = it },
                            onMultMediumChange = { multMediumText = it },
                            onMultLargeChange = { multLargeText = it },
                            onMultGiantChange = { multGiantText = it },
                            onAddService = { showNewServiceDialog = true },
                            onEditService = { editingService = it },
                            onDeleteService = onDeleteService
                        )
                        1 -> ScheduleAdminTab(
                            openHour = openHour,
                            closeHour = closeHour,
                            intervalMinutes = intervalMinutes,
                            workingDays = workingDays,
                            reminderMinText = reminderMinText,
                            previewSlots = previewSlots,
                            onOpenHourChange = { newOpen ->
                                openHour = newOpen.coerceIn(6, 18)
                                if (closeHour <= openHour + 1) closeHour = (openHour + 2).coerceAtMost(22)
                            },
                            onCloseHourChange = { newClose ->
                                closeHour = newClose.coerceIn(openHour + 2, 22)
                            },
                            onIntervalChange = { intervalMinutes = it },
                            onToggleDay = { day ->
                                workingDays = if (day in workingDays && workingDays.size > 1) {
                                    workingDays - day
                                } else {
                                    workingDays + day
                                }
                            },
                            onReminderMinChange = { reminderMinText = it }
                        )
                        2 -> SalonGeneralAdminTab(
                            salonName = salonName,
                            whatsapp = whatsapp,
                            currency = currency,
                            address = address,
                            bookingUrl = bookingUrl,
                            paymentUrl = paymentUrl,
                            welcomeMessage = welcomeMessage,
                            onSalonNameChange = { salonName = it },
                            onWhatsappChange = { whatsapp = it },
                            onCurrencyChange = { currency = it },
                            onAddressChange = { address = it },
                            onBookingUrlChange = { bookingUrl = it },
                            onPaymentUrlChange = { paymentUrl = it },
                            onWelcomeMessageChange = { welcomeMessage = it },
                            onTestNotification = onTestNotification
                        )
                    }
                }

                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("Cerrar") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSaveSettings(draftSettings) },
                        modifier = Modifier.testTag("admin_save_settings_button")
                    ) {
                        Text("Guardar cambios")
                    }
                }
            }
        }
    }

    if (showNewServiceDialog || editingService != null) {
        ServiceEditorDialog(
            initial = editingService,
            settings = draftSettings,
            onDismiss = {
                showNewServiceDialog = false
                editingService = null
            },
            onSave = { svc ->
                showNewServiceDialog = false
                editingService = null
                onSaveService(svc)
            }
        )
    }
}

@Composable
private fun PricesAdminTab(
    services: List<ServiceEntity>,
    settings: SalonSettingsEntity,
    multSmallText: String,
    multMediumText: String,
    multLargeText: String,
    multGiantText: String,
    onMultSmallChange: (String) -> Unit,
    onMultMediumChange: (String) -> Unit,
    onMultLargeChange: (String) -> Unit,
    onMultGiantChange: (String) -> Unit,
    onAddService: () -> Unit,
    onEditService: (ServiceEntity) -> Unit,
    onDeleteService: (ServiceEntity) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Servicios y tarifas base", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        OutlinedButton(
            onClick = onAddService,
            modifier = Modifier.testTag("admin_add_service_button")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Agregar")
        }
    }

    services.forEach { service ->
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = service.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Base: ${DateFormatUtils.formatCurrency(service.basePrice, settings.currencySymbol)} · ${service.durationMinutes} min",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Med: ${DateFormatUtils.formatCurrency(calculatePrice(service.basePrice, DogSize.MEDIANO, settings), settings.currencySymbol)} · Gde: ${DateFormatUtils.formatCurrency(calculatePrice(service.basePrice, DogSize.GRANDE, settings), settings.currencySymbol)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = { onEditService(service) },
                    modifier = Modifier.testTag("admin_edit_service_${service.id}")
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Editar precio de ${service.name}")
                }
                IconButton(
                    onClick = { onDeleteService(service) },
                    enabled = services.size > 1
                ) {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = "Eliminar ${service.name}",
                        tint = if (services.size > 1) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(4.dp))
    Text(
        "Multiplicadores por tamaño de perro",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    Text(
        "El precio final se calcula multiplicando la tarifa base por el factor del tamaño (ej. 1.25 = +25%).",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MultiplierInput("Pequeño", multSmallText, onMultSmallChange, Modifier.weight(1f))
        MultiplierInput("Mediano", multMediumText, onMultMediumChange, Modifier.weight(1f))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MultiplierInput("Grande", multLargeText, onMultLargeChange, Modifier.weight(1f))
        MultiplierInput("Gigante", multGiantText, onMultGiantChange, Modifier.weight(1f))
    }
}

@Composable
private fun MultiplierInput(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }) },
        label = { Text(label) },
        suffix = { Text("x") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScheduleAdminTab(
    openHour: Int,
    closeHour: Int,
    intervalMinutes: Int,
    workingDays: Set<Int>,
    reminderMinText: String,
    previewSlots: List<String>,
    onOpenHourChange: (Int) -> Unit,
    onCloseHourChange: (Int) -> Unit,
    onIntervalChange: (Int) -> Unit,
    onToggleDay: (Int) -> Unit,
    onReminderMinChange: (String) -> Unit
) {
    Text("Días de atención", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        DateFormatUtils.orderedWeekDays.forEach { day ->
            val selected = day in workingDays
            FilterChip(
                selected = selected,
                onClick = { onToggleDay(day) },
                label = { Text(DateFormatUtils.workingDaysLabel(day)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = SpaTealContainer,
                    selectedLabelColor = SpaTealOnContainer
                ),
                modifier = Modifier.testTag("admin_day_$day")
            )
        }
    }

    Text("Rango horario", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        HourStepperCard(
            label = "Apertura",
            hour = openHour,
            onDecrement = { onOpenHourChange(openHour - 1) },
            onIncrement = { onOpenHourChange(openHour + 1) },
            modifier = Modifier.weight(1f)
        )
        HourStepperCard(
            label = "Cierre",
            hour = closeHour,
            onDecrement = { onCloseHourChange(closeHour - 1) },
            onIncrement = { onCloseHourChange(closeHour + 1) },
            modifier = Modifier.weight(1f)
        )
    }

    Text("Intervalo entre turnos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(30, 45, 60, 90, 120).forEach { mins ->
            FilterChip(
                selected = intervalMinutes == mins,
                onClick = { onIntervalChange(mins) },
                label = { Text("$mins min") },
                modifier = Modifier.testTag("admin_interval_$mins")
            )
        }
    }

    OutlinedTextField(
        value = reminderMinText,
        onValueChange = { onReminderMinChange(it.filter(Char::isDigit).take(4)) },
        label = { Text("Recordatorio push (minutos antes)") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    )

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                Text(
                    "Turnos disponibles por día (${previewSlots.size}):",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = previewSlots.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun HourStepperCard(
    label: String,
    hour: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onDecrement) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Restar hora a $label")
                }
                Text(
                    text = String.format("%02d:00", hour),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onIncrement) {
                    Icon(Icons.Rounded.Add, contentDescription = "Sumar hora a $label")
                }
            }
        }
    }
}

@Composable
private fun SalonGeneralAdminTab(
    salonName: String,
    whatsapp: String,
    currency: String,
    address: String,
    bookingUrl: String,
    paymentUrl: String,
    welcomeMessage: String,
    onSalonNameChange: (String) -> Unit,
    onWhatsappChange: (String) -> Unit,
    onCurrencyChange: (String) -> Unit,
    onAddressChange: (String) -> Unit,
    onBookingUrlChange: (String) -> Unit,
    onPaymentUrlChange: (String) -> Unit,
    onWelcomeMessageChange: (String) -> Unit,
    onTestNotification: () -> Unit
) {
    LocalModeBanner()
    OutlinedTextField(
        value = salonName,
        onValueChange = onSalonNameChange,
        label = { Text("Nombre de la peluquería") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    )
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = whatsapp,
            onValueChange = onWhatsappChange,
            label = { Text("WhatsApp del salón") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1.4f)
        )
        OutlinedTextField(
            value = currency,
            onValueChange = { onCurrencyChange(it.take(3)) },
            label = { Text("Moneda") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(0.6f)
        )
    }
    OutlinedTextField(
        value = address,
        onValueChange = onAddressChange,
        label = { Text("Dirección") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = bookingUrl,
        onValueChange = onBookingUrlChange,
        label = { Text("URL base de reservas online") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = paymentUrl,
        onValueChange = onPaymentUrlChange,
        label = { Text("Link de pago (MercadoPago / Stripe)") },
        placeholder = { Text("https://mpago.la/...") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = welcomeMessage,
        onValueChange = onWelcomeMessageChange,
        label = { Text("Mensaje base WhatsApp ({cliente}, {mascota}, {salon})") },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedButton(
        onClick = onTestNotification,
        modifier = Modifier.fillMaxWidth().testTag("test_push_notification_button")
    ) {
        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Probar notificación push")
    }
}

@Composable
private fun ServiceEditorDialog(
    initial: ServiceEntity?,
    settings: SalonSettingsEntity,
    onDismiss: () -> Unit,
    onSave: (ServiceEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var basePriceText by remember {
        mutableStateOf(
            initial?.basePrice?.let {
                if (it % 1.0 == 0.0) it.toInt().toString() else it.toString()
            }.orEmpty()
        )
    }
    var durationText by remember { mutableStateOf((initial?.durationMinutes ?: 60).toString()) }

    val parsedPrice = basePriceText.replace(",", ".").toDoubleOrNull() ?: 0.0
    val parsedDuration = durationText.toIntOrNull()?.coerceIn(15, 300) ?: 60
    val canSave = name.isNotBlank() && parsedPrice > 0.0

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (initial == null) "Nuevo servicio" else "Editar servicio",
                    style = MaterialTheme.typography.titleLarge
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del servicio *") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("service_name_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descripción") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = basePriceText,
                        onValueChange = { basePriceText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                        label = { Text("Precio base (${settings.currencySymbol}) *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1.2f).testTag("service_price_input")
                    )
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { durationText = it.filter(Char::isDigit).take(3) },
                        label = { Text("Minutos") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(0.8f)
                    )
                }

                if (parsedPrice > 0.0) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Vista previa por tamaño:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            DogSize.entries.forEach { size ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(size.label.substringBefore(" ("), style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        DateFormatUtils.formatCurrency(calculatePrice(parsedPrice, size, settings), settings.currencySymbol),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSave(
                                (initial ?: ServiceEntity(
                                    name = "",
                                    description = "",
                                    basePrice = 0.0,
                                    durationMinutes = 60
                                )).copy(
                                    name = name.trim(),
                                    description = description.trim(),
                                    basePrice = parsedPrice,
                                    durationMinutes = parsedDuration
                                )
                            )
                        },
                        enabled = canSave,
                        modifier = Modifier.testTag("save_service_button")
                    ) {
                        Text("Guardar")
                    }
                }
            }
        }
    }
}
