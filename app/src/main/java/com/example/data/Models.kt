package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class DogSize(val label: String, val priceMultiplier: Double) {
    PEQUENO("Pequeño (< 8 kg)", 1.0),
    MEDIANO("Mediano (8-18 kg)", 1.25),
    GRANDE("Grande (18-32 kg)", 1.55),
    GIGANTE("Gigante (+32 kg)", 1.9);

    companion object {
        fun fromName(name: String): DogSize =
            entries.firstOrNull { it.name == name } ?: MEDIANO
    }
}

enum class AppointmentStatus(val label: String) {
    PENDIENTE("Pendiente"),
    CONFIRMADO("Confirmado"),
    EN_BANO("En baño"),
    LISTO("Listo"),
    COMPLETADO("Entregado"),
    CANCELADO("Cancelado");

    fun nextActionLabel(): String? = when (this) {
        PENDIENTE -> "Confirmar"
        CONFIRMADO -> "Iniciar baño"
        EN_BANO -> "Marcar listo"
        LISTO -> "Entregar"
        COMPLETADO, CANCELADO -> null
    }

    fun nextStatus(): AppointmentStatus? = when (this) {
        PENDIENTE -> CONFIRMADO
        CONFIRMADO -> EN_BANO
        EN_BANO -> LISTO
        LISTO -> COMPLETADO
        COMPLETADO, CANCELADO -> null
    }

    companion object {
        fun fromName(name: String): AppointmentStatus =
            entries.firstOrNull { it.name == name } ?: PENDIENTE
    }
}

enum class PaymentStatus(val label: String) {
    PENDIENTE("Sin pagar"),
    SENA("Seña pagada"),
    PAGADO("Pagado");

    companion object {
        fun fromName(name: String): PaymentStatus =
            entries.firstOrNull { it.name == name } ?: PENDIENTE
    }
}

enum class PaymentMethod(val label: String) {
    EFECTIVO("Efectivo"),
    TRANSFERENCIA("Transferencia"),
    TARJETA_LINK("Tarjeta / Link");

    companion object {
        fun fromName(name: String): PaymentMethod =
            entries.firstOrNull { it.name == name } ?: EFECTIVO
    }
}

@Entity(tableName = "clients")
data class ClientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerName: String,
    val phone: String,
    val petName: String,
    val breed: String,
    val petSize: String = DogSize.MEDIANO.name,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "services")
data class ServiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val basePrice: Double,
    val durationMinutes: Int,
    val iconKey: String = "bath"
)

@Entity(tableName = "appointments")
data class AppointmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clientId: Long,
    val ownerName: String,
    val ownerPhone: String,
    val petName: String,
    val breed: String,
    val petSize: String,
    val serviceId: Long,
    val serviceName: String,
    val dateKey: String, // ISO yyyy-MM-dd
    val timeSlot: String, // HH:mm
    val durationMinutes: Int,
    val price: Double,
    val amountPaid: Double = 0.0,
    val status: String = AppointmentStatus.PENDIENTE.name,
    val paymentStatus: String = PaymentStatus.PENDIENTE.name,
    val paymentMethod: String = PaymentMethod.EFECTIVO.name,
    val paymentReference: String = "",
    val reminderScheduled: Boolean = false,
    val whatsappSent: Boolean = false,
    val bookedViaLink: Boolean = false,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "salon_settings")
data class SalonSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val salonName: String = "GuauSpa Peluquería Canina",
    val whatsappNumber: String = "",
    val address: String = "",
    val bookingBaseUrl: String = "https://guauspa.app/reservar",
    val paymentLinkUrl: String = "",
    val currencySymbol: String = "$",
    val openHour: Int = 9,
    val closeHour: Int = 19,
    val slotIntervalMinutes: Int = 60,
    val workingDays: String = "2,3,4,5,6,7", // Calendar.DAY_OF_WEEK (Lun-Sab por defecto)
    val sizeSmallMultiplier: Double = 1.0,
    val sizeMediumMultiplier: Double = 1.25,
    val sizeLargeMultiplier: Double = 1.55,
    val sizeGiantMultiplier: Double = 1.9,
    val reminderMinutesBefore: Int = 60,
    val welcomeMessage: String = "Hola {cliente}, ya podés elegir el día y horario para el baño de {mascota} en {salon}. Reservá acá:"
)

fun SalonSettingsEntity.multiplierFor(size: DogSize): Double = when (size) {
    DogSize.PEQUENO -> sizeSmallMultiplier
    DogSize.MEDIANO -> sizeMediumMultiplier
    DogSize.GRANDE -> sizeLargeMultiplier
    DogSize.GIGANTE -> sizeGiantMultiplier
}

fun calculatePrice(basePrice: Double, size: DogSize): Double {
    val raw = basePrice * size.priceMultiplier
    return kotlin.math.round(raw * 100.0) / 100.0
}

fun calculatePrice(basePrice: Double, size: DogSize, settings: SalonSettingsEntity): Double {
    val raw = basePrice * settings.multiplierFor(size)
    return kotlin.math.round(raw * 100.0) / 100.0
}
