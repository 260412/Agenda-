package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppointmentEntity
import com.example.data.DogSize
import com.example.data.ServiceEntity
import com.example.data.calculatePrice
import com.example.ui.components.LocalModeBanner
import com.example.ui.theme.PaidEmerald
import com.example.ui.theme.PaidEmeraldContainer
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppGreenContainer
import com.example.util.DateFormatUtils
import com.example.util.WhatsAppHelper
import com.example.viewmodel.GuauSpaUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookingPortalScreen(
    state: GuauSpaUiState,
    onCreatePortalBooking: (
        ownerName: String,
        ownerPhone: String,
        petName: String,
        breed: String,
        size: DogSize,
        service: ServiceEntity,
        dateKey: String,
        timeSlot: String,
        notes: String,
        onSaved: (AppointmentEntity) -> Unit
    ) -> Unit,
    onSendWhatsAppFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedMode by remember { mutableIntStateOf(0) } // 0 = Enviar Enlace, 1 = Portal Cliente

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("booking_portal_screen"),
        contentPadding = PaddingValues(bottom = 104.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 800.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = selectedMode == 0,
                        onClick = { selectedMode = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("booking_mode_whatsapp")
                    ) {
                        Text("Enviar enlace")
                    }
                    SegmentedButton(
                        selected = selectedMode == 1,
                        onClick = { selectedMode = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("booking_mode_portal")
                    ) {
                        Text("Vista cliente")
                    }
                }

                AnimatedContent(targetState = selectedMode, label = "booking_mode") { mode ->
                    if (mode == 0) {
                        WhatsAppInviteSection(
                            state = state,
                            onSendWhatsApp = { phone, msg ->
                                WhatsAppHelper.openWhatsApp(context, phone, msg)
                                onSendWhatsAppFeedback("Abriendo WhatsApp con enlace de reserva…")
                            },
                            onCopy = { link ->
                                WhatsAppHelper.copyToClipboard(context, "Enlace de reserva Mr. Dog Grooming", link)
                                onSendWhatsAppFeedback("Enlace copiado al portapapeles")
                            },
                            onShare = { msg ->
                                WhatsAppHelper.sharePlainText(context, msg, "Compartir enlace de reserva")
                            }
                        )
                    } else {
                        SelfServicePortalSection(
                            state = state,
                            onConfirmBooking = { owner, phone, pet, breed, size, service, date, slot, notes, onSaved ->
                                onCreatePortalBooking(owner, phone, pet, breed, size, service, date, slot, notes, onSaved)
                            },
                            onSendConfirmationWhatsApp = { appt ->
                                val msg = WhatsAppHelper.buildReminderMessage(appt, state.settings)
                                WhatsAppHelper.openWhatsApp(context, appt.ownerPhone, msg)
                            }
                        )
                    }
                }

                LocalModeBanner()
            }
        }
    }
}

@Composable
private fun WhatsAppInviteSection(
    state: GuauSpaUiState,
    onSendWhatsApp: (phone: String, message: String) -> Unit,
    onCopy: (String) -> Unit,
    onShare: (String) -> Unit
) {
    var recipientName by remember { mutableStateOf("") }
    var petName by remember { mutableStateOf("") }
    var recipientPhone by remember { mutableStateOf("") }

    val bookingLink = remember(state.settings, recipientName, petName, recipientPhone) {
        WhatsAppHelper.buildBookingLink(state.settings, recipientName, petName, recipientPhone)
    }
    val inviteMessage = remember(state.settings, recipientName, petName, recipientPhone) {
        WhatsAppHelper.buildInviteMessage(state.settings, recipientName, petName, recipientPhone)
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        color = WhatsAppGreenContainer,
                        contentColor = WhatsAppGreen,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Link,
                            contentDescription = null,
                            modifier = Modifier.padding(10.dp).size(22.dp)
                        )
                    }
                    Column {
                        Text("Enlace para reservar por WhatsApp", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "El dueño abre el link, elige día y horario disponible.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (state.clients.isNotEmpty()) {
                    Text(
                        "Elegir cliente rápido:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.clients, key = { it.id }) { client ->
                            FilterChip(
                                selected = recipientPhone == client.phone && petName == client.petName,
                                onClick = {
                                    recipientName = client.ownerName
                                    petName = client.petName
                                    recipientPhone = client.phone
                                },
                                label = { Text("${client.ownerName.substringBefore(" ")} (${client.petName})") }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = recipientName,
                    onValueChange = { recipientName = it },
                    label = { Text("Nombre del dueño (opcional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = petName,
                        onValueChange = { petName = it },
                        label = { Text("Mascota") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = recipientPhone,
                        onValueChange = { recipientPhone = it },
                        label = { Text("WhatsApp (con código país)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1.2f)
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Vista previa del mensaje:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = inviteMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Button(
                    onClick = { onSendWhatsApp(recipientPhone, inviteMessage) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WhatsAppGreen,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("send_booking_whatsapp_button")
                ) {
                    Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Enviar enlace por WhatsApp")
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { onCopy(bookingLink) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copiar link")
                    }
                    FilledTonalButton(
                        onClick = { onShare(inviteMessage) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Compartir")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelfServicePortalSection(
    state: GuauSpaUiState,
    onConfirmBooking: (
        ownerName: String,
        ownerPhone: String,
        petName: String,
        breed: String,
        size: DogSize,
        service: ServiceEntity,
        dateKey: String,
        timeSlot: String,
        notes: String,
        onSaved: (AppointmentEntity) -> Unit
    ) -> Unit,
    onSendConfirmationWhatsApp: (AppointmentEntity) -> Unit
) {
    val dateStrip = remember { DateFormatUtils.generateDateStrip(startDaysOffset = 0, count = 14) }
    var selectedServiceId by remember(state.services) { mutableStateOf(state.services.firstOrNull()?.id) }
    var selectedSize by remember { mutableStateOf(DogSize.MEDIANO) }
    var selectedDate by remember { mutableStateOf(DateFormatUtils.todayKey()) }
    val openSlots = remember(selectedDate, state.appointments, state.settings) {
        state.availableSlotsForDate(selectedDate)
    }
    var selectedSlot by remember(openSlots) { mutableStateOf(openSlots.firstOrNull().orEmpty()) }
    var ownerName by remember { mutableStateOf("") }
    var ownerPhone by remember { mutableStateOf("") }
    var petName by remember { mutableStateOf("") }
    var breed by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var confirmedAppointment by remember { mutableStateOf<AppointmentEntity?>(null) }

    val selectedService = state.services.firstOrNull { it.id == selectedServiceId } ?: state.services.firstOrNull()
    val estimatedPrice = selectedService?.let { calculatePrice(it.basePrice, selectedSize, state.settings) } ?: 0.0
    val isClosedDay = !DateFormatUtils.isWorkingDay(selectedDate, state.settings.workingDays)
    val canSubmit = selectedService != null && !isClosedDay && selectedSlot.isNotBlank() &&
        ownerName.isNotBlank() && petName.isNotBlank()

    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_service_bath) else null

    if (confirmedAppointment != null) {
        val appt = confirmedAppointment!!
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = PaidEmeraldContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = PaidEmerald,
                    modifier = Modifier.size(52.dp)
                )
                Text("¡Turno reservado!", style = MaterialTheme.typography.headlineMedium, color = PaidEmerald)
                Text(
                    "${appt.petName} · ${appt.serviceName}\n${DateFormatUtils.formatFullDate(appt.dateKey)} a las ${appt.timeSlot} hs",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "Total estimado: ${DateFormatUtils.formatCurrency(appt.price, state.settings.currencySymbol)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PaidEmerald
                )
                Button(
                    onClick = { onSendConfirmationWhatsApp(appt) },
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Chat, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Enviar comprobante por WhatsApp")
                }
                OutlinedButton(
                    onClick = {
                        confirmedAppointment = null
                        ownerName = ""
                        ownerPhone = ""
                        petName = ""
                        breed = ""
                        notes = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Hacer otra reserva")
                }
            }
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth().height(144.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(
                    model = R.drawable.img_service_bath,
                    contentDescription = stringResource(R.string.cd_service_bath),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color(0x33000000), Color(0xBB062C2E))))
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text("Reservá el baño de tu perro", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(
                        "Elegí servicio, día y hora libre en ${state.settings.salonName}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("1. Elegí el servicio", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                state.services.forEach { service ->
                    val isSelected = service.id == selectedService?.id
                    val priceForSize = calculatePrice(service.basePrice, selectedSize, state.settings)
                    Surface(
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedServiceId = service.id }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Spa,
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(service.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${service.durationMinutes} min · ${service.description}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                DateFormatUtils.formatCurrency(priceForSize, state.settings.currencySymbol),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Text("2. Tamaño de tu mascota", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DogSize.entries.forEach { size ->
                        FilterChip(
                            selected = selectedSize == size,
                            onClick = { selectedSize = size },
                            label = { Text(size.label.substringBefore(" (")) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        )
                    }
                }

                Text("3. Día y hora disponible", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(dateStrip, key = { it }) { dk ->
                        val active = dk == selectedDate
                        Surface(
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                            contentColor = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.clickable { selectedDate = dk }
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(DateFormatUtils.formatWeekdayShort(dk), style = MaterialTheme.typography.labelSmall)
                                Text(DateFormatUtils.formatDayNumber(dk), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (isClosedDay) {
                    Text(
                        "Cerrado este día según los horarios del salón. Probá otra fecha.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                } else if (openSlots.isEmpty()) {
                    Text(
                        "No quedan horarios libres este día. Probá otra fecha.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        openSlots.forEach { slot ->
                            FilterChip(
                                selected = selectedSlot == slot,
                                onClick = { selectedSlot = slot },
                                label = { Text("$slot hs") }
                            )
                        }
                    }
                }

                Text("4. Tus datos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = ownerName,
                    onValueChange = { ownerName = it },
                    label = { Text("Tu nombre y apellido *") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ownerPhone,
                    onValueChange = { ownerPhone = it },
                    label = { Text("Tu WhatsApp (para recordatorio)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = petName,
                        onValueChange = { petName = it },
                        label = { Text("Nombre del perro *") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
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
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Observaciones (alergias, carácter…)") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        val svc = selectedService ?: return@Button
                        onConfirmBooking(ownerName, ownerPhone, petName, breed, selectedSize, svc, selectedDate, selectedSlot, notes) { saved ->
                            confirmedAppointment = saved
                        }
                    },
                    enabled = canSubmit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("confirm_portal_booking_button")
                ) {
                    Text("Confirmar reserva · ${DateFormatUtils.formatCurrency(estimatedPrice, state.settings.currencySymbol)}")
                }
            }
        }
    }
}
