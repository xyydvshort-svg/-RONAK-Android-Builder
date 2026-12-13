package com.ronxk.storyclipstudio

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { StoryClipApp() }
    }
}

private val styles = listOf("Flat Cartoon", "Classic Stickman", "Paper Cutout", "Voxel / Blocky", "Pixel Art", "Painterly", "Comic", "Chalkboard", "Silhouette", "3D Animation", "Realistic Cinematic", "Anime")

@Composable
fun StoryClipApp() {
    val context = LocalContext.current
    var tab by remember { mutableStateOf("Home") }
    var theme by remember { mutableStateOf("Cyberpunk") }
    var story by remember { mutableStateOf("") }
    var language by remember { mutableStateOf("Hindi") }
    var selectedStyle by remember { mutableStateOf("Anime") }
    var voice by remember { mutableStateOf("No narration") }
    var aspect by remember { mutableStateOf("9:16") }
    var scenes by remember { mutableStateOf(listOf<String>()) }
    var status by remember { mutableStateOf("AI providers not connected") }
    var savedProjects by remember { mutableStateOf(LocalProjectStore.load(context)) }
    val speechEngine = remember { TextToSpeech(context) { } }
    DisposableEffect(speechEngine) {
        onDispose { speechEngine.shutdown() }
    }
    val dark = theme != "White"
    val bg = if (dark) Color(0xFF080B16) else Color(0xFFF5F7FB)
    val panel = if (dark) Color(0xFF141A2B) else Color.White
    val fg = if (dark) Color(0xFFF4F6FF) else Color(0xFF171A27)
    val accent = Color(0xFF00D9F5)

    MaterialTheme(colorScheme = if (dark) darkColorScheme(primary = accent, background = bg, surface = panel) else lightColorScheme(primary = Color(0xFF6554E8), background = bg, surface = panel)) {
        Scaffold(containerColor = bg, bottomBar = {
            NavigationBar(containerColor = panel) {
                NavigationBarItem(selected = tab == "Home", onClick = { tab = "Home" }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("Home") })
                NavigationBarItem(selected = tab == "Beta", onClick = { tab = "Beta" }, icon = { Icon(Icons.Default.Science, null) }, label = { Text("Beta") })
                NavigationBarItem(selected = tab == "Videos", onClick = { tab = "Videos" }, icon = { Icon(Icons.Default.Movie, null) }, label = { Text("Videos") })
            }
        }) { padding ->
            androidx.compose.foundation.lazy.LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                item {
                    Spacer(Modifier.height(12.dp))
                    Text("RONXK", color = accent, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                    Text("Story Clip Studio", color = fg, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Turn your story into a scene-by-scene video", color = fg.copy(alpha = .7f), fontSize = 13.sp)
                }
                when (tab) {
                    "Home" -> {
                        item { SectionCard(panel, fg, "Workspace") {
                            Text("Theme", color = fg, fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) { listOf("Dark", "White", "Cyberpunk", "Neon").forEach { option -> FilterChip(selected = theme == option, onClick = { theme = option }, label = { Text(option) }) } }
                            Text("Story language", color = fg, fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("Hindi", "English").forEach { option -> FilterChip(selected = language == option, onClick = { language = option }, label = { Text(option) }) } }
                        } }
                        item { SectionCard(panel, fg, "1 · Your story") {
                            OutlinedTextField(value = story, onValueChange = { story = it }, modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp), placeholder = { Text("अपनी कहानी यहाँ लिखें… / Write your story…") }, minLines = 5)
                            OutlinedButton(onClick = {
                                story = if (language == "Hindi") {
                                    "एक छोटे से गाँव में आरव नाम का लड़का रहता था। उसका सपना था कि वह अपने गाँव के लिए एक शानदार पुस्तकालय बनाए। उसने दोस्तों को साथ जोड़ा और सबने मिलकर पुरानी किताबें इकट्ठी कीं। कुछ महीनों की मेहनत के बाद गाँव में सुंदर पुस्तकालय खुल गया। अब हर बच्चा वहाँ नई कहानियाँ पढ़ सकता था।"
                                } else {
                                    "In a small village lived a boy named Aarav. He dreamed of building a wonderful library for his village. He invited his friends and together they collected old books. After months of teamwork, the village library opened. Every child could now discover a new story."
                                }
                                scenes = story.split(Regex("(?<=[.!?।])\\\\s+|\\\\n+")).map { it.trim() }.filter { it.isNotBlank() }
                                status = "Offline sample story inserted — edit it or replace it with your own"
                            }, modifier = Modifier.fillMaxWidth()) { Text("Insert free sample story") }
                            Button(onClick = {
                                scenes = story.split(Regex("(?<=[.!?।])\\s+|\\n+")).map { it.trim() }.filter { it.isNotBlank() }
                                status = if (scenes.isEmpty()) "पहले कहानी लिखें" else "Local scene split ready — AI story service is not connected"
                            }, modifier = Modifier.fillMaxWidth()) { Text("Create scenes from story") }
                            Text("AI Story Writer: Not connected · Scene splitting works on-device", color = fg.copy(alpha = .65f), fontSize = 12.sp)
                            OutlinedButton(onClick = {
                                if (story.isBlank()) status = "पहले कहानी लिखें" else {
                                    LocalProjectStore.save(context, story, scenes, selectedStyle, voice, aspect)
                                    savedProjects = LocalProjectStore.load(context)
                                    status = "Draft इस फोन में सेव हो गया"
                                }
                            }, modifier = Modifier.fillMaxWidth()) { Text("Save project on this phone") }
                        } }
                        item { SectionCard(panel, fg, "2 · Visual art style") {
                            styles.chunked(2).forEach { pair ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    pair.forEach { style ->
                                        Surface(modifier = Modifier.weight(1f).clickable { selectedStyle = style }, shape = RoundedCornerShape(12.dp), color = if (selectedStyle == style) Color(0xFF123A4A) else bg, border = androidx.compose.foundation.BorderStroke(1.dp, if (selectedStyle == style) accent else fg.copy(alpha = .12f))) {
                                            Text(style, Modifier.padding(12.dp), color = fg, fontSize = 12.sp, fontWeight = if (selectedStyle == style) FontWeight.Bold else FontWeight.Normal)
                                        }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        } }
                        item { SectionCard(panel, fg, "3 · Voice & video settings") {
                            Text("Narration", color = fg, fontWeight = FontWeight.SemiBold)
                            Text("Voice preview uses the speech voices installed on your phone.", color = fg.copy(alpha = .65f), fontSize = 12.sp)
                            OutlinedButton(onClick = {
                                if (story.isBlank()) {
                                    status = "पहले कहानी लिखें"
                                } else {
                                    val locale = if (language == "Hindi") Locale.forLanguageTag("hi-IN") else Locale.US
                                    val result = speechEngine.setLanguage(locale)
                                    if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                                        status = "इस फोन में चुनी हुई भाषा का Text-to-Speech voice उपलब्ध नहीं है"
                                    } else {
                                        speechEngine.speak(story, TextToSpeech.QUEUE_FLUSH, null, "ronxk-story-preview")
                                        status = "फोन के installed voice से narration preview चल रहा है"
                                    }
                                }
                            }, modifier = Modifier.fillMaxWidth()) { Text("Preview narration on this phone") }
                            listOf("Alpha - Hindi Woman", "Beta - Hindi Woman", "Omega - Hindi Man", "Psi - Hindi Man", "No narration").forEach { v ->
                                Row(Modifier.fillMaxWidth().clickable { voice = v }.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(selected = voice == v, onClick = { voice = v })
                                    Text(v, color = fg, fontSize = 13.sp)
                                }
                            }
                            Text("Aspect ratio", color = fg, fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("9:16", "16:9", "1:1").forEach { a -> FilterChip(selected = aspect == a, onClick = { aspect = a }, label = { Text(a) }) } }
                            Text("720p / 1080p MP4 export: not available until video renderer is connected", color = fg.copy(alpha = .65f), fontSize = 12.sp)
                        } }
                        if (scenes.isNotEmpty()) {
                            item { Text("Editable scenes", color = fg, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                            items(scenes.size) { index ->
                                var sceneText by remember(scenes[index]) { mutableStateOf(scenes[index]) }
                                OutlinedTextField(value = sceneText, onValueChange = { sceneText = it; scenes = scenes.toMutableList().also { list -> list[index] = it } }, modifier = Modifier.fillMaxWidth(), label = { Text("Scene " + (index + 1)) })
                            }
                        }
                        item {
                            Text(status, color = if (scenes.isEmpty()) Color(0xFFFFB45C) else accent, fontSize = 12.sp)
                            Text("Selected: " + selectedStyle + " · " + voice + " · " + aspect, color = fg.copy(alpha = .7f), fontSize = 12.sp)
                        }
                    }
                    "Beta" -> item { SectionCard(panel, fg, "AI integrations") {
                        listOf("AI Story Writer", "AI Script Generator", "AI Scene Generator", "AI Image Generator", "AI Voice Generator", "AI Subtitle Generator", "AI Video Generator").forEach {
                            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(it, color = fg, fontSize = 14.sp)
                                Text("Not configured", color = Color(0xFFFFB45C), fontSize = 11.sp)
                            }
                            HorizontalDivider(color = fg.copy(alpha = .1f))
                        }
                        Text("Connect providers through a secure backend. Never paste secret API keys into the Android app.", color = fg.copy(alpha = .7f), fontSize = 12.sp)
                    } }
                    else -> {
                        item { SectionCard(panel, fg, "Saved projects on this phone") {
                            if (savedProjects.isEmpty()) Text("No saved projects yet. Create a story and tap Save project.", color = fg.copy(alpha = .7f), fontSize = 13.sp)
                            savedProjects.forEachIndexed { index, title ->
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(title, color = fg, modifier = Modifier.weight(1f), fontSize = 13.sp)
                                    TextButton(onClick = { LocalProjectStore.delete(context, index); savedProjects = LocalProjectStore.load(context) }) { Text("Delete") }
                                }
                                HorizontalDivider(color = fg.copy(alpha = .1f))
                            }
                        } }
                        item { SectionCard(panel, fg, "Video exports") {
                            Icon(Icons.Default.Movie, null, tint = accent, modifier = Modifier.size(36.dp))
                            Text("No exported videos yet", color = fg, fontWeight = FontWeight.SemiBold)
                            Text("MP4 rendering, cloud sync, download and sharing are not connected yet. Saved story drafts are stored locally on this phone.", color = fg.copy(alpha = .7f), fontSize = 12.sp)
                        } }
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun SectionCard(panel: Color, fg: Color, title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Text(title, color = fg, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            content()
        }
    }
}


private object LocalProjectStore {
    private const val PREFS = "ronxk_local_projects"
    private const val KEY = "titles"

    fun load(context: android.content.Context): List<String> =
        context.getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE)
            .getString(KEY, "")!!.split("\n").filter { it.isNotBlank() }

    fun save(context: android.content.Context, story: String, scenes: List<String>, style: String, voice: String, aspect: String) {
        val title = story.trim().replace(Regex("\\s+"), " ").take(48)
        val old = load(context)
        val details = "$title · ${scenes.size} scenes · $style · $voice · $aspect"
        val updated = (listOf(details) + old).distinct().take(50)
        context.getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE).edit()
            .putString(KEY, updated.joinToString("\n")).apply()
    }

    fun delete(context: android.content.Context, index: Int) {
        val updated = load(context).toMutableList()
        if (index in updated.indices) updated.removeAt(index)
        context.getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE).edit()
            .putString(KEY, updated.joinToString("\n")).apply()
    }
}
