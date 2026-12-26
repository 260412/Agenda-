package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppointmentEntity
import com.example.data.AppointmentStatus
import com.example.data.ClientEntity
import com.example.data.DogSize
import com.example.data.GroomingRepository
import com.example.data.PaymentMethod
import com.example.data.PaymentStatus
import com.example.data.SalonSettingsEntity
import com.example.data.ServiceEntity
import com.example.data.calculatePrice
import com.example.util.DateFormatUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val route: String, val label: String) {
    AGENDA("agenda", "Agenda"),
    CLIENTS("clients", "Clientes"),
    BOOKING("booking", "Reservas"),
    REPORTS("reports", "Reportes")
}

data class DailyReportSummary(
    val dateKey: String,
    val totalAppointments: Int,
    val completedCount: Int,
    val activeCount: Int,
    val cancelledCount: Int,
    val totalExpected: Double,
    val totalCollected: Double,
    val totalPending: Double,
    val averageTicket: Double,
    val methodBreakdown: Map<PaymentMethod, Double>,
    val serviceCounts: Map<String, Int>,
    val lastSevenDaysRevenue: List<Pair<String, Double>>
)

data class GuauSpaUiState(
    val currentTab: AppTab = AppTab.AGENDA,
    val selectedDateKey: String = DateFormatUtils.todayKey(),
    val statusFilter: AppointmentStatus? = null,
    val clientSearchQuery: String = "",
    val reportDateKey: String = DateFormatUtils.todayKey(),
    val clients: List<ClientEntity> = emptyList(),
    val services: List<ServiceEntity> = emptyList(),
    val appointments: List<AppointmentEntity> = emptyList(),
    val settings: SalonSettingsEntity = SalonSettingsEntity(),
    val messageFeedback: String? = null
) {
    val appointmentsForSelectedDate: List<AppointmentEntity>
        get() = appointments
            .filter { it.dateKey == selectedDateKey }
            .filter { statusFilter == null || AppointmentStatus.fromName(it.status) == statusFilter }
            .sortedBy { it.timeSlot }

    val availableSlotsForDate: (String) -> List<String>
        get() = { dateKey ->
            if (!DateFormatUtils.isWorkingDay(dateKey, settings.workingDays)) {
                emptyList()
            } else {
                val occupied = appointments
                    .filter { it.dateKey == dateKey && AppointmentStatus.fromName(it.status) != AppointmentStatus.CANCELADO }
                    .map { it.timeSlot }
                    .toSet()
                DateFormatUtils.generateTimeSlots(
                    settings.openHour,
                    settings.closeHour,
                    settings.slotIntervalMinutes
                ).filter { it !in occupied }
            }
        }

    val filteredClients: List<ClientEntity>
        get() {
            val q = clientSearchQuery.trim().lowercase()
            if (q.isEmpty()) return clients
            return clients.filter {
                it.ownerName.lowercase().contains(q) ||
                    it.petName.lowercase().contains(q) ||
                    it.breed.lowercase().contains(q) ||
                    it.phone.contains(q)
            }
        }

    fun buildReportSummary(targetDateKey: String): DailyReportSummary {
        val dayAppointments = appointments.filter { it.dateKey == targetDateKey }
        val nonCancelled = dayAppointments.filter {
            AppointmentStatus.fromName(it.status) != AppointmentStatus.CANCELADO
        }
        val completed = dayAppointments.count {
            AppointmentStatus.fromName(it.status) == AppointmentStatus.COMPLETADO
        }
        val cancelled = dayAppointments.count {
            AppointmentStatus.fromName(it.status) == AppointmentStatus.CANCELADO
        }
        val active = nonCancelled.size - completed
        val totalExpected = nonCancelled.sumOf { it.price }
        val totalCollected = nonCancelled.sumOf { it.amountPaid.coerceAtMost(it.price) }
        val totalPending = (totalExpected - totalCollected).coerceAtLeast(0.0)
        val avgTicket = if (nonCancelled.isNotEmpty()) totalExpected / nonCancelled.size else 0.0

        val methodBreakdown = PaymentMethod.entries.associateWith { method ->
            nonCancelled
                .filter { PaymentMethod.fromName(it.paymentMethod) == method && it.amountPaid > 0 }
                .sumOf { it.amountPaid.coerceAtMost(it.price) }
        }

        val serviceCounts = nonCancelled.groupingBy { it.serviceName }.eachCount()

        val lastSevenDays = (6 downTo 0).map { offset ->
            val dk = DateFormatUtils.addDays(targetDateKey, -offset)
            val rev = appointments
                .filter { it.dateKey == dk && AppointmentStatus.fromName(it.status) != AppointmentStatus.CANCELADO }
                .sumOf { it.amountPaid.coerceAtMost(it.price) }
            dk to rev
        }

        return DailyReportSummary(
            dateKey = targetDateKey,
            totalAppointments = dayAppointments.size,
            completedCount = completed,
            activeCount = active,
            cancelledCount = cancelled,
            totalExpected = totalExpected,
            totalCollected = totalCollected,
            totalPending = totalPending,
            averageTicket = avgTicket,
            methodBreakdown = methodBreakdown,
            serviceCounts = serviceCounts,
            lastSevenDaysRevenue = lastSevenDays
        )
    }

    fun formatShareableReport(targetDateKey: String): String {
        val summary = buildReportSummary(targetDateKey)
        val sym = settings.currencySymbol
        val dateText = DateFormatUtils.formatFullDate(targetDateKey)
        val methodLines = summary.methodBreakdown.entries
            .filter { it.value > 0 }
            .joinToString("\n") { (method, total) ->
                "• ${method.label}: ${DateFormatUtils.formatCurrency(total, sym)}"
            }.ifEmpty { "• Sin cobros registrados" }
        val serviceLines = summary.serviceCounts.entries
            .sortedByDescending { it.value }
            .joinToString("\n") { (service, count) -> "• $service: $count" }
            .ifEmpty { "• Sin turnos" }

        return "📊 *Reporte Diario — ${settings.salonName}*\n" +
            "📅 $dateText\n\n" +
            "Turnos totales: ${summary.totalAppointments} (${summary.completedCount} entregados, ${summary.activeCount} activos, ${summary.cancelledCount} cancelados)\n" +
            "💰 Cobrado: ${DateFormatUtils.formatCurrency(summary.totalCollected, sym)}\n" +
            "⏳ Pendiente: ${DateFormatUtils.formatCurrency(summary.totalPending, sym)}\n" +
            "🎯 Total esperado: ${DateFormatUtils.formatCurrency(summary.totalExpected, sym)}\n" +
            "Ticket promedio: ${DateFormatUtils.formatCurrency(summary.averageTicket, sym)}\n\n" +
            "*Por método de pago:*\n$methodLines\n\n" +
            "*Servicios:*\n$serviceLines"
    }
}

private data class LocalNavState(
    val tab: AppTab = AppTab.AGENDA,
    val selectedDateKey: String = DateFormatUtils.todayKey(),
    val statusFilter: AppointmentStatus? = null,
    val searchQuery: String = "",
    val reportDateKey: String = DateFormatUtils.todayKey(),
    val feedback: String? = null
)

class GuauSpaViewModel(
    private val repository: GroomingRepository
) : ViewModel() {

    private val navState = MutableStateFlow(LocalNavState())

    val uiState: StateFlow<GuauSpaUiState> = combine(
        navState,
        repository.clients,
        repository.services,
        repository.appointments,
        repository.settings
    ) { nav, clients, services, appointments, settings ->
        GuauSpaUiState(
            currentTab = nav.tab,
            selectedDateKey = nav.selectedDateKey,
            statusFilter = nav.statusFilter,
            clientSearchQuery = nav.searchQuery,
            reportDateKey = nav.reportDateKey,
            clients = clients,
            services = services,
            appointments = appointments,
            settings = settings,
            messageFeedback = nav.feedback
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GuauSpaUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectTab(tab: AppTab) {
        navState.value = navState.value.copy(tab = tab)
    }

    fun selectDate(dateKey: String) {
        navState.value = navState.value.copy(selectedDateKey = dateKey)
    }

    fun selectReportDate(dateKey: String) {
        navState.value = navState.value.copy(reportDateKey = dateKey)
    }

    fun setStatusFilter(status: AppointmentStatus?) {
        navState.value = navState.value.copy(statusFilter = status)
    }

    fun updateSearchQuery(query: String) {
        navState.value = navState.value.copy(searchQuery = query)
    }

    fun clearFeedback() {
        navState.value = navState.value.copy(feedback = null)
    }

    fun postFeedback(message: String) {
        navState.value = navState.value.copy(feedback = message)
    }

    fun saveClient(client: ClientEntity) {
        viewModelScope.launch {
            repository.saveClient(client)
            postFeedback(if (client.id == 0L) "Cliente ${client.ownerName} agregado" else "Cliente actualizado")
        }
    }

    fun deleteClient(client: ClientEntity) {
        viewModelScope.launch {
            repository.deleteClient(client)
            postFeedback("Cliente eliminado")
        }
    }

    fun saveAppointment(appointment: AppointmentEntity, onSaved: (AppointmentEntity) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.saveAppointment(appointment)
            val persisted = appointment.copy(id = id)
            postFeedback(if (appointment.id == 0L) "Turno agendado para ${appointment.petName}" else "Turno actualizado")
            onSaved(persisted)
        }
    }

    fun createBookingFromPortal(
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
    ) {
        viewModelScope.launch {
            if (repository.hasSlotConflict(dateKey, timeSlot)) {
                postFeedback("Ese horario ya está ocupado. Elegí otro.")
                return@launch
            }
            val existingClient = uiState.value.clients.firstOrNull {
                it.phone.filter(Char::isDigit).isNotEmpty() &&
                    it.phone.filter(Char::isDigit) == ownerPhone.filter(Char::isDigit) &&
                    it.petName.equals(petName.trim(), ignoreCase = true)
            }
            val clientId = existingClient?.id ?: repository.saveClient(
                ClientEntity(
                    ownerName = ownerName.trim(),
                    phone = ownerPhone.trim(),
                    petName = petName.trim(),
                    breed = breed.trim().ifEmpty { "Mestizo" },
                    petSize = size.name,
                    notes = notes.trim()
                )
            )
            val appointment = AppointmentEntity(
                clientId = clientId,
                ownerName = ownerName.trim(),
                ownerPhone = ownerPhone.trim(),
                petName = petName.trim(),
                breed = breed.trim().ifEmpty { "Mestizo" },
                petSize = size.name,
                serviceId = service.id,
                serviceName = service.name,
                dateKey = dateKey,
                timeSlot = timeSlot,
                durationMinutes = service.durationMinutes,
                price = calculatePrice(service.basePrice, size, uiState.value.settings),
                status = AppointmentStatus.CONFIRMADO.name,
                bookedViaLink = true,
                notes = notes.trim()
            )
            val id = repository.saveAppointment(appointment)
            navState.value = navState.value.copy(
                selectedDateKey = dateKey,
                feedback = "¡Reserva confirmada para $petName el ${DateFormatUtils.formatDayLabel(dateKey)} a las $timeSlot hs!"
            )
            onSaved(appointment.copy(id = id))
        }
    }

    fun updateAppointmentStatus(appointment: AppointmentEntity, newStatus: AppointmentStatus) {
        viewModelScope.launch {
            repository.saveAppointment(appointment.copy(status = newStatus.name))
            postFeedback("${appointment.petName}: ${newStatus.label}")
        }
    }

    fun recordPayment(
        appointment: AppointmentEntity,
        amountPaid: Double,
        method: PaymentMethod,
        reference: String
    ) {
        viewModelScope.launch {
            val safeAmount = amountPaid.coerceIn(0.0, appointment.price)
            val newPayStatus = when {
                safeAmount <= 0.0 -> PaymentStatus.PENDIENTE
                safeAmount >= appointment.price - 0.01 -> PaymentStatus.PAGADO
                else -> PaymentStatus.SENA
            }
            repository.saveAppointment(
                appointment.copy(
                    amountPaid = safeAmount,
                    paymentMethod = method.name,
                    paymentStatus = newPayStatus.name,
                    paymentReference = reference.trim()
                )
            )
            postFeedback("Pago registrado (${newPayStatus.label})")
        }
    }

    fun markReminderScheduled(appointment: AppointmentEntity, scheduled: Boolean) {
        viewModelScope.launch {
            repository.saveAppointment(appointment.copy(reminderScheduled = scheduled))
        }
    }

    fun markWhatsappSent(appointment: AppointmentEntity) {
        viewModelScope.launch {
            repository.saveAppointment(appointment.copy(whatsappSent = true))
        }
    }

    fun deleteAppointment(appointment: AppointmentEntity) {
        viewModelScope.launch {
            repository.deleteAppointment(appointment)
            postFeedback("Turno eliminado")
        }
    }

    fun saveSettings(settings: SalonSettingsEntity) {
        viewModelScope.launch {
            repository.saveSettings(settings)
            postFeedback("Configuración y horarios guardados")
        }
    }

    fun saveService(service: ServiceEntity) {
        viewModelScope.launch {
            repository.saveService(service)
            postFeedback(if (service.id == 0L) "Servicio \"${service.name}\" creado" else "Precio de \"${service.name}\" actualizado")
        }
    }

    fun deleteService(service: ServiceEntity) {
        viewModelScope.launch {
            if (uiState.value.services.size <= 1) {
                postFeedback("Debe quedar al menos un servicio activo")
                return@launch
            }
            repository.deleteService(service)
            postFeedback("Servicio eliminado")
        }
    }

    fun loadSampleData() {
        viewModelScope.launch {
            repository.loadSampleData()
            postFeedback("Datos de prueba cargados")
        }
    }
}

class GuauSpaViewModelFactory(
    private val repository: GroomingRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GuauSpaViewModel::class.java)) {
            return GuauSpaViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
