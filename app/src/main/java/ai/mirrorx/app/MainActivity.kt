package ai.mirrorx.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF0C0D10)
private val Panel = Color(0xFF17191E)
private val PanelRaised = Color(0xFF202329)
private val Gold = Color(0xFFC9A978)
private val Muted = Color(0xFF9699A1)
private val Cream = Color(0xFFF1EEE8)
private val Hairline = Color(0xFF34363C)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MirrorApp() }
    }
}

@Composable
private fun MirrorApp() {
    var tab by remember { mutableStateOf("Discover") }
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Ink, surface = Panel, primary = Gold,
            onPrimary = Ink, onBackground = Cream, onSurface = Cream,
            secondary = Gold, outline = Hairline
        )
    ) {
        Scaffold(
            containerColor = Ink,
            bottomBar = {
                NavigationBar(
                    containerColor = Color(0xFF111318),
                    contentColor = Cream,
                    tonalElevation = 0.dp,
                    modifier = Modifier.height(72.dp)
                ) {
                    listOf("Discover", "Mirror", "Hair", "Wardrobe", "Profile").forEach { item ->
                        val icon = when (item) {
                            "Discover" -> Icons.Rounded.Explore
                            "Mirror" -> Icons.Rounded.CameraAlt
                            "Hair" -> Icons.Rounded.ContentCut
                            "Wardrobe" -> Icons.Rounded.Checkroom
                            else -> Icons.Rounded.PersonOutline
                        }
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = { tab = item },
                            icon = { Icon(icon, contentDescription = item, modifier = Modifier.size(20.dp)) },
                            label = { Text(item, fontSize = 9.sp, letterSpacing = .2.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Gold,
                                selectedTextColor = Gold,
                                indicatorColor = Gold.copy(alpha = .10f),
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted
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
                label = "mirror-navigation"
            ) { page ->
                when (page) {
                    "Mirror" -> MirrorScreen()
                    "Hair" -> HairStudioScreen()
                    "Wardrobe" -> StyleStudioScreen()
                    "Profile" -> ProfileScreen()
                    else -> DiscoverScreen(
                        onMirror = { tab = "Mirror" },
                        onHair = { tab = "Hair" },
                        onWardrobe = { tab = "Wardrobe" }
                    )
                }
            }
        }
    }
}

@Composable
private fun DiscoverScreen(onMirror: () -> Unit, onHair: () -> Unit, onWardrobe: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState())
            .padding(start = 22.dp, end = 22.dp, top = 22.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("M I R R O R   A I", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 2.5.sp)
                Text("PERSONAL STYLE INTELLIGENCE", color = Muted, fontSize = 8.sp, letterSpacing = 1.7.sp)
            }
            Surface(shape = CircleShape, color = PanelRaised, border = androidx.compose.foundation.BorderStroke(1.dp, Hairline)) {
                Icon(Icons.Rounded.Tune, null, tint = Cream, modifier = Modifier.padding(11.dp).size(17.dp))
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("THE STYLE EDIT / 01", color = Gold, fontSize = 9.sp, letterSpacing = 2.1.sp)
            Text("Style, with\nintention.", color = Cream, fontSize = 39.sp, lineHeight = 43.sp, fontWeight = FontWeight.Light, letterSpacing = (-1.2).sp)
            Text("A considered space for discovering what feels distinctly yours.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
        }

        // Editorial camera feature: restrained geometry instead of cartoon illustration.
        Surface(
            color = Panel,
            shape = RoundedCornerShape(5.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Hairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("THE MIRROR ROOM", color = Gold, fontSize = 9.sp, letterSpacing = 2.sp, fontWeight = FontWeight.SemiBold)
                    Text("01 / LIVE", color = Muted, fontSize = 8.sp, letterSpacing = 1.4.sp)
                }
                Box(
                    Modifier.fillMaxWidth().height(194.dp)
                        .background(Brush.linearGradient(listOf(Color(0xFF282A2F), Color(0xFF14161A))), RoundedCornerShape(3.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(11.dp)) {
                        Box(Modifier.size(66.dp).background(Color(0xFF303238), CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.PersonOutline, null, tint = Gold.copy(alpha = .9f), modifier = Modifier.size(35.dp))
                        }
                        Text("A clearer view of your style.", color = Cream, fontSize = 14.sp, fontWeight = FontWeight.Light)
                        Text("CAMERA REMAINS OFF UNTIL YOU START", color = Muted, fontSize = 8.sp, letterSpacing = 1.4.sp)
                    }
                    Text("M / X", color = Gold.copy(alpha = .5f), fontSize = 8.sp, letterSpacing = 2.sp, modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Live style workspace", color = Cream, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Text("Private, on-device analysis", color = Muted, fontSize = 10.sp)
                    }
                    Button(
                        onClick = onMirror,
                        colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Ink),
                        shape = RoundedCornerShape(3.dp),
                        contentPadding = PaddingValues(horizontal = 15.dp, vertical = 11.dp)
                    ) {
                        Text("ENTER", fontSize = 9.sp, letterSpacing = 1.3.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(7.dp))
                        Icon(Icons.Rounded.ArrowForward, null, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("CURATED STUDIOS", color = Gold, fontSize = 9.sp, letterSpacing = 2.sp, fontWeight = FontWeight.SemiBold)
            Text("EXPLORE  /  02", color = Muted, fontSize = 8.sp, letterSpacing = 1.2.sp)
        }
        StudioRow("01", "Hair direction", "Cuts, texture & styling notes", Icons.Rounded.ContentCut, onHair)
        StudioRow("02", "Wardrobe edit", "Outfit formulas & colour stories", Icons.Rounded.Checkroom, onWardrobe)
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Divider(color = Hairline)
            Text("YOUR IMAGE. YOUR CHOICES.", color = Muted, fontSize = 8.sp, letterSpacing = 1.6.sp, modifier = Modifier.padding(top = 9.dp))
        }
    }
}

@Composable
private fun StudioRow(number: String, title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = Panel,
        shape = RoundedCornerShape(4.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Hairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(horizontal = 15.dp, vertical = 17.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(number, color = Gold, fontSize = 9.sp, letterSpacing = 1.3.sp)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = Cream, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text(subtitle, color = Muted, fontSize = 10.sp)
            }
            Icon(icon, null, tint = Gold, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Rounded.ArrowForward, null, tint = Muted, modifier = Modifier.size(15.dp))
        }
    }
}

@Composable
private fun PageHeader(kicker: String, title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(kicker.uppercase(), color = Gold, fontSize = 9.sp, letterSpacing = 2.1.sp, fontWeight = FontWeight.SemiBold)
        Text(title, color = Cream, fontSize = 31.sp, lineHeight = 36.sp, fontWeight = FontWeight.Light, letterSpacing = (-.7).sp)
        Text(subtitle, color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun MirrorScreen() {
    var started by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(17.dp)
    ) {
        PageHeader("MIRROR ROOM / 01", "Your live workspace.", "A private space to explore styling ideas in real time.")
        Box(
            Modifier.fillMaxWidth().height(390.dp)
                .background(Panel, RoundedCornerShape(4.dp))
                .then(Modifier),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Rounded.CameraAlt, null, tint = Gold, modifier = Modifier.size(34.dp))
                Text(if (started) "Camera integration pending" else "Your camera is currently off", color = Cream, fontSize = 14.sp)
                Text(
                    if (started) "The live camera pipeline is the next implementation milestone." else "Start only when you are ready.",
                    color = Muted, fontSize = 10.sp
                )
                OutlinedButton(
                    onClick = { started = !started },
                    border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .7f)),
                    shape = RoundedCornerShape(3.dp)
                ) {
                    Text(if (started) "CLOSE SESSION" else "START SESSION", color = Gold, fontSize = 9.sp, letterSpacing = 1.3.sp)
                }
            }
        }
        Text("Camera access will be requested at the moment you enable the live experience. Face data is not uploaded by this screen.", color = Muted, fontSize = 10.sp, lineHeight = 15.sp)
    }
}

@Composable
private fun HairStudioScreen() {
    var texture by remember { mutableStateOf(HairTexture.UNKNOWN) }
    val suggestions = StyleEngine.hairSuggestions(StyleProfile(hairTexture = texture))
    Column(
        Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PageHeader("HAIR DIRECTION / 02", "Find your next cut.", "Reference ideas to take into a conversation with your stylist.")
        Text("HAIR TEXTURE", color = Gold, fontSize = 9.sp, letterSpacing = 1.8.sp)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            HairTexture.values().forEach { item ->
                FilterChip(
                    selected = texture == item,
                    onClick = { texture = item },
                    label = { Text(item.name.lowercase().replaceFirstChar { it.uppercase() }, fontSize = 10.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Gold.copy(alpha = .16f),
                        selectedLabelColor = Gold,
                        labelColor = Muted
                    )
                )
            }
        }
        suggestions.forEachIndexed { index, suggestion ->
            Surface(color = Panel, shape = RoundedCornerShape(4.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Hairline), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("REFERENCE  /  0${index + 1}", color = Gold, fontSize = 8.sp, letterSpacing = 1.7.sp)
                    Text(suggestion.name, color = Cream, fontSize = 19.sp, fontWeight = FontWeight.Light)
                    Divider(color = Hairline)
                    Text(suggestion.reason, color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
                    Text(suggestion.care, color = Cream.copy(alpha = .82f), fontSize = 10.sp, lineHeight = 15.sp)
                }
            }
        }
        Text("Suggestions are creative references, not judgements or ratings.", color = Muted, fontSize = 9.sp)
    }
}

@Composable
private fun StyleStudioScreen() {
    var vibe by remember { mutableStateOf(StyleVibe.VERSATILE) }
    val suggestions = StyleEngine.outfitSuggestions(StyleProfile(preferredVibe = vibe))
    Column(
        Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PageHeader("WARDROBE EDIT / 03", "Build a point of view.", "Outfit formulas based on the direction you choose.")
        Text("STYLE DIRECTION", color = Gold, fontSize = 9.sp, letterSpacing = 1.8.sp)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            StyleVibe.values().forEach { item ->
                FilterChip(
                    selected = vibe == item,
                    onClick = { vibe = item },
                    label = { Text(item.name.lowercase().replaceFirstChar { it.uppercase() }, fontSize = 10.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Gold.copy(alpha = .16f),
                        selectedLabelColor = Gold,
                        labelColor = Muted
                    )
                )
            }
        }
        suggestions.forEachIndexed { index, outfit ->
            Surface(color = Panel, shape = RoundedCornerShape(4.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Hairline), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("LOOK 0${index + 1}  /  ${outfit.occasion.uppercase()}", color = Gold, fontSize = 8.sp, letterSpacing = 1.6.sp)
                    Text(outfit.name, color = Cream, fontSize = 19.sp, fontWeight = FontWeight.Light)
                    Divider(color = Hairline)
                    outfit.pieces.forEach { piece ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            Box(Modifier.size(4.dp).background(Gold, CircleShape))
                            Text(piece, color = Cream, fontSize = 11.sp)
                        }
                    }
                    Text("COLOUR STORY  /  ${outfit.palette.joinToString("  ·  ").uppercase()}", color = Muted, fontSize = 8.sp, letterSpacing = .9.sp)
                }
            }
        }
        Text("Every edit is a starting point. Keep what feels right; change the rest.", color = Muted, fontSize = 9.sp)
    }
}

@Composable
private fun ProfileScreen() {
    Column(
        Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        PageHeader("YOUR SPACE / 04", "Your style profile.", "Your preferences stay editable and under your control.")
        Surface(color = Panel, shape = RoundedCornerShape(4.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Hairline), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("PREFERENCES", color = Gold, fontSize = 9.sp, letterSpacing = 1.8.sp)
                ProfileLine("Style direction", "Personalise in Wardrobe")
                Divider(color = Hairline)
                ProfileLine("Hair references", "Personalise in Hair")
                Divider(color = Hairline)
                ProfileLine("Camera privacy", "Off until you start a session")
                Divider(color = Hairline)
                ProfileLine("Face data", "No cloud upload by default")
            }
        }
        Text("MIRROR AI  /  PRIVATE BY DESIGN", color = Muted, fontSize = 8.sp, letterSpacing = 1.5.sp)
    }
}

@Composable
private fun ProfileLine(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, color = Cream, fontSize = 12.sp)
        Text(value, color = Muted, fontSize = 10.sp)
    }
}
