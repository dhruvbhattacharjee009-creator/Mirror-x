package ai.mirrorx.app

/**
 * Lightweight, deterministic styling logic. This is not a trained ML model.
 * Face-shape hints are approximate and are never used to score attractiveness.
 */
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
data class OutfitSuggestion(val name: String, val pieces: List<String>, val palette: List<String>, val occasion: String)

object StyleEngine {
    fun hairSuggestions(profile: StyleProfile): List<HairSuggestion> {
        val textureNote = when (profile.hairTexture) {
            HairTexture.STRAIGHT -> "Works with straight hair; ask your stylist to adapt the finish."
            HairTexture.WAVY -> "Can make use of natural movement and texture."
            HairTexture.CURLY, HairTexture.COILY -> "Ask for a curl-aware cut that preserves your natural pattern."
            HairTexture.UNKNOWN -> "Take your natural texture into account with your barber."
        }
        val picks = when (profile.faceShapeHint) {
            FaceShapeHint.OVAL_LIKE -> listOf("Textured crop", "Soft side part", "Medium layered flow")
            FaceShapeHint.ROUND_LIKE -> listOf("Textured quiff", "Side-swept layers", "Taper with natural volume")
            FaceShapeHint.SQUARE_LIKE -> listOf("Classic taper", "Messy fringe", "Layered medium cut")
            FaceShapeHint.HEART_LIKE -> listOf("Curtain fringe", "Layered crop", "Soft medium-length flow")
            FaceShapeHint.OBLONG_LIKE -> listOf("Textured fringe", "Layered side-swept cut", "Soft crop")
            FaceShapeHint.UNKNOWN -> listOf("Textured crop", "Classic taper", "Medium layered flow")
        }
        return picks.map { HairSuggestion(it, "A versatile option to explore; personal taste and hair texture matter most.", textureNote) }
    }

    fun outfitSuggestions(profile: StyleProfile): List<OutfitSuggestion> {
        val palette = profile.preferredColors.take(3).toList().ifEmpty { listOf("black", "cream", "navy") }
        val core = when (profile.preferredVibe) {
            StyleVibe.MINIMAL -> listOf(
                OutfitSuggestion("Quiet minimal", listOf("Clean overshirt", "Plain tee", "Straight-leg trousers", "Simple sneakers"), palette, "Everyday"),
                OutfitSuggestion("Monochrome layers", listOf("Tonal knit", "Relaxed trousers", "Low-profile shoes"), palette, "Casual")
            )
            StyleVibe.STREETWEAR -> listOf(
                OutfitSuggestion("Relaxed street", listOf("Graphic or plain tee", "Relaxed cargos", "Sneakers"), palette, "Casual"),
                OutfitSuggestion("Layered utility", listOf("Light jacket", "Loose-fit tee", "Straight denim"), palette, "Weekend")
            )
            StyleVibe.CLASSIC -> listOf(
                OutfitSuggestion("Modern classic", listOf("Oxford shirt", "Chinos", "Clean sneakers or loafers"), palette, "Smart casual"),
                OutfitSuggestion("Easy tailoring", listOf("Unstructured blazer", "Knit polo", "Tailored trousers"), palette, "Occasion")
            )
            StyleVibe.EXPERIMENTAL -> listOf(
                OutfitSuggestion("Creative layers", listOf("Textured outer layer", "Relaxed base", "Statement accessory"), palette, "Creative"),
                OutfitSuggestion("Contrast edit", listOf("Contrasting top", "Wide-leg trousers", "Distinctive shoes"), palette, "Weekend")
            )
            StyleVibe.VERSATILE -> listOf(
                OutfitSuggestion("Everyday elevated", listOf("Overshirt", "Plain tee", "Straight denim", "Sneakers"), palette, "Everyday"),
                OutfitSuggestion("Smart casual", listOf("Polo or shirt", "Chinos", "Minimal shoes"), palette, "Smart casual")
            )
        }
        return core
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
