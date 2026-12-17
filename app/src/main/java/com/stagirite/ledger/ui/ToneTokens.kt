package com.stagirite.ledger.ui

// The builders for Tone's colours live in a file of their own, with no state, on purpose: when
// they sat in Theme.kt, building Tone loaded Theme.kt, whose top-level values read Tone back
// before it was ready, and the Play build crashed on start (3.16).

/** White mode: a pure white page, black ink and neutral greys; [brand] and [tint] carry the accent. */
internal fun white(brand: Long, tint: Long) = Tokens(
    page = 0xFFFFFFFF, card = 0xFFF7F7F7, tint = tint, ink = 0xFF111111, muted = 0xFF6E6E6E,
    line = 0xFFD0D0D0, hairline = 0xFFEAEAEA, raised = 0xFFF0F0F0, high = 0xFFF3F3F3,
    lowest = 0xFFFFFFFF, brand = brand, onBrand = 0xFFFFFFFF, off = 0xFFEBEBEB,
    outline = 0xFF8E8E8E,
)

/** Black mode: a true-black page and an off-white ink that doesn't glare (docs/family-look.md). */
internal fun black(brand: Long, tint: Long) = Tokens(
    page = 0xFF000000, card = 0xFF0E0E0E, tint = tint, ink = 0xFFEDEDED, muted = 0xFF8E8E8E,
    line = 0xFF363636, hairline = 0xFF1C1C1C, raised = 0xFF171717, high = 0xFF121212,
    lowest = 0xFF000000, brand = brand, onBrand = 0xFF000000, off = 0xFF1E1E1E,
    outline = 0xFF636363,
)
