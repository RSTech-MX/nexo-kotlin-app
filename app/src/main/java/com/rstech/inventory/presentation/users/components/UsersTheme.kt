package com.rstech.inventory.presentation.users.components

import androidx.compose.ui.graphics.Color

internal val UsersGreen = Color(0xFF173D30)
internal val UsersDark = Color(0xFF10271F)
internal val UsersLime = Color(0xFFB7F25C)
internal val UsersBackground = Color(0xFFF4F7F5)
internal val UsersText = Color(0xFF17201C)
internal val UsersMuted = Color(0xFF748079)
internal val UsersBorder = Color(0xFFDCE5E0)
internal val UsersDanger = Color(0xFFB54736)

private val AvatarPalette = listOf(
    Color(0xFFDFF6E9),
    Color(0xFFE3EFFC),
    Color(0xFFFFF1C9),
    Color(0xFFF1E6F9),
    Color(0xFFE7F7C8),
)

internal fun userInitials(fullName: String): String {
    val parts = fullName.trim().split("\\s+".toRegex()).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "U"
        parts.size == 1 -> parts.first().take(2).uppercase()
        else -> "${parts.first().first()}${parts.last().first()}".uppercase()
    }
}

internal fun userAvatarColor(id: String): Color {
    val index = kotlin.math.abs(id.hashCode()) % AvatarPalette.size
    return AvatarPalette[index]
}