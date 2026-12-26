package com.example.data

import com.example.util.DateFormatUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GroomingRepository(
    private val database: AppDatabase
) {
    private val clientDao = database.clientDao()
    private val serviceDao = database.serviceDao()
    private val appointmentDao = database.appointmentDao()
    private val settingsDao = database.settingsDao()

    val clients: Flow<List<ClientEntity>> = clientDao.observeAll()
    val services: Flow<List<ServiceEntity>> = serviceDao.observeAll()
    val appointments: Flow<List<AppointmentEntity>> = appointmentDao.observeAll()
    val settings: Flow<SalonSettingsEntity> = settingsDao.observe().map { it ?: SalonSettingsEntity() }

    suspend fun ensureSeeded() {
        AppDatabase.seedCatalogAndSettings(database)
    }

    suspend fun saveClient(client: ClientEntity): Long {
        return if (client.id == 0L) {
            clientDao.insert(client)
        } else {
            clientDao.update(client)
            client.id
        }
    }

    suspend fun deleteClient(client: ClientEntity) {
        clientDao.delete(client)
    }

    suspend fun saveService(service: ServiceEntity): Long {
        return if (service.id == 0L) {
            serviceDao.insert(service)
        } else {
            serviceDao.update(service)
            service.id
        }
    }

    suspend fun deleteService(service: ServiceEntity) {
        serviceDao.delete(service)
    }

    suspend fun saveAppointment(appointment: AppointmentEntity): Long {
        return if (appointment.id == 0L) {
            appointmentDao.insert(appointment)
        } else {
            appointmentDao.update(appointment)
            appointment.id
        }
    }

    suspend fun deleteAppointment(appointment: AppointmentEntity) {
        appointmentDao.delete(appointment)
    }

    suspend fun hasSlotConflict(dateKey: String, timeSlot: String): Boolean {
        return appointmentDao.countSlotConflicts(dateKey, timeSlot) > 0
    }

    suspend fun saveSettings(settings: SalonSettingsEntity) {
        settingsDao.upsert(settings.copy(id = 1))
    }

    /**
     * Explicit user-triggered sample data loader so the salon owner can preview
     * schedules, reports, and WhatsApp flows before entering real clients.
     */
    suspend fun loadSampleData() {
        ensureSeeded()
        if (clientDao.count() > 0 || appointmentDao.count() > 0) return

        val c1 = clientDao.insert(
            ClientEntity(
                ownerName = "Lucía Fernández",
                phone = "5491155551234",
                petName = "Toby",
                breed = "Golden Retriever",
                petSize = DogSize.GRANDE.name,
                notes = "Shampoo hipoalergénico, le encantan las galletas."
            )
        )
        val c2 = clientDao.insert(
            ClientEntity(
                ownerName = "Martín Gómez",
                phone = "5491155555678",
                petName = "Luna",
                breed = "Caniche Toy",
                petSize = DogSize.PEQUENO.name,
                notes = "Corte osito en la cara, sensible con el secador."
            )
        )
        val c3 = clientDao.insert(
            ClientEntity(
                ownerName = "Valentina Pérez",
                phone = "5491155559012",
                petName = "Rocky",
                breed = "Bulldog Francés",
                petSize = DogSize.MEDIANO.name,
                notes = "Limpieza especial en pliegues faciales."
            )
        )
        val c4 = clientDao.insert(
            ClientEntity(
                ownerName = "Sofía Morales",
                phone = "5491155553456",
                petName = "Milo",
                breed = "Shih Tzu",
                petSize = DogSize.PEQUENO.name,
                notes = "Traer moñito celeste al entregar."
            )
        )

        val today = DateFormatUtils.todayKey()
        val yesterday = DateFormatUtils.addDays(today, -1)
        val tomorrow = DateFormatUtils.addDays(today, 1)

        val samples = listOf(
            AppointmentEntity(
                clientId = c2,
                ownerName = "Martín Gómez",
                ownerPhone = "5491155555678",
                petName = "Luna",
                breed = "Caniche Toy",
                petSize = DogSize.PEQUENO.name,
                serviceId = 3,
                serviceName = "Spa + Corte Completo",
                dateKey = yesterday,
                timeSlot = "10:00",
                durationMinutes = 120,
                price = 28000.0,
                amountPaid = 28000.0,
                status = AppointmentStatus.COMPLETADO.name,
                paymentStatus = PaymentStatus.PAGADO.name,
                paymentMethod = PaymentMethod.TRANSFERENCIA.name,
                paymentReference = "TRF-9041",
                whatsappSent = true
            ),
            AppointmentEntity(
                clientId = c1,
                ownerName = "Lucía Fernández",
                ownerPhone = "5491155551234",
                petName = "Toby",
                breed = "Golden Retriever",
                petSize = DogSize.GRANDE.name,
                serviceId = 4,
                serviceName = "Deslanado & Hidratación",
                dateKey = today,
                timeSlot = "09:00",
                durationMinutes = 90,
                price = 37200.0,
                amountPaid = 37200.0,
                status = AppointmentStatus.COMPLETADO.name,
                paymentStatus = PaymentStatus.PAGADO.name,
                paymentMethod = PaymentMethod.TARJETA_LINK.name,
                paymentReference = "LINK-4821",
                reminderScheduled = true,
                whatsappSent = true
            ),
            AppointmentEntity(
                clientId = c3,
                ownerName = "Valentina Pérez",
                ownerPhone = "5491155559012",
                petName = "Rocky",
                breed = "Bulldog Francés",
                petSize = DogSize.MEDIANO.name,
                serviceId = 2,
                serviceName = "Baño + Higiénico",
                dateKey = today,
                timeSlot = "11:00",
                durationMinutes = 75,
                price = 25000.0,
                amountPaid = 10000.0,
                status = AppointmentStatus.EN_BANO.name,
                paymentStatus = PaymentStatus.SENA.name,
                paymentMethod = PaymentMethod.TRANSFERENCIA.name,
                paymentReference = "SENA-118",
                reminderScheduled = true,
                whatsappSent = true,
                bookedViaLink = true
            ),
            AppointmentEntity(
                clientId = c4,
                ownerName = "Sofía Morales",
                ownerPhone = "5491155553456",
                petName = "Milo",
                breed = "Shih Tzu",
                petSize = DogSize.PEQUENO.name,
                serviceId = 1,
                serviceName = "Baño Esencial",
                dateKey = today,
                timeSlot = "14:00",
                durationMinutes = 60,
                price = 15000.0,
                amountPaid = 0.0,
                status = AppointmentStatus.CONFIRMADO.name,
                paymentStatus = PaymentStatus.PENDIENTE.name,
                paymentMethod = PaymentMethod.EFECTIVO.name,
                reminderScheduled = true,
                whatsappSent = true
            ),
            AppointmentEntity(
                clientId = c2,
                ownerName = "Martín Gómez",
                ownerPhone = "5491155555678",
                petName = "Luna",
                breed = "Caniche Toy",
                petSize = DogSize.PEQUENO.name,
                serviceId = 5,
                serviceName = "Solo Uñas y Oídos",
                dateKey = tomorrow,
                timeSlot = "10:00",
                durationMinutes = 30,
                price = 7500.0,
                amountPaid = 0.0,
                status = AppointmentStatus.PENDIENTE.name,
                paymentStatus = PaymentStatus.PENDIENTE.name,
                paymentMethod = PaymentMethod.EFECTIVO.name,
                bookedViaLink = true
            )
        )
        samples.forEach { appointmentDao.insert(it) }
    }
}
