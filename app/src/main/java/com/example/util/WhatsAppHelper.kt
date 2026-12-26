package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.AppointmentEntity
import com.example.data.SalonSettingsEntity
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object WhatsAppHelper {

    fun cleanPhone(raw: String): String = raw.filter { it.isDigit() }

    fun buildBookingLink(
        settings: SalonSettingsEntity,
        clientName: String = "",
        petName: String = "",
        phone: String = ""
    ): String {
        val base = settings.bookingBaseUrl.trim().trimEnd('/').ifEmpty { "https://mrdoggrooming.app/reservar" }
        val params = buildList {
            if (clientName.isNotBlank()) add("cliente=${encodeParam(clientName.trim())}")
            if (petName.isNotBlank()) add("mascota=${encodeParam(petName.trim())}")
            val digits = cleanPhone(phone)
            if (digits.isNotBlank()) add("tel=$digits")
            add("horario=${settings.openHour}-${settings.closeHour}")
        }
        return if (params.isEmpty()) base else "$base?${params.joinToString("&")}"
    }

    fun buildInviteMessage(
        settings: SalonSettingsEntity,
        clientName: String = "",
        petName: String = "",
        phone: String = ""
    ): String {
        val link = buildBookingLink(settings, clientName, petName, phone)
        val template = settings.welcomeMessage.ifBlank {
            "Hola {cliente}, ya podés elegir el día y horario para el baño de {mascota} en {salon}. Reservá acá:"
        }
        val rendered = template
            .replace("{cliente}", clientName.ifBlank { "!" })
            .replace("{mascota}", petName.ifBlank { "tu mascota" })
            .replace("{salon}", settings.salonName)
        return "$rendered\n$link\n\n¡Te esperamos!"
    }

    fun buildReminderMessage(
        appointment: AppointmentEntity,
        settings: SalonSettingsEntity
    ): String {
        val dateText = DateFormatUtils.formatFullDate(appointment.dateKey)
        val priceText = DateFormatUtils.formatCurrency(appointment.price, settings.currencySymbol)
        val balance = (appointment.price - appointment.amountPaid).coerceAtLeast(0.0)
        val balanceLine = if (balance > 0 && settings.paymentLinkUrl.isNotBlank()) {
            "\n💳 Podés abonar o señar (${DateFormatUtils.formatCurrency(balance, settings.currencySymbol)}) aquí: ${settings.paymentLinkUrl}"
        } else if (balance > 0) {
            "\nSaldo pendiente: ${DateFormatUtils.formatCurrency(balance, settings.currencySymbol)}"
        } else {
            "\n✅ Turno pagado."
        }
        return "Hola ${appointment.ownerName} 👋 Te recordamos el turno de baño para *${appointment.petName}* en *${settings.salonName}*:\n" +
            "📅 $dateText\n" +
            "⏰ ${appointment.timeSlot} hs\n" +
            "🛁 ${appointment.serviceName} ($priceText)" +
            balanceLine +
            "\n\nRespondé *OK* para confirmar o avisanos si necesitás reprogramar."
    }

    fun buildReceiptMessage(
        appointment: AppointmentEntity,
        settings: SalonSettingsEntity
    ): String {
        val dateText = DateFormatUtils.formatFullDate(appointment.dateKey)
        val total = DateFormatUtils.formatCurrency(appointment.price, settings.currencySymbol)
        val paid = DateFormatUtils.formatCurrency(appointment.amountPaid, settings.currencySymbol)
        val refLine = if (appointment.paymentReference.isNotBlank()) "\nRef.: ${appointment.paymentReference}" else ""
        return "🧾 *Comprobante de pago — ${settings.salonName}*\n" +
            "Cliente: ${appointment.ownerName}\n" +
            "Mascota: ${appointment.petName} (${appointment.breed})\n" +
            "Servicio: ${appointment.serviceName}\n" +
            "Fecha: $dateText - ${appointment.timeSlot} hs\n" +
            "Total: $total\n" +
            "Pagado: $paid$refLine\n\n¡Gracias por confiar en nosotros! 🐾"
    }

    fun openWhatsApp(context: Context, phone: String, message: String): Boolean {
        val digits = cleanPhone(phone)
        val encoded = encodeParam(message)
        val url = if (digits.isNotBlank()) {
            "https://wa.me/$digits?text=$encoded"
        } else {
            "https://api.whatsapp.com/send?text=$encoded"
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrElse {
            sharePlainText(context, message, "Enviar por WhatsApp")
            false
        }
    }

    fun sharePlainText(context: Context, text: String, chooserTitle: String = "Compartir") {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(chooser) }
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        manager?.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun openExternalUrl(context: Context, url: String): Boolean {
        val safeUrl = url.trim().let {
            if (it.startsWith("http://") || it.startsWith("https://")) it else "https://$it"
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    private fun encodeParam(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8.toString()).replace("+", "%20")
}
