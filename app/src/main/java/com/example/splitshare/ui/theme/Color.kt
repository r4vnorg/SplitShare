package com.example.splitshare.ui.theme

import androidx.compose.ui.graphics.Color

// Brand: a calm teal for trust/money, with a warm amber accent for "attention" states.
val Teal10 = Color(0xFF00201B)
val Teal20 = Color(0xFF003730)
val Teal30 = Color(0xFF005046)
val Teal40 = Color(0xFF0B6B5E)
val Teal80 = Color(0xFF7FD8C6)
val Teal90 = Color(0xFFB9F2E4)

val Slate10 = Color(0xFF151D1B)
val Slate20 = Color(0xFF2A3230)
val Slate30 = Color(0xFF3F4946)
val Slate40 = Color(0xFF4B635E)
val Slate80 = Color(0xFFB1CCC5)
val Slate90 = Color(0xFFCDE8E1)

val Amber40 = Color(0xFF8A5100)
val Amber80 = Color(0xFFFFB95C)
val Amber90 = Color(0xFFFFDDB8)

val Surface99 = Color(0xFFF7FAF8)
val Surface10 = Color(0xFF0F1513)
val SurfaceVariantLight = Color(0xFFDAE5E0)
val SurfaceVariantDark = Color(0xFF3F4946)
val OutlineLight = Color(0xFF6F7975)
val OutlineDark = Color(0xFF89938F)

/** Semantic colors for the sync status (reliability feedback). */
data class SyncColors(
    val synced: Color,
    val syncedContainer: Color,
    val pending: Color,
    val pendingContainer: Color,
    val failed: Color,
    val failedContainer: Color,
)

val LightSyncColors = SyncColors(
    synced = Color(0xFF1B6B3A),
    syncedContainer = Color(0xFFD3F2DC),
    pending = Amber40,
    pendingContainer = Amber90,
    failed = Color(0xFFB3261E),
    failedContainer = Color(0xFFF9DEDC),
)

val DarkSyncColors = SyncColors(
    synced = Color(0xFF8ED9A5),
    syncedContainer = Color(0xFF0F3B21),
    pending = Amber80,
    pendingContainer = Color(0xFF4A2B00),
    failed = Color(0xFFF2B8B5),
    failedContainer = Color(0xFF601410),
)

/** Money colors: positive = owed to you, negative = you owe. */
val PositiveLight = Color(0xFF1B6B3A)
val PositiveDark = Color(0xFF8ED9A5)
val NegativeLight = Color(0xFFB3261E)
val NegativeDark = Color(0xFFF2B8B5)
