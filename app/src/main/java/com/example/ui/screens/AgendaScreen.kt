package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppointmentEntity
import com.example.data.AppointmentStatus
import com.example.data.DogSize
import com.example.data.PaymentStatus
import com.example.ui.components.CompactPill
import com.example.ui.components.PaymentBadge
import com.example.ui.components.PetAvatar
import com.example.ui.components.StatusBadge
import com.example.ui.theme.SpaTealContainer
import com.example.ui.theme.SpaTealOnContainer
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppGreenContainer
import com.example.util.DateFormatUtils
import com.example.viewmodel.GuauSpaUiState

@Composable
fun AgendaScreen(
    state: GuauSpaUiState,
    onSelectDate: (String) -> Unit,
    onSelectStatusFilter: (AppointmentStatus?) -> Unit,
    onNewAppointment: () -> Unit,
    onEditAppointment: (AppointmentEntity) -> Unit,
    onAdvanceStatus: (AppointmentEntity, AppointmentStatus) -> Unit,
    onOpenPayment: (AppointmentEntity) -> Unit,
    onSendWhatsAppReminder: (AppointmentEntity) -> Unit,
    onSchedulePushReminder: (AppointmentEntity) -> Unit,
    onDeleteAppointment: (AppointmentEntity) -> Unit,
    onOpenBookingPortal: () -> Unit,
    onLoadSampleData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateStrip = remember { DateFormatUtils.generateDateStrip(startDaysOffset = -1, count = 14) }
    val daySummary = remember(state.appointments, state.selectedDateKey) {
        state.buildReportSummary(state.selectedDateKey)
    }
    val dayAppointments = state.appointmentsForSelectedDate
    val totalInDb = state.appointments.size + state.clients.size

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("agenda_list"),
        contentPadding = PaddingValues(bottom = 104.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                HeroBannerCard(
                    salonName = state.settings.salonName,
                    dateLabel = DateFormatUtils.formatDayLabel(state.selectedDateKey),
                    totalTurns = daySummary.totalAppointments,
                    collectedText = DateFormatUtils.formatCurrency(daySummary.totalCollected, state.settings.currencySymbol),
                    pendingText = DateFormatUtils.formatCurrency(daySummary.totalPending, state.settings.currencySymbol),
                    onOpenBookingPortal = onOpenBookingPortal
                )

                DateStripRow(
                    dates = dateStrip,
                    selectedDate = state.selectedDateKey,
                    appointments = state.appointments,
                    onSelectDate = onSelectDate
                )

                StatusFilterRow(
                    selected = state.statusFilter,
                    onSelect = onSelectStatusFilter
                )
            }
        }

        if (dayAppointments.isEmpty()) {
            item {
                AnimatedVisibility(visible = true, enter = fadeIn()) {
                    EmptyAgendaCard(
                        dateLabel = DateFormatUtils.formatFullDate(state.selectedDateKey),
                        showSampleButton = totalInDb == 0,
                        onNewAppointment = onNewAppointment,
                        onLoadSampleData = onLoadSampleData,
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        } else {
            items(dayAppointments, key = { it.id }) { appointment ->
                AppointmentCard(
                    appointment = appointment,
                    currencySymbol = state.settings.currencySymbol,
                    onAdvanceStatus = { next -> onAdvanceStatus(appointment, next) },
                    onOpenPayment = { onOpenPayment(appointment) },
                    onSendWhatsApp = { onSendWhatsAppReminder(appointment) },
                    onScheduleReminder = { onSchedulePushReminder(appointment) },
                    onEdit = { onEditAppointment(appointment) },
                    onDelete = { onDeleteAppointment(appointment) },
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    salonName: String,
    dateLabel: String,
    totalTurns: Int,
    collectedText: String,
    pendingText: String,
    onOpenBookingPortal: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_grooming)
    } else null

    Card(
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(188.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = R.drawable.img_hero_grooming,
                contentDescription = stringResource(R.string.cd_hero_spa),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x55062C2E),
                                Color(0xCC062C2E)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = salonName,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Resumen de $dateLabel",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Surface(
                        color = Color.White.copy(alpha = 0.2f),
                        contentColor = Color.White,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .testTag("hero_booking_link_button")
                            .clickable(onClick = onOpenBookingPortal)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Link reserva",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HeroStatPill(label = "Turnos", value = totalTurns.toString(), modifier = Modifier.weight(1f))
                    HeroStatPill(label = "Cobrado", value = collectedText, modifier = Modifier.weight(1.2f))
                    HeroStatPill(label = "Pendiente", value = pendingText, modifier = Modifier.weight(1.2f))
                }
            }
        }
    }
}

@Composable
private fun HeroStatPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = Color.White.copy(alpha = 0.17f),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.82f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DateStripRow(
    dates: List<String>,
    selectedDate: String,
    appointments: List<AppointmentEntity>,
    onSelectDate: (String) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 2.dp)
    ) {
        items(dates, key = { it }) { dateKey ->
            val isSelected = dateKey == selectedDate
            val countForDay = appointments.count {
                it.dateKey == dateKey && AppointmentStatus.fromName(it.status) != AppointmentStatus.CANCELADO
            }
            Surface(
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                shape = RoundedCornerShape(16.dp),
                tonalElevation = if (isSelected) 3.dp else 1.dp,
                modifier = Modifier
                    .width(58.dp)
                    .clickable { onSelectDate(dateKey) }
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = DateFormatUtils.formatWeekdayShort(dateKey),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = DateFormatUtils.formatDayNumber(dateKey),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                when {
                                    countForDay == 0 -> Color.Transparent
                                    isSelected -> MaterialTheme.colorScheme.onPrimary
                                    else -> MaterialTheme.colorScheme.secondary
                                }
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusFilterRow(
    selected: AppointmentStatus?,
    onSelect: (AppointmentStatus?) -> Unit
) {
    val options: List<AppointmentStatus?> = listOf(
        null,
        AppointmentStatus.PENDIENTE,
        AppointmentStatus.CONFIRMADO,
        AppointmentStatus.EN_BANO,
        AppointmentStatus.LISTO,
        AppointmentStatus.COMPLETADO
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(options.size) { index ->
            val opt = options[index]
            val isSelected = selected == opt
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(opt) },
                label = { Text(opt?.label ?: "Todos") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    }
}

@Composable
private fun AppointmentCard(
    appointment: AppointmentEntity,
    currencySymbol: String,
    onAdvanceStatus: (AppointmentStatus) -> Unit,
    onOpenPayment: () -> Unit,
    onSendWhatsApp: () -> Unit,
    onScheduleReminder: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val status = AppointmentStatus.fromName(appointment.status)
    val payStatus = PaymentStatus.fromName(appointment.paymentStatus)
    val size = DogSize.fromName(appointment.petSize)
    val nextStatus = status.nextStatus()
    val nextLabel = status.nextActionLabel()

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = appointment.timeSlot,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${appointment.durationMinutes}m",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                PetAvatar(petName = appointment.petName, sizeDp = 44)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = appointment.petName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (appointment.bookedViaLink) {
                            CompactPill(
                                label = "Link",
                                containerColor = SpaTealContainer,
                                contentColor = SpaTealOnContainer,
                                icon = Icons.Rounded.Link
                            )
                        }
                    }
                    Text(
                        text = "${appointment.breed} · ${size.label.substringBefore(" (")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Dueño/a: ${appointment.ownerName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = DateFormatUtils.formatCurrency(appointment.price, currencySymbol),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(status = status)
                PaymentBadge(status = payStatus)
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = appointment.serviceName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (appointment.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Nota: ${appointment.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onScheduleReminder,
                    modifier = Modifier.testTag("reminder_button_${appointment.id}")
                ) {
                    Icon(
                        imageVector = if (appointment.reminderScheduled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                        contentDescription = "Programar recordatorio push",
                        tint = if (appointment.reminderScheduled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onSendWhatsApp,
                    modifier = Modifier.testTag("whatsapp_reminder_${appointment.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Chat,
                        contentDescription = "Enviar recordatorio por WhatsApp",
                        tint = WhatsAppGreen
                    )
                }
                IconButton(
                    onClick = onOpenPayment,
                    modifier = Modifier.testTag("payment_button_${appointment.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Payments,
                        contentDescription = "Registrar pago",
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Editar turno",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Eliminar turno",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                if (nextStatus != null && nextLabel != null) {
                    FilledTonalButton(
                        onClick = { onAdvanceStatus(nextStatus) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("advance_status_${appointment.id}")
                    ) {
                        Text(nextLabel, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyAgendaCard(
    dateLabel: String,
    showSampleButton: Boolean,
    onNewAppointment: () -> Unit,
    onLoadSampleData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_schedule)
    } else null

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                model = R.drawable.img_empty_schedule,
                contentDescription = stringResource(R.string.cd_empty_schedule),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(200.dp)
                    .height(150.dp)
                    .clip(RoundedCornerShape(20.dp))
            )
            Text(
                text = "Sin turnos agendados",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
            Text(
                text = "No hay baños programados para $dateLabel. Agendá un turno manual o compartí el link por WhatsApp.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onNewAppointment,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("empty_new_appointment_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Agendar primer turno")
            }
            if (showSampleButton) {
                OutlinedButton(
                    onClick = onLoadSampleData,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.secondary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("load_sample_data_button")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cargar datos de prueba")
                }
            }
        }
    }
}
