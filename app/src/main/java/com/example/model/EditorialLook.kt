package com.example.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class LookGroup(val label: String) {
    NATURAL("Natural & Clean"),
    FILM("Film & Nostalgic"),
    MOODY("Moody & Contrast"),
    INDOOR("Indoor & Café")
}

@Immutable
data class EditorialLook(
    val id: String,
    val name: String,
    val shortCode: String,
    val group: LookGroup,
    val description: String,
    val swatchPrimary: Color,
    val swatchSecondary: Color,
    // Lightweight, shareable color recipe parameters
    val contrast: Float = 1.0f,        // 0.85..1.35
    val saturation: Float = 1.0f,      // 0.0..1.3
    val warmth: Float = 0.0f,          // -0.25..0.25 (R up, B down)
    val tint: Float = 0.0f,            // -0.15..0.15 (G shift)
    val exposureOffset: Float = 0.0f,  // -25..25
    val fadeBlacks: Float = 0.0f,      // 0..28 (matte lifted shadows)
    val vignetteStrength: Float = 0.0f,// 0..0.55
    val defaultGrain: Float = 0.0f,    // 0..0.35
    val defaultHalation: Float = 0.0f, // 0..0.35
    val tintOverlayColor: Color = Color.Transparent
) {
    /**
     * Builds an Android 4x5 ColorMatrix array interpolated smoothly by [intensity] (0f..1f).
     * Preserves natural skin tones and executes zero-lag on GPU or Bitmap canvas.
     */
    fun buildColorMatrix(intensity: Float): FloatArray {
        val t = intensity.coerceIn(0f, 1f)
        val c = 1f + (contrast - 1f) * t
        val sat = 1f + (saturation - 1f) * t
        val warm = warmth * t
        val greenTint = tint * t
        val exp = exposureOffset * t
        val fade = fadeBlacks * t

        // Luminance weights (Rec.709)
        val invSat = 1f - sat
        val rLum = 0.2126f * invSat
        val gLum = 0.7152f * invSat
        val bLum = 0.0722f * invSat

        val rGain = (1f + warm * 0.45f) * c
        val gGain = (1f + greenTint * 0.35f + warm * 0.08f) * c
        val bGain = (1f - warm * 0.48f - greenTint * 0.12f) * c

        val baseOffset = 128f * (1f - c) + exp + fade

        return floatArrayOf(
            (rLum + sat) * rGain, gLum * rGain, bLum * rGain, 0f, baseOffset + warm * 14f,
            rLum * gGain, (gLum + sat) * gGain, bLum * gGain, 0f, baseOffset + greenTint * 10f,
            rLum * bGain, gLum * bGain, (bLum + sat) * bGain, 0f, baseOffset - warm * 12f,
            0f, 0f, 0f, 1f, 0f
        )
    }
}

object EditorialLookCatalog {
    const val NATURAL_COLOR = "natural_color"

    val looks: List<EditorialLook> = listOf(
        // Natural & Clean
        EditorialLook(
            id = NATURAL_COLOR,
            name = "Natural Color",
            shortCode = "NAT",
            group = LookGroup.NATURAL,
            description = "Gentle contrast and richer color with soft highlights",
            swatchPrimary = Color(0xFFE4CEA8),
            swatchSecondary = Color(0xFF587469),
            saturation = 1.08f
        ),
        EditorialLook(
            id = "true_neutral",
            name = "True Neutral",
            shortCode = "RAW",
            group = LookGroup.NATURAL,
            description = "Uncolored natural sensor baseline",
            swatchPrimary = Color(0xFFD8D6D1),
            swatchSecondary = Color(0xFF7D7B76),
            contrast = 1.0f,
            saturation = 1.0f
        ),
        EditorialLook(
            id = "soft_daylight",
            name = "Soft Daylight",
            shortCode = "DAY",
            group = LookGroup.NATURAL,
            description = "Airy open shadows with clean neutral skin",
            swatchPrimary = Color(0xFFEBE6DC),
            swatchSecondary = Color(0xFFB5C4C9),
            contrast = 0.96f,
            saturation = 0.95f,
            warmth = 0.06f,
            exposureOffset = 6f,
            fadeBlacks = 8f,
            tintOverlayColor = Color(0x10FFF6E5)
        ),
        EditorialLook(
            id = "crisp_editorial",
            name = "Crisp Editorial",
            shortCode = "EDT",
            group = LookGroup.NATURAL,
            description = "Magazine micro-contrast and clean whites",
            swatchPrimary = Color(0xFFF2F2F0),
            swatchSecondary = Color(0xFF3E4247),
            contrast = 1.14f,
            saturation = 0.92f,
            warmth = -0.02f,
            exposureOffset = 2f,
            vignetteStrength = 0.14f,
            tintOverlayColor = Color(0x0AE8EEF5)
        ),

        // Film & Nostalgic
        EditorialLook(
            id = "warm_kodak",
            name = "Warm Kodak Grain",
            shortCode = "K400",
            group = LookGroup.FILM,
            description = "Golden highlights, warm skin, classic 400 grain",
            swatchPrimary = Color(0xFFE5B874),
            swatchSecondary = Color(0xFF7A5635),
            contrast = 1.08f,
            saturation = 1.04f,
            warmth = 0.17f,
            tint = 0.03f,
            fadeBlacks = 10f,
            vignetteStrength = 0.18f,
            defaultGrain = 0.22f,
            defaultHalation = 0.16f,
            tintOverlayColor = Color(0x16FFB85C)
        ),
        EditorialLook(
            id = "muted_fuji",
            name = "Muted Fuji Green",
            shortCode = "F200",
            group = LookGroup.FILM,
            description = "Cool emerald shadows with restrained pastel color",
            swatchPrimary = Color(0xFF8AA899),
            swatchSecondary = Color(0xFF3A4F48),
            contrast = 1.05f,
            saturation = 0.88f,
            warmth = -0.06f,
            tint = 0.11f,
            fadeBlacks = 12f,
            vignetteStrength = 0.15f,
            defaultGrain = 0.18f,
            tintOverlayColor = Color(0x145E9980)
        ),
        EditorialLook(
            id = "vintage_90s_flash",
            name = "Vintage 90s Flash",
            shortCode = "90S",
            group = LookGroup.FILM,
            description = "Punchy point-and-shoot flash contrast & halation",
            swatchPrimary = Color(0xFFE2D3B8),
            swatchSecondary = Color(0xFF2B2523),
            contrast = 1.24f,
            saturation = 0.94f,
            warmth = 0.09f,
            tint = 0.04f,
            exposureOffset = 5f,
            fadeBlacks = 6f,
            vignetteStrength = 0.30f,
            defaultGrain = 0.28f,
            defaultHalation = 0.32f,
            tintOverlayColor = Color(0x14FFD9A8)
        ),
        EditorialLook(
            id = "faded_cinema",
            name = "Faded Cinema",
            shortCode = "CINE",
            group = LookGroup.FILM,
            description = "Teal-amber motion picture curve with matte blacks",
            swatchPrimary = Color(0xFF7B9DA6),
            swatchSecondary = Color(0xFFBF8D63),
            contrast = 1.06f,
            saturation = 0.86f,
            warmth = 0.04f,
            tint = 0.05f,
            fadeBlacks = 18f,
            vignetteStrength = 0.24f,
            defaultGrain = 0.18f,
            defaultHalation = 0.20f,
            tintOverlayColor = Color(0x14658C96)
        ),

        // Moody & High-Contrast
        EditorialLook(
            id = "urban_mono",
            name = "Urban Monochrome",
            shortCode = "B&W",
            group = LookGroup.MOODY,
            description = "Balanced silver-gelatin street monochrome",
            swatchPrimary = Color(0xFFD6D6D6),
            swatchSecondary = Color(0xFF222222),
            contrast = 1.22f,
            saturation = 0.0f,
            fadeBlacks = 6f,
            vignetteStrength = 0.22f,
            defaultGrain = 0.24f
        ),
        EditorialLook(
            id = "deep_noir",
            name = "Deep Noir",
            shortCode = "NOIR",
            group = LookGroup.MOODY,
            description = "Dramatic crushed blacks and sculpted highlights",
            swatchPrimary = Color(0xFFA0A0A0),
            swatchSecondary = Color(0xFF0E0E0E),
            contrast = 1.34f,
            saturation = 0.0f,
            exposureOffset = -8f,
            vignetteStrength = 0.38f,
            defaultGrain = 0.26f
        ),
        EditorialLook(
            id = "cool_blue_hour",
            name = "Cool Blue Hour",
            shortCode = "BLUE",
            group = LookGroup.MOODY,
            description = "Twilight slate blues with crisp silver skin highlights",
            swatchPrimary = Color(0xFF6B8BB8),
            swatchSecondary = Color(0xFF1F2C40),
            contrast = 1.12f,
            saturation = 0.90f,
            warmth = -0.19f,
            tint = -0.02f,
            exposureOffset = -4f,
            fadeBlacks = 8f,
            vignetteStrength = 0.22f,
            defaultHalation = 0.18f,
            tintOverlayColor = Color(0x1C4A76B8)
        ),
        EditorialLook(
            id = "golden_sunset",
            name = "Golden Sunset Glow",
            shortCode = "GOLD",
            group = LookGroup.MOODY,
            description = "Warm amber backlight bloom for magic-hour silhouettes",
            swatchPrimary = Color(0xFFF0A65B),
            swatchSecondary = Color(0xFF8C4426),
            contrast = 1.10f,
            saturation = 1.10f,
            warmth = 0.24f,
            tint = -0.02f,
            exposureOffset = 3f,
            fadeBlacks = 7f,
            vignetteStrength = 0.16f,
            defaultHalation = 0.28f,
            tintOverlayColor = Color(0x1CFF9436)
        ),

        // Indoor & Café
        EditorialLook(
            id = "warm_espresso",
            name = "Warm Espresso",
            shortCode = "ESPR",
            group = LookGroup.INDOOR,
            description = "Rich roasted browns and soft amber tungsten tones",
            swatchPrimary = Color(0xFF9C7250),
            swatchSecondary = Color(0xFF332319),
            contrast = 1.10f,
            saturation = 0.85f,
            warmth = 0.15f,
            tint = -0.03f,
            exposureOffset = -3f,
            fadeBlacks = 12f,
            vignetteStrength = 0.24f,
            defaultGrain = 0.15f,
            tintOverlayColor = Color(0x188C5A32)
        ),
        EditorialLook(
            id = "soft_window_matte",
            name = "Soft Window Matte",
            shortCode = "MATT",
            group = LookGroup.INDOOR,
            description = "Gentle low-contrast film matte for side window light",
            swatchPrimary = Color(0xFFD6CEC2),
            swatchSecondary = Color(0xFF706B64),
            contrast = 0.94f,
            saturation = 0.84f,
            warmth = 0.06f,
            tint = 0.02f,
            fadeBlacks = 20f,
            vignetteStrength = 0.12f,
            defaultGrain = 0.12f,
            tintOverlayColor = Color(0x12E6D7C3)
        ),
        EditorialLook(
            id = "silver_street",
            name = "Silver Street",
            shortCode = "SLVR",
            group = LookGroup.INDOOR,
            description = "Desaturated architectural concrete with cool highlights",
            swatchPrimary = Color(0xFFB4BAC2),
            swatchSecondary = Color(0xFF3B4047),
            contrast = 1.16f,
            saturation = 0.68f,
            warmth = -0.07f,
            fadeBlacks = 10f,
            vignetteStrength = 0.18f,
            defaultGrain = 0.14f,
            tintOverlayColor = Color(0x108B9BB0)
        )
    )

    fun byId(id: String): EditorialLook = looks.firstOrNull { it.id == id } ?: looks.first()
}
