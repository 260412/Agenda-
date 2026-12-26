package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppointmentStatus
import com.example.data.PaymentStatus
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.ErrorRoseContainer
import com.example.ui.theme.InBathBlue
import com.example.ui.theme.InBathBlueContainer
import com.example.ui.theme.PaidEmerald
import com.example.ui.theme.PaidEmeraldContainer
import com.example.ui.theme.ReadyPurple
import com.example.ui.theme.ReadyPurpleContainer
import com.example.ui.theme.SpaApricotContainer
import com.example.ui.theme.SpaApricotOnContainer
import com.example.ui.theme.SpaHoneyContainer
import com.example.ui.theme.SpaHoneyOnContainer
import com.example.ui.theme.SpaTealContainer
import com.example.ui.theme.SpaTealOnContainer

@Composable
fun StatusBadge(status: AppointmentStatus, modifier: Modifier = Modifier) {
    val (bg, fg, icon) = when (status) {
        AppointmentStatus.PENDIENTE -> Triple(SpaHoneyContainer, SpaHoneyOnContainer, Icons.Rounded.Schedule)
        AppointmentStatus.CONFIRMADO -> Triple(SpaTealContainer, SpaTealOnContainer, Icons.Rounded.CheckCircle)
        AppointmentStatus.EN_BANO -> Triple(InBathBlueContainer, InBathBlue, Icons.Rounded.WaterDrop)
        AppointmentStatus.LISTO -> Triple(ReadyPurpleContainer, ReadyPurple, Icons.Rounded.Pets)
        AppointmentStatus.COMPLETADO -> Triple(PaidEmeraldContainer, PaidEmerald, Icons.Rounded.CheckCircle)
        AppointmentStatus.CANCELADO -> Triple(ErrorRoseContainer, ErrorRose, Icons.Rounded.Schedule)
    }
    CompactPill(label = status.label, containerColor = bg, contentColor = fg, icon = icon, modifier = modifier)
}

@Composable
fun PaymentBadge(status: PaymentStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        PaymentStatus.PAGADO -> PaidEmeraldContainer to PaidEmerald
        PaymentStatus.SENA -> SpaHoneyContainer to SpaHoneyOnContainer
        PaymentStatus.PENDIENTE -> SpaApricotContainer to SpaApricotOnContainer
    }
    CompactPill(label = status.label, containerColor = bg, contentColor = fg, icon = Icons.Rounded.Payments, modifier = modifier)
}

@Composable
fun CompactPill(
    label: String,
    containerColor: Color,
    contentColor: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun PetAvatar(
    petName: String,
    accentColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    sizeDp: Int = 48
) {
    val initial = petName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(accentColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = contentColor
        )
    }
}

@Composable
fun LocalModeBanner(modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Modo local activo (sin nube): tus turnos y clientes se guardan en este dispositivo. Activa Firebase cuando quieras sincronizar Android y PC en tiempo real.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
