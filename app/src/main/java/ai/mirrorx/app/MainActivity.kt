package ai.mirrorx.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF101014)
private val Panel = Color(0xFF1B1A20)
private val Gold = Color(0xFFD8BC88)
private val Muted = Color(0xFFAAA5AD)
private val Cream = Color(0xFFF4EEE4)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MirrorApp() }
    }
}

@Composable
private fun MirrorApp() {
    var tab by remember { mutableStateOf("Home") }
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Ink, surface = Panel, primary = Gold,
            onPrimary = Ink, onBackground = Cream, onSurface = Cream
        )
    ) {
        Scaffold(
            containerColor = Ink,
            bottomBar = {
                NavigationBar(containerColor = Panel, contentColor = Gold) {
                    listOf("Home", "Mirror", "Hair", "Style", "Profile").forEach { item ->
                        val icon = when(item) {
                            "Home" -> Icons.Rounded.Home
                            "Mirror" -> Icons.Rounded.CameraAlt
                            "Hair" -> Icons.Rounded.ContentCut
                            "Style" -> Icons.Rounded.Checkroom
                            else -> Icons.Rounded.Person
                        }
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = { tab = item },
                            icon = { Icon(icon, contentDescription = item) },
                            label = { Text(item, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Gold,
                                selectedTextColor = Gold,
                                indicatorColor = Gold.copy(alpha = .14f),
                                unselectedIconColor = Muted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            AnimatedContent(
                targetState = tab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier.padding(padding),
                label = "mirror-tab"
            ) { page ->
                when(page) {
                    "Mirror" -> MirrorScreen()
                    "Hair" -> HairStudioScreen()
                    "Style" -> StyleStudioScreen()
                    "Profile" -> FeatureScreen("Your style profile", "Your preferences stay in your control.", Icons.Rounded.Person)
                    else -> HomeScreen(onMirror = { tab = "Mirror" }, onHair = { tab = "Hair" }, onStyle = { tab = "Style" })
                }
            }
        }
    }
}

@Composable
private fun PageHeader(kicker: String, title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(kicker.uppercase(), color = Gold, fontSize = 10.sp, letterSpacing = 2.4.sp, fontWeight = FontWeight.SemiBold)
        Text(title, color = Cream, fontSize = 30.sp, lineHeight = 35.sp, fontWeight = FontWeight.Light)
        Text(subtitle, color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun HomeScreen(onMirror: () -> Unit, onHair: () -> Unit, onStyle: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF242027), Ink))).padding(horizontal = 22.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("M I R R O R   A I", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("THE ART OF YOUR STYLE", color = Muted, fontSize = 9.sp, letterSpacing = 2.sp)
            }
            Surface(shape = CircleShape, color = Panel) { Icon(Icons.Rounded.AutoAwesome, null, tint = Gold, modifier = Modifier.padding(12.dp)) }
        }
        PageHeader("Your personal style companion", "A more intentional\nyou.", "Explore looks that feel like you.")
        Surface(shape = RoundedCornerShape(26.dp), color = Panel, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Text("THE LIVE EXPERIENCE", color = Gold, fontSize = 10.sp, letterSpacing = 2.sp)
                Box(Modifier.fillMaxWidth().height(168.dp).background(Brush.linearGradient(listOf(Color(0xFF403744), Color(0xFF201E25))), RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Face, null, tint = Gold, modifier = Modifier.size(52.dp))
                        Text("Your AI mirror awaits", color = Cream, fontSize = 16.sp)
                        Text("Camera starts only when you choose", color = Muted, fontSize = 11.sp)
                    }
                }
                Button(onClick = onMirror, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Gold), shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Rounded.CameraAlt, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Open live mirror")
                }
            }
        }
        Text("EXPLORE YOUR EDIT", color = Gold, fontSize = 10.sp, letterSpacing = 2.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickCard("Hair studio", "Find your next cut", Icons.Rounded.ContentCut, Modifier.weight(1f), onHair)
            QuickCard("Outfit studio", "Build a look", Icons.Rounded.Checkroom, Modifier.weight(1f), onStyle)
        }
        Spacer(Modifier.weight(1f))
        Text("Your face is yours. Your data stays yours.", color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun QuickCard(title: String, sub: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = modifier.height(112.dp), color = Panel, shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(icon, null, tint = Gold)
            Column {
                Text(title, color = Cream, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                Text(sub, color = Muted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun MirrorScreen() {
    Column(Modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PageHeader("Live mirror", "Meet your reflection.", "Camera access is requested only when you start.")
        Box(Modifier.fillMaxWidth().weight(1f).background(Panel, RoundedCornerShape(26.dp)), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Rounded.CameraAlt, null, tint = Gold, modifier = Modifier.size(48.dp))
                Text("Camera preview foundation", color = Cream)
                Text("Live face tracking is the next integration step.", color = Muted, fontSize = 11.sp)
            }
        }
        Text("Facial landmarks will be processed on-device. No face image is uploaded by default.", color = Muted, fontSize = 11.sp)
    }
}


@Composable
private fun HairStudioScreen() {
    var texture by remember { mutableStateOf(HairTexture.UNKNOWN) }
    val profile = StyleProfile(hairTexture = texture)
    val suggestions = StyleEngine.hairSuggestions(profile)
    Column(
        Modifier.fillMaxSize().background(Ink).padding(horizontal = 22.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PageHeader("MIRROR AI / HAIR STUDIO", "Explore your next cut.", "Ideas to discuss with your barber or stylist.")
        Text("YOUR HAIR TEXTURE", color = Gold, fontSize = 10.sp, letterSpacing = 1.8.sp)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HairTexture.values().forEach { item ->
                FilterChip(
                    selected = texture == item,
                    onClick = { texture = item },
                    label = { Text(item.name.lowercase().replaceFirstChar { it.uppercase() }) }
                )
            }
        }
        suggestions.forEachIndexed { index, suggestion ->
            Surface(color = Panel, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("0${index + 1}  /  HAIR EDIT", color = Gold, fontSize = 9.sp, letterSpacing = 1.5.sp)
                    Text(suggestion.name, color = Cream, fontSize = 19.sp, fontWeight = FontWeight.Medium)
                    Text(suggestion.reason, color = Muted, fontSize = 12.sp)
                    Text(suggestion.care, color = Cream.copy(alpha = .78f), fontSize = 11.sp)
                }
            }
        }
        Text("These are creative options, not ratings. Your comfort and personal taste come first.", color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun StyleStudioScreen() {
    var vibe by remember { mutableStateOf(StyleVibe.VERSATILE) }
    val suggestions = StyleEngine.outfitSuggestions(StyleProfile(preferredVibe = vibe))
    Column(
        Modifier.fillMaxSize().background(Ink).padding(horizontal = 22.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        PageHeader("MIRROR AI / STYLE STUDIO", "Build your own edit.", "Outfit ideas shaped by the style direction you choose.")
        Text("CHOOSE A VIBE", color = Gold, fontSize = 10.sp, letterSpacing = 1.8.sp)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StyleVibe.values().forEach { item ->
                FilterChip(
                    selected = vibe == item,
                    onClick = { vibe = item },
                    label = { Text(item.name.lowercase().replaceFirstChar { it.uppercase() }) }
                )
            }
        }
        suggestions.forEachIndexed { index, outfit ->
            Surface(color = Panel, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("LOOK 0${index + 1}  /  ${outfit.occasion.uppercase()}", color = Gold, fontSize = 9.sp, letterSpacing = 1.5.sp)
                    Text(outfit.name, color = Cream, fontSize = 19.sp, fontWeight = FontWeight.Medium)
                    outfit.pieces.forEach { piece ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Check, null, tint = Gold, modifier = Modifier.size(15.dp))
                            Text(piece, color = Cream, fontSize = 12.sp)
                        }
                    }
                    Text("Palette: ${outfit.palette.joinToString(" · ")}", color = Muted, fontSize = 11.sp)
                    Text("Why this edit: it follows your selected ${vibe.name.lowercase()} direction.", color = Muted, fontSize = 11.sp)
                }
            }
        }
        Text("No body scoring or appearance ratings—just outfit ideas you can adapt.", color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun FeatureScreen(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        PageHeader("MIRROR AI / STUDIO", title, subtitle)
        Surface(color = Panel, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().weight(1f)) {
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(icon, null, tint = Gold, modifier = Modifier.size(54.dp))
                Spacer(Modifier.height(12.dp))
                Text("Studio foundation ready", color = Cream)
                Text("Recommendation engine is being developed.", color = Muted, fontSize = 11.sp)
            }
        }
    }
}
