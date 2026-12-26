package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppointmentEntity
import com.example.data.PaymentMethod
import com.example.data.PaymentStatus
import com.example.ui.components.PaymentBadge
import com.example.ui.theme.PaidEmerald
import com.example.ui.theme.PaidEmeraldContainer
import com.example.ui.theme.SpaApricotContainer
import com.example.ui.theme.SpaApricotOnContainer
import com.example.ui.theme.SpaTealContainer
import com.example.ui.theme.SpaTealOnContainer
import com.example.ui.theme.WhatsAppGreen
import com.example.util.DateFormatUtils
import com.example.util.WhatsAppHelper
import com.example.viewmodel.GuauSpaUiState

@Composable
fun ReportsScreen(
    state: GuauSpaUiState,
    onSelectReportDate: (String) -> Unit,
    onOpenPayment: (AppointmentEntity) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val summary = remember(state.appointments, state.reportDateKey) {
        state.buildReportSummary(state.reportDateKey)
    }
    val dayTransactions = remember(state.appointments, state.reportDateKey) {
        state.appointments.filter { it.dateKey == state.reportDateKey }.sortedBy { it.timeSlot }
    }
    val sym = state.settings.currencySymbol

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("reports_screen"),
        contentPadding = PaddingValues(bottom = 104.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Date switcher
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = { onSelectReportDate(DateFormatUtils.addDays(state.reportDateKey, -1)) }) {
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = "Día anterior")
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = DateFormatUtils.formatDayLabel(state.reportDateKey),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = DateFormatUtils.formatFullDate(state.reportDateKey),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onSelectReportDate(DateFormatUtils.addDays(state.reportDateKey, 1)) }) {
                            Icon(Icons.Rounded.ChevronRight, contentDescription = "Día siguiente")
                        }
                    }
                }

                // KPI Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ReportKpiCard(
                        title = "Cobrado hoy",
                        value = DateFormatUtils.formatCurrency(summary.totalCollected, sym),
                        bg = PaidEmeraldContainer,
                        fg = PaidEmerald,
                        modifier = Modifier.weight(1f)
                    )
                    ReportKpiCard(
                        title = "Pendiente",
                        value = DateFormatUtils.formatCurrency(summary.totalPending, sym),
                        bg = SpaApricotContainer,
                        fg = SpaApricotOnContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ReportKpiCard(
                        title = "Turnos (${summary.completedCount} entregados)",
                        value = summary.totalAppointments.toString(),
                        bg = SpaTealContainer,
                        fg = SpaTealOnContainer,
                        modifier = Modifier.weight(1f)
                    )
                    ReportKpiCard(
                        title = "Ticket promedio",
                        value = DateFormatUtils.formatCurrency(summary.averageTicket, sym),
                        bg = MaterialTheme.colorScheme.surfaceContainer,
                        fg = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }

                // 7-day Revenue Chart
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Ingresos de los últimos 7 días",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        RevenueBarChart(
                            data = summary.lastSevenDaysRevenue,
                            selectedDateKey = state.reportDateKey,
                            currencySymbol = sym
                        )
                    }
                }

                // Payment Methods & External Payment Link Gateway
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Pasarela y métodos de pago",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        val totalPaid = summary.totalCollected.coerceAtLeast(1.0)
                        PaymentMethodRow(
                            icon = Icons.Rounded.Payments,
                            label = PaymentMethod.EFECTIVO.label,
                            amountText = DateFormatUtils.formatCurrency(summary.methodBreakdown[PaymentMethod.EFECTIVO] ?: 0.0, sym),
                            progress = ((summary.methodBreakdown[PaymentMethod.EFECTIVO] ?: 0.0) / totalPaid).toFloat()
                        )
                        PaymentMethodRow(
                            icon = Icons.Rounded.AccountBalance,
                            label = PaymentMethod.TRANSFERENCIA.label,
                            amountText = DateFormatUtils.formatCurrency(summary.methodBreakdown[PaymentMethod.TRANSFERENCIA] ?: 0.0, sym),
                            progress = ((summary.methodBreakdown[PaymentMethod.TRANSFERENCIA] ?: 0.0) / totalPaid).toFloat()
                        )
                        PaymentMethodRow(
                            icon = Icons.Rounded.CreditCard,
                            label = PaymentMethod.TARJETA_LINK.label,
                            amountText = DateFormatUtils.formatCurrency(summary.methodBreakdown[PaymentMethod.TARJETA_LINK] ?: 0.0, sym),
                            progress = ((summary.methodBreakdown[PaymentMethod.TARJETA_LINK] ?: 0.0) / totalPaid).toFloat()
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        if (state.settings.paymentLinkUrl.isNotBlank()) {
                            OutlinedButton(
                                onClick = { WhatsAppHelper.openExternalUrl(context, state.settings.paymentLinkUrl) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Abrir link de cobro (MercadoPago / Stripe)")
                            }
                        } else {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Agregá tu enlace de MercadoPago o Stripe en Configuración para enviar links de cobro reales.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    OutlinedButton(onClick = onOpenSettings) {
                                        Text("Configurar")
                                    }
                                }
                            }
                        }
                    }
                }

                // Share report button
                Button(
                    onClick = {
                        val text = state.formatShareableReport(state.reportDateKey)
                        WhatsAppHelper.sharePlainText(context, text, "Compartir reporte diario")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_daily_report_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Compartir reporte diario")
                }

                Text(
                    text = "Movimientos del día",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        if (dayTransactions.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = "No hay turnos ni cobros registrados para esta fecha.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(dayTransactions, key = { it.id }) { appt ->
                TransactionRowCard(
                    appointment = appt,
                    currencySymbol = sym,
                    onEditPayment = { onOpenPayment(appt) },
                    onSendReceipt = {
                        val msg = WhatsAppHelper.buildReceiptMessage(appt, state.settings)
                        WhatsAppHelper.openWhatsApp(context, appt.ownerPhone, msg)
                    },
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun ReportKpiCard(
    title: String,
    value: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = bg,
        contentColor = fg,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = title, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(text = value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun RevenueBarChart(
    data: List<Pair<String, Double>>,
    selectedDateKey: String,
    currencySymbol: String
) {
    val maxVal = (data.maxOfOrNull { it.second } ?: 0.0).coerceAtLeast(1000.0)
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
    val trackColor = MaterialTheme.colorScheme.surfaceContainer

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val count = data.size.coerceAtLeast(1)
                val gap = 12.dp.toPx()
                val totalGap = gap * (count - 1)
                val barWidth = ((size.width - totalGap) / count).coerceAtLeast(12f)
                data.forEachIndexed { idx, (dateKey, amount) ->
                    val x = idx * (barWidth + gap)
                    // Background track
                    drawRoundRect(
                        color = trackColor,
                        topLeft = Offset(x, 0f),
                        size = Size(barWidth, size.height),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    val ratio = (amount / maxVal).toFloat().coerceIn(0f, 1f)
                    val barHeight = (size.height * ratio).coerceAtLeast(if (amount > 0) 10f else 0f)
                    if (barHeight > 0f) {
                        drawRoundRect(
                            color = if (dateKey == selectedDateKey) activeColor else inactiveColor,
                            topLeft = Offset(x, size.height - barHeight),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            data.forEach { (dateKey, _) ->
                Text(
                    text = DateFormatUtils.formatWeekdayShort(dateKey),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (dateKey == selectedDateKey) FontWeight.Bold else FontWeight.Normal,
                    color = if (dateKey == selectedDateKey) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
        val weekTotal = data.sumOf { it.second }
        Text(
            text = "Total acumulado 7 días: ${DateFormatUtils.formatCurrency(weekTotal, currencySymbol)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PaymentMethodRow(
    icon: ImageVector,
    label: String,
    amountText: String,
    progress: Float
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Text(amountText, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            trackColor = MaterialTheme.colorScheme.surfaceContainer
        )
    }
}

@Composable
private fun TransactionRowCard(
    appointment: AppointmentEntity,
    currencySymbol: String,
    onEditPayment: () -> Unit,
    onSendReceipt: () -> Unit,
    modifier: Modifier = Modifier
) {
    val payStatus = PaymentStatus.fromName(appointment.paymentStatus)
    val method = PaymentMethod.fromName(appointment.paymentMethod)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    "${appointment.timeSlot} · ${appointment.petName} (${appointment.ownerName})",
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${appointment.serviceName} · ${method.label}" +
                        if (appointment.paymentReference.isNotBlank()) " · Ref: ${appointment.paymentReference}" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    PaymentBadge(status = payStatus)
                    Text(
                        "${DateFormatUtils.formatCurrency(appointment.amountPaid, currencySymbol)} / ${DateFormatUtils.formatCurrency(appointment.price, currencySymbol)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            IconButton(onClick = onEditPayment) {
                Icon(Icons.Rounded.Payments, contentDescription = "Editar pago", tint = MaterialTheme.colorScheme.tertiary)
            }
            IconButton(onClick = onSendReceipt) {
                Icon(Icons.Rounded.Chat, contentDescription = "Enviar recibo por WhatsApp", tint = WhatsAppGreen)
            }
        }
    }
}
