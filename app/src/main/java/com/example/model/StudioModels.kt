package com.example.model

import android.graphics.Bitmap

enum class StudioStyle(
    val displayName: String,
    val promptDirective: String
) {
    REALISTIC_FASHION(
        displayName = "Realistic Fashion",
        promptDirective = "sophisticated editorial fashion photography, photorealistic fabric textures, natural studio skin detail, magazine lighting"
    ),
    GLAMOUR_FASHION(
        displayName = "Glamour Fashion",
        promptDirective = "elegant evening wear, red carpet style, professional makeup, refined couture styling, luminous rim light"
    ),
    ROMANTIC_COUPLE(
        displayName = "Romantic Couple",
        promptDirective = "tasteful romantic adult couple editorial portrait, warm cinema lighting, poised elegance, classic fine-art composition"
    ),
    PROFESSIONAL_PORTRAIT(
        displayName = "Professional Portrait",
        promptDirective = "executive studio portrait photography, crisp medium-format lens depth, balanced Rembrandt lighting, confident poise"
    ),
    BOLD_FASHION(
        displayName = "Bold Fashion",
        promptDirective = "high-fashion editorial look, dramatic purple and gold lighting, avant-garde outfit, sculptural silhouette"
    )
}

enum class HairstyleOption(val label: String) {
    NATURAL_STUDIO("Natural Studio"),
    SLEEK_UPDO("Sleek Updo"),
    SOFT_WAVES("Soft Waves"),
    EDITORIAL_BOB("Editorial Bob"),
    VOLUMINOUS_CURLS("Voluminous Curls"),
    MODERN_TAPER("Modern Taper")
}

enum class OutfitOption(val label: String) {
    EVENING_COUTURE("Evening Couture"),
    TAILORED_SUIT("Tailored Suit"),
    SILK_EDITORIAL("Silk Editorial"),
    AVANT_GARDE("Avant-Garde"),
    CLASSIC_MONOCHROME("Classic Monochrome")
}

enum class BackgroundOption(val label: String) {
    OBSIDIAN_STUDIO("Obsidian Studio"),
    VIOLET_NEON_LOFT("Violet Neon Loft"),
    GOLDEN_HOUR_ROOFTOP("Golden Hour Rooftop"),
    MARBLE_PENTHOUSE("Marble Penthouse"),
    VELVET_DRAPE("Velvet Drape")
}

enum class PoseOption(val label: String) {
    EDITORIAL_CONFIDENCE("Editorial Confidence"),
    CANDID_OVER_SHOULDER("Over-Shoulder Glance"),
    SEATED_ELEGANCE("Seated Elegance"),
    DYNAMIC_WALK("Runway Stride"),
    CLOSE_UP_PORTRAIT("Close-Up Portrait")
}

enum class StudioTab {
    GENERATE,
    EDIT,
    GALLERY
}

data class GeneratedPhotoResult(
    val id: String,
    val bitmap: Bitmap,
    val prompt: String,
    val styleName: String,
    val isSavedToGallery: Boolean = false
)
