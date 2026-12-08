package ai.mirrorx.app

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ReportGold = Color(0xFFC9A978)
private val ReportCream = Color(0xFFF1EEE8)
private val ReportMuted = Color(0xFF9699A1)
private val ReportPanel = Color(0xFF17191E)
private val ReportLine = Color(0xFF34363C)

/**
 * Photo reference is selected locally. The report uses scan-derived proportions
 * plus user-selected care preferences; it does not diagnose skin or hair conditions.
 */
@Composable
fun PersonalStyleReport(faceShapeHint: FaceShapeHint, scanAvailable: Boolean) {
    val context = LocalContext.current
    var selectedPhoto by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var hairTexture by remember { mutableStateOf(HairTexture.UNKNOWN) }
    var skinType by remember { mutableStateOf("Not sure") }
    var reportVisible by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        selectedPhoto = uri?.let {
            runCatching { context.contentResolver.openInputStream(it)?.use(BitmapFactory::decodeStream) }.getOrNull()
        }
        reportVisible = false
    }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Text("PERSONAL STYLE REPORT", color = ReportGold, fontSize = 9.sp, letterSpacing = 2.sp)
        Text("Build your care & style edit.", color = ReportCream, fontSize = 23.sp)
        Text("Use a live scan and optional photo reference. Your image stays on this device and is not saved by Mirror X.", color = ReportMuted, fontSize = 11.sp, lineHeight = 16.sp)

        OutlinedButton(
            onClick = { photoPicker.launch("image/*") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(3.dp)
        ) { Text(if (selectedPhoto == null) "ADD PHOTO FROM GALLERY" else "CHANGE PHOTO", color = ReportGold, fontSize = 9.sp, letterSpacing = 1.sp) }

        selectedPhoto?.let { bitmap ->
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Selected private photo reference",
                modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp)
            )
            Text("PHOTO REFERENCE ADDED · STORED IN MEMORY ONLY", color = ReportMuted, fontSize = 8.sp, letterSpacing = 1.sp)
        }

        Text("HAIR TEXTURE", color = ReportGold, fontSize = 9.sp, letterSpacing = 1.5.sp)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            HairTexture.values().forEach { texture ->
                FilterChip(
                    selected = hairTexture == texture,
                    onClick = { hairTexture = texture; reportVisible = false },
                    label = { Text(texture.name.lowercase().replaceFirstChar { it.uppercase() }, fontSize = 9.sp) }
                )
            }
        }

        Text("SKIN TYPE (OPTIONAL)", color = ReportGold, fontSize = 9.sp, letterSpacing = 1.5.sp)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Not sure", "Dry", "Oily", "Combination", "Sensitive").forEach { type ->
                FilterChip(
                    selected = skinType == type,
                    onClick = { skinType = type; reportVisible = false },
                    label = { Text(type, fontSize = 9.sp) }
                )
            }
        }

        Button(
            onClick = { reportVisible = true },
            enabled = scanAvailable,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = ReportGold, contentColor = Color(0xFF0C0D10)),
            shape = RoundedCornerShape(3.dp)
        ) { Text("GENERATE MY REPORT", fontSize = 9.sp, letterSpacing = 1.2.sp) }

        if (!scanAvailable) {
            Text("Complete a live face scan to unlock scan-based hairstyle references. You can still add a photo and set your care preferences.", color = ReportMuted, fontSize = 10.sp)
        }

        if (reportVisible && scanAvailable) {
            val profile = StyleProfile(faceShapeHint = faceShapeHint, hairTexture = hairTexture)
            val hairSuggestions = StyleEngine.hairSuggestions(profile)
            ReportSection("01 / HAIR DIRECTION", "Your scan suggests an approximate proportion category: ${faceShapeHint.name.lowercase().replace('_', ' ')}. This is only a styling reference, not a judgement about appearance.")
            hairSuggestions.forEachIndexed { index, item ->
                ReportItem("STYLE 0${index + 1}  /  ${item.name}", item.reason + " " + item.care)
            }
            ReportSection("02 / HAIRCARE ROUTINE", hairCareAdvice(hairTexture))
            ReportSection("03 / SKINCARE STARTING POINT", skinCareAdvice(skinType))
            ReportSection("04 / PERSONAL STYLE NOTES", "Use these suggestions as optional ideas. Choose styles and routines that feel comfortable, fit your day-to-day life, and work with your own preferences.")
            Text("LIMITATIONS  /  This is an educational style guide, not a medical skin assessment. Camera lighting and image quality can affect scan estimates. For persistent irritation or skin concerns, ask a qualified healthcare professional.", color = ReportMuted, fontSize = 9.sp, lineHeight = 14.sp)
        }
    }
}

@Composable
private fun ReportSection(title: String, body: String) {
    Column(
        Modifier.fillMaxWidth().background(ReportPanel, RoundedCornerShape(4.dp)).padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, color = ReportGold, fontSize = 9.sp, letterSpacing = 1.4.sp)
        Text(body, color = ReportCream, fontSize = 11.sp, lineHeight = 17.sp)
    }
}

@Composable
private fun ReportItem(title: String, body: String) {
    Column(
        Modifier.fillMaxWidth().background(ReportPanel, RoundedCornerShape(4.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(title, color = ReportCream, fontSize = 13.sp)
        Text(body, color = ReportMuted, fontSize = 10.sp, lineHeight = 15.sp)
    }
}

private fun hairCareAdvice(texture: HairTexture): String = when (texture) {
    HairTexture.STRAIGHT -> "Use a gentle shampoo as needed, condition the lengths, and limit excessive heat. A lightweight leave-in product may help with manageability."
    HairTexture.WAVY -> "Condition regularly, detangle gently, and try a light leave-in conditioner or styling cream to support natural wave definition."
    HairTexture.CURLY -> "Prioritise conditioning, detangle when damp with slip, and use a leave-in conditioner or curl cream if it suits your hair."
    HairTexture.COILY -> "Use a moisturising conditioner, detangle gently in sections, and consider a leave-in product. Protective styles should remain comfortable and never feel tight."
    HairTexture.UNKNOWN -> "Start with a gentle shampoo and conditioner suited to your scalp and hair. Select texture-specific products only after identifying what your hair responds well to."
}

private fun skinCareAdvice(type: String): String = when (type) {
    "Dry" -> "A gentle cleanser, fragrance-free moisturiser, and broad-spectrum SPF 30+ sunscreen are a simple starting point. Apply moisturiser while skin is slightly damp."
    "Oily" -> "A gentle cleanser, lightweight non-comedogenic moisturiser, and broad-spectrum SPF 30+ sunscreen can form a simple routine. Avoid harsh scrubbing."
    "Combination" -> "Use a gentle cleanser, a comfortable lightweight moisturiser, and broad-spectrum SPF 30+ sunscreen. Adjust moisturiser amount by how different areas feel."
    "Sensitive" -> "Keep the routine simple: gentle fragrance-free cleanser, moisturiser, and broad-spectrum SPF 30+ sunscreen. Introduce new products one at a time and stop if irritation occurs."
    else -> "Begin with a gentle cleanser, moisturiser, and broad-spectrum SPF 30+ sunscreen. If unsure about skin type, keep the routine simple rather than buying many active products."
}
