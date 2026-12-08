package ai.mirrorx.app

/** Lightweight deterministic styling logic, not a trained ML model. Face hints are approximate and never score attractiveness. */
data class StyleProfile(
    val faceShapeHint: FaceShapeHint = FaceShapeHint.UNKNOWN,
    val hairTexture: HairTexture = HairTexture.UNKNOWN,
    val hairLength: HairLength = HairLength.MEDIUM,
    val preferredVibe: StyleVibe = StyleVibe.VERSATILE,
    val preferredColors: Set<String> = setOf("black", "cream", "navy")
)
enum class FaceShapeHint { OVAL_LIKE, ROUND_LIKE, SQUARE_LIKE, HEART_LIKE, OBLONG_LIKE, UNKNOWN }
enum class HairTexture { STRAIGHT, WAVY, CURLY, COILY, UNKNOWN }
enum class HairLength { SHORT, MEDIUM, LONG }
enum class StyleVibe { MINIMAL, STREETWEAR, CLASSIC, EXPERIMENTAL, VERSATILE }

data class HairSuggestion(val name: String, val reason: String, val care: String)
data class OutfitSuggestion(val name: String, val pieces: List<String>, val palette: List<String>, val occasion: String, val reason: String)

object StyleEngine {
    fun hairSuggestions(profile: StyleProfile): List<HairSuggestion> {
        val textureNote = when (profile.hairTexture) {
            HairTexture.STRAIGHT -> "For straight hair, ask your stylist to adapt the weight and finish to your routine."
            HairTexture.WAVY -> "For wavy hair, keep enough length to work with natural movement."
            HairTexture.CURLY -> "For curly hair, discuss curl-aware shaping that respects shrinkage."
            HairTexture.COILY -> "For coily hair, discuss a shape that preserves your natural pattern and moisture routine."
            HairTexture.UNKNOWN -> "Texture is not set; use this as a reference and discuss your natural pattern with your stylist."
        }
        val lengthNote = when (profile.hairLength) {
            HairLength.SHORT -> " Selected length: short."
            HairLength.MEDIUM -> " Selected length: medium."
            HairLength.LONG -> " Selected length: long."
        }
        val picks = when (profile.faceShapeHint) {
            FaceShapeHint.OVAL_LIKE -> listOf("Textured crop", "Soft side part", "Medium layered flow")
            FaceShapeHint.ROUND_LIKE -> listOf("Textured quiff", "Side-swept layers", "Taper with natural volume")
            FaceShapeHint.SQUARE_LIKE -> listOf("Classic taper", "Messy fringe", "Layered medium cut")
            FaceShapeHint.HEART_LIKE -> listOf("Curtain fringe", "Layered crop", "Soft medium-length flow")
            FaceShapeHint.OBLONG_LIKE -> listOf("Textured fringe", "Layered side-swept cut", "Soft crop")
            FaceShapeHint.UNKNOWN -> listOf("Textured crop", "Classic taper", "Medium layered flow")
        }
        val shapeReason = when (profile.faceShapeHint) {
            FaceShapeHint.UNKNOWN -> "Face proportions are not set, so these are broad reference options."
            else -> "This is one option to explore for the approximate ${profile.faceShapeHint.name.lowercase().replace('_', ' ')} proportion hint."
        }
        return picks.map { HairSuggestion(it, shapeReason, textureNote + lengthNote) }
    }

    fun outfitSuggestions(profile: StyleProfile): List<OutfitSuggestion> {
        val palette = profile.preferredColors.take(3).toList().ifEmpty { listOf("black", "cream", "navy") }
        val direction = when (profile.preferredVibe) {
            StyleVibe.MINIMAL -> "Clean silhouettes and limited layers reflect your minimal direction."
            StyleVibe.STREETWEAR -> "Relaxed proportions and casual layers reflect your streetwear direction."
            StyleVibe.CLASSIC -> "Structured separates and restrained details reflect your classic direction."
            StyleVibe.EXPERIMENTAL -> "Layering and contrast leave room for an experimental direction."
            StyleVibe.VERSATILE -> "Adaptable separates make this a flexible everyday starting point."
        }
        val reason = direction + " The palette uses your selected colours: ${palette.joinToString(", ")}."
        return when (profile.preferredVibe) {
            StyleVibe.MINIMAL -> listOf(
                OutfitSuggestion("Quiet minimal", listOf("Clean overshirt", "Plain tee", "Straight-leg trousers", "Simple sneakers"), palette, "Everyday", reason),
                OutfitSuggestion("Monochrome layers", listOf("Tonal knit", "Relaxed trousers", "Low-profile shoes"), palette, "Casual", reason)
            )
            StyleVibe.STREETWEAR -> listOf(
                OutfitSuggestion("Relaxed street", listOf("Graphic or plain tee", "Relaxed cargos", "Sneakers"), palette, "Casual", reason),
                OutfitSuggestion("Layered utility", listOf("Light jacket", "Loose-fit tee", "Straight denim"), palette, "Weekend", reason)
            )
            StyleVibe.CLASSIC -> listOf(
                OutfitSuggestion("Modern classic", listOf("Oxford shirt", "Chinos", "Clean sneakers or loafers"), palette, "Smart casual", reason),
                OutfitSuggestion("Easy tailoring", listOf("Unstructured blazer", "Knit polo", "Tailored trousers"), palette, "Occasion", reason)
            )
            StyleVibe.EXPERIMENTAL -> listOf(
                OutfitSuggestion("Creative layers", listOf("Textured outer layer", "Relaxed base", "Statement accessory"), palette, "Creative", reason),
                OutfitSuggestion("Contrast edit", listOf("Contrasting top", "Wide-leg trousers", "Distinctive shoes"), palette, "Weekend", reason)
            )
            StyleVibe.VERSATILE -> listOf(
                OutfitSuggestion("Everyday elevated", listOf("Overshirt", "Plain tee", "Straight denim", "Sneakers"), palette, "Everyday", reason),
                OutfitSuggestion("Smart casual", listOf("Polo or shirt", "Chinos", "Minimal shoes"), palette, "Smart casual", reason)
            )
        }
    }

    fun faceShapeHint(faceWidth: Float, faceHeight: Float, jawWidth: Float, foreheadWidth: Float): FaceShapeHint {
        if (faceWidth <= 0f || faceHeight <= 0f || jawWidth <= 0f || foreheadWidth <= 0f) return FaceShapeHint.UNKNOWN
        val ratio = faceHeight / faceWidth
        val jawRatio = jawWidth / faceWidth
        val foreheadRatio = foreheadWidth / faceWidth
        return when {
            ratio > 1.55f -> FaceShapeHint.OBLONG_LIKE
            ratio < 1.12f && jawRatio > .78f -> FaceShapeHint.ROUND_LIKE
            jawRatio > .82f && foreheadRatio > .78f -> FaceShapeHint.SQUARE_LIKE
            foreheadRatio > jawRatio + .12f -> FaceShapeHint.HEART_LIKE
            ratio in 1.20f..1.55f -> FaceShapeHint.OVAL_LIKE
            else -> FaceShapeHint.UNKNOWN
        }
    }
}
