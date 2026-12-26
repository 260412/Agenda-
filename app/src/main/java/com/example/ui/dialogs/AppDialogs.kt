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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppointmentEntity
import com.example.data.AppointmentStatus
import com.example.data.ClientEntity
import com.example.data.DogSize
import com.example.data.PaymentMethod
import com.example.data.SalonSettingsEntity
import com.example.data.ServiceEntity
import com.example.data.calculatePrice
import com.example.ui.theme.WhatsAppGreen
import com.example.util.DateFormatUtils
import com.example.util.WhatsAppHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppointmentEditorDialog(
    initial: AppointmentEntity? = null,
    preselectedClient: ClientEntity? = null,
    defaultDateKey: String,
    clients: List<ClientEntity>,
    services: List<ServiceEntity>,
    settings: SalonSettingsEntity,
    availableSlotsForDate: (String) -> List<String>,
    onDismiss: () -> Unit,
    onSave: (AppointmentEntity, scheduleReminder: Boolean) -> Unit
) {
    val isEditing = initial != null
    var selectedClientId by remember { mutableStateOf(initial?.clientId ?: preselectedClient?.id ?: 0L) }
    var ownerName by remember { mutableStateOf(initial?.ownerName ?: preselectedClient?.ownerName.orEmpty()) }
    var ownerPhone by remember { mutableStateOf(initial?.ownerPhone ?: preselectedClient?.phone.orEmpty()) }
    var petName by remember { mutableStateOf(initial?.petName ?: preselectedClient?.petName.orEmpty()) }
    var breed by remember { mutableStateOf(initial?.breed ?: preselectedClient?.breed.orEmpty()) }
    var size by remember {
        mutableStateOf(
            DogSize.fromName(initial?.petSize ?: preselectedClient?.petSize ?: DogSize.MEDIANO.name)
        )
    }
    var selectedServiceId by remember {
        mutableStateOf(initial?.serviceId ?: services.firstOrNull()?.id ?: 0L)
    }
    var dateKey by remember { mutableStateOf(initial?.dateKey ?: defaultDateKey) }
    val dateStrip = remember { DateFormatUtils.generateDateStrip(startDaysOffset = 0, count = 14) }
    val baseSlots = remember(dateKey, settings) {
        DateFormatUtils.generateTimeSlots(settings.openHour, settings.closeHour, settings.slotIntervalMinutes)
    }
    val freeSlots = remember(dateKey) { availableSlotsForDate(dateKey) }
    var timeSlot by remember {
        mutableStateOf(initial?.timeSlot ?: freeSlots.firstOrNull() ?: baseSlots.firstOrNull() ?: "10:00")
    }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }
    var scheduleReminder by remember { mutableStateOf(initial?.reminderScheduled ?: true) }

    val selectedService = services.firstOrNull { it.id == selectedServiceId } ?: services.firstOrNull()
    val price = selectedService?.let { calculatePrice(it.basePrice, size, settings) } ?: (initial?.price ?: 0.0)
    val isClosedDay = !DateFormatUtils.isWorkingDay(dateKey, settings.workingDays)
    val canSave = ownerName.isNotBlank() && petName.isNotBlank() && selectedService != null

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
                .padding(horizontal = 16.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isEditing) "Editar turno" else "Nuevo turno de baño",
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cerrar")
                    }
                }

                if (!isEditing && clients.isNotEmpty()) {
                    Text("Cliente existente (opcional):", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(clients, key = { it.id }) { client ->
                            FilterChip(
                                selected = selectedClientId == client.id,
                                onClick = {
                                    selectedClientId = client.id
                                    ownerName = client.ownerName
                                    ownerPhone = client.phone
                                    petName = client.petName
                                    breed = client.breed
                                    size = DogSize.fromName(client.petSize)
                                },
                                label = { Text("${client.petName} (${client.ownerName.substringBefore(" ")})") }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = ownerName,
                    onValueChange = { ownerName = it },
                    label = { Text("Nombre del dueño *") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("appt_owner_input")
                )
                OutlinedTextField(
                    value = ownerPhone,
                    onValueChange = { ownerPhone = it },
                    label = { Text("WhatsApp (ej. 5491155551234)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = petName,
                        onValueChange = { petName = it },
                        label = { Text("Mascota *") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).testTag("appt_pet_input")
                    )
                    OutlinedTextField(
                        value = breed,
                        onValueChange = { breed = it },
                        label = { Text("Raza") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Tamaño:", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DogSize.entries.forEach { d ->
                        FilterChip(
                            selected = size == d,
                            onClick = { size = d },
                            label = { Text(d.label.substringBefore(" (")) }
                        )
                    }
                }

                Text("Servicio:", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    services.forEach { svc ->
                        FilterChip(
                            selected = selectedService?.id == svc.id,
                            onClick = { selectedServiceId = svc.id },
                            label = { Text("${svc.name} (${DateFormatUtils.formatCurrency(calculatePrice(svc.basePrice, size, settings), settings.currencySymbol)})") }
                        )
                    }
                }

                Text("Fecha:", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(dateStrip, key = { it }) { dk ->
                        FilterChip(
                            selected = dateKey == dk,
                            onClick = { dateKey = dk },
                            label = { Text("${DateFormatUtils.formatWeekdayShort(dk)} ${DateFormatUtils.formatDayNumber(dk)}") }
                        )
                    }
                }

                Text("Horario:", style = MaterialTheme.typography.labelMedium)
                if (isClosedDay) {
                    Text(
                        text = "Según tu configuración, el salón está cerrado este día (como administrador podés agendar igual).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    baseSlots.forEach { slot ->
                        val isOccupied = !isClosedDay && slot !in freeSlots && slot != initial?.timeSlot
                        FilterChip(
                            selected = timeSlot == slot,
                            onClick = { timeSlot = slot },
                            enabled = !isOccupied,
                            label = { Text(if (isOccupied) "$slot (ocupado)" else slot) }
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas o cuidados especiales") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Recordatorio push automático", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${settings.reminderMinutesBefore} min antes del turno",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = scheduleReminder, onCheckedChange = { scheduleReminder = it })
                }

                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Precio total", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            DateFormatUtils.formatCurrency(price, settings.currencySymbol),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onDismiss) { Text("Cancelar") }
                        Button(
                            onClick = {
                                val svc = selectedService ?: return@Button
                                val entity = (initial ?: AppointmentEntity(
                                    clientId = selectedClientId,
                                    ownerName = ownerName.trim(),
                                    ownerPhone = ownerPhone.trim(),
                                    petName = petName.trim(),
                                    breed = breed.trim().ifEmpty { "Mestizo" },
                                    petSize = size.name,
                                    serviceId = svc.id,
                                    serviceName = svc.name,
                                    dateKey = dateKey,
                                    timeSlot = timeSlot,
                                    durationMinutes = svc.durationMinutes,
                                    price = price,
                                    status = AppointmentStatus.CONFIRMADO.name
                                )).copy(
                                    clientId = selectedClientId,
                                    ownerName = ownerName.trim(),
                                    ownerPhone = ownerPhone.trim(),
                                    petName = petName.trim(),
                                    breed = breed.trim().ifEmpty { "Mestizo" },
                                    petSize = size.name,
                                    serviceId = svc.id,
                                    serviceName = svc.name,
                                    dateKey = dateKey,
                                    timeSlot = timeSlot,
                                    durationMinutes = svc.durationMinutes,
                                    price = price,
                                    notes = notes.trim(),
                                    reminderScheduled = scheduleReminder
                                )
                                onSave(entity, scheduleReminder)
                            },
                            enabled = canSave,
                            modifier = Modifier.testTag("save_appointment_button")
                        ) {
                            Text("Guardar turno")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClientEditorDialog(
    initial: ClientEntity? = null,
    onDismiss: () -> Unit,
    onSave: (ClientEntity) -> Unit
) {
    var ownerName by remember { mutableStateOf(initial?.ownerName.orEmpty()) }
    var phone by remember { mutableStateOf(initial?.phone.orEmpty()) }
    var petName by remember { mutableStateOf(initial?.petName.orEmpty()) }
    var breed by remember { mutableStateOf(initial?.breed.orEmpty()) }
    var size by remember { mutableStateOf(DogSize.fromName(initial?.petSize ?: DogSize.MEDIANO.name)) }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }

    val canSave = ownerName.isNotBlank() && petName.isNotBlank()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (initial == null) "Nuevo cliente" else "Editar cliente",
                    style = MaterialTheme.typography.titleLarge
                )
                OutlinedTextField(
                    value = ownerName,
                    onValueChange = { ownerName = it },
                    label = { Text("Nombre del dueño *") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("client_owner_input")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("WhatsApp (con código de país)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = petName,
                    onValueChange = { petName = it },
                    label = { Text("Nombre de la mascota *") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("client_pet_input")
                )
                OutlinedTextField(
                    value = breed,
                    onValueChange = { breed = it },
                    label = { Text("Raza") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Tamaño:", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DogSize.entries.forEach { d ->
                        FilterChip(
                            selected = size == d,
                            onClick = { size = d },
                            label = { Text(d.label.substringBefore(" (")) }
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Preferencias, alergias o comportamiento") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSave(
                                (initial ?: ClientEntity(
                                    ownerName = "",
                                    phone = "",
                                    petName = "",
                                    breed = ""
                                )).copy(
                                    ownerName = ownerName.trim(),
                                    phone = phone.trim(),
                                    petName = petName.trim(),
                                    breed = breed.trim().ifEmpty { "Mestizo" },
                                    petSize = size.name,
                                    notes = notes.trim()
                                )
                            )
                        },
                        enabled = canSave,
                        modifier = Modifier.testTag("save_client_button")
                    ) {
                        Text("Guardar")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PaymentDialog(
    appointment: AppointmentEntity,
    settings: SalonSettingsEntity,
    onDismiss: () -> Unit,
    onSavePayment: (amountPaid: Double, method: PaymentMethod, reference: String) -> Unit
) {
    val context = LocalContext.current
    var method by remember { mutableStateOf(PaymentMethod.fromName(appointment.paymentMethod)) }
    var amountText by remember {
        mutableStateOf(
            if (appointment.amountPaid > 0) appointment.amountPaid.toInt().toString()
            else appointment.price.toInt().toString()
        )
    }
    var reference by remember { mutableStateOf(appointment.paymentReference) }
    val sym = settings.currencySymbol
    val parsedAmount = amountText.replace(",", ".").toDoubleOrNull() ?: 0.0

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Registrar pago", style = MaterialTheme.typography.titleLarge)
                Text(
                    "${appointment.petName} · ${appointment.serviceName}\nTotal del turno: ${DateFormatUtils.formatCurrency(appointment.price, sym)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text("Método de pago:", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PaymentMethod.entries.forEach { pm ->
                        FilterChip(
                            selected = method == pm,
                            onClick = { method = pm },
                            label = { Text(pm.label) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { amountText = (appointment.price * 0.5).toInt().toString() },
                        modifier = Modifier.weight(1f)
                    ) { Text("Seña 50%") }
                    OutlinedButton(
                        onClick = { amountText = appointment.price.toInt().toString() },
                        modifier = Modifier.weight(1f)
                    ) { Text("Pago total") }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                    label = { Text("Monto cobrado ($sym)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("payment_amount_input")
                )

                OutlinedTextField(
                    value = reference,
                    onValueChange = { reference = it },
                    label = { Text("Comprobante / Referencia (opcional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (settings.paymentLinkUrl.isNotBlank()) {
                    OutlinedButton(
                        onClick = { WhatsAppHelper.openExternalUrl(context, settings.paymentLinkUrl) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Abrir pasarela externa")
                    }
                }

                Button(
                    onClick = {
                        val updated = appointment.copy(
                            amountPaid = parsedAmount.coerceIn(0.0, appointment.price),
                            paymentMethod = method.name,
                            paymentReference = reference.trim()
                        )
                        val msg = WhatsAppHelper.buildReceiptMessage(updated, settings)
                        WhatsAppHelper.openWhatsApp(context, updated.ownerPhone, msg)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Enviar recibo por WhatsApp")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSavePayment(parsedAmount, method, reference) },
                        modifier = Modifier.testTag("save_payment_button")
                    ) {
                        Text("Confirmar cobro")
                    }
                }
            }
        }
    }
}
