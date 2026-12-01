package com.takano3d.netplay

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

private val Ink = Color(0xFF090B10)
private val Panel = Color(0xFF171B24)
private val Accent = Color(0xFF62E6D5)

private data class Film(
    val title: String,
    val genre: String,
    val year: String,
    val stream: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NetplayApp() }
    }
}

@Composable
private fun NetplayApp() {
    var tab by remember { mutableStateOf("Home") }
    var query by remember { mutableStateOf("") }
    var selectedFilm by remember { mutableStateOf<Film?>(null) }

    val films = remember {
        listOf(
            Film(
                "Big Buck Bunny", "Animation • Short film", "2008",
                "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
            ),
            Film(
                "Elephant Dream", "Sci-Fi • Short film", "2006",
                "https://storage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"
            ),
            Film(
                "For Bigger Escape", "Adventure • Demo", "2013",
                "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"
            )
        )
    }

    BackHandler(enabled = selectedFilm != null) {
        selectedFilm = null
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink,
        surface = Panel,
        primary = Accent
    )) {
        if (selectedFilm != null) {
            PlayerScreen(
                film = selectedFilm!!,
                onBack = { selectedFilm = null }
            )
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Ink,
                bottomBar = {
                    NavigationBar(containerColor = Panel) {
                        listOf(
                            "Home" to Icons.Default.Home,
                            "Search" to Icons.Default.Search,
                            "Watchlist" to Icons.Default.Bookmark
                        ).forEach { (name, icon) ->
                            NavigationBarItem(
                                selected = tab == name,
                                onClick = { tab = name },
                                icon = { Icon(imageVector = icon, contentDescription = name) },
                                label = { Text(name) }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("NET", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Black)
                        Text("PLAY", color = Accent, fontSize = 27.sp, fontWeight = FontWeight.Black)
                        Spacer(Modifier.weight(1f))
                        Icon(Icons.Default.Cast, contentDescription = "Cast", tint = Color.White)
                    }

                    if (tab == "Search") {
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp),
                            placeholder = { Text("Search titles") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            singleLine = true
                        )
                    } else {
                        Column(Modifier.padding(horizontal = 18.dp)) {
                            Text(
                                if (tab == "Watchlist") "YOUR WATCHLIST" else "DISCOVER",
                                color = Accent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (tab == "Watchlist") "Saved for later" else "Welcome to Netplay",
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text("A clean home for your next movie night.", color = Color.Gray)
                            Spacer(Modifier.height(14.dp))
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedFilm = films.first() },
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Panel)
                            ) {
                                Column(Modifier.padding(18.dp)) {
                                    Text("NETPLAY ORIGINAL", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(7.dp))
                                    Text(
                                        "Press play.\nEscape reality.",
                                        color = Color.White,
                                        fontSize = 25.sp,
                                        lineHeight = 30.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Button(
                                        onClick = { selectedFilm = films.first() },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Accent,
                                            contentColor = Ink
                                        )
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                                        Text("  Play demo")
                                    }
                                }
                            }
                            Spacer(Modifier.height(18.dp))
                            Text(
                                if (tab == "Watchlist") "SAVED TITLES" else "SAMPLE STREAMS",
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    val visibleFilms = films.filter { it.title.contains(query, ignoreCase = true) }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(
                            start = 18.dp,
                            end = 18.dp,
                            top = 10.dp,
                            bottom = 16.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(visibleFilms, key = { it.title }) { film ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Panel, RoundedCornerShape(16.dp))
                                    .clickable { selectedFilm = film }
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .background(Color(0xFF293440), RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Movie, contentDescription = null, tint = Accent)
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(film.title, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${film.year} • ${film.genre}",
                                        color = Color.Gray,
                                        fontSize = 12.sp
                                    )
                                }
                                Icon(Icons.Default.PlayCircle, contentDescription = "Play", tint = Accent)
                            }
                        }
                        item {
                            Text(
                                "Demo catalogue only • Licensed catalogue/API integration is still required.",
                                color = Color.Gray,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerScreen(film: Film, onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val player = remember(film.stream) {
        ExoPlayer.Builder(context.applicationContext).build().apply {
            setMediaItem(MediaItem.fromUri(film.stream))
            prepare()
        }
    }

    DisposableEffect(player) {
        onDispose { player.release() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink)
    ) {
        TextButton(
            onClick = onBack,
            modifier = Modifier.padding(start = 8.dp, top = 8.dp)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = null)
            Text("  Back")
        }
        AndroidView(
            factory = { viewContext ->
                PlayerView(viewContext).apply {
                    this.player = player
                    useController = true
                }
            },
            update = { it.player = player },
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        )
        Text(
            film.title,
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(18.dp)
        )
        Text(
            "Media3 demo player • Playback controls available",
            color = Color.Gray,
            modifier = Modifier.padding(horizontal = 18.dp)
        )
    }
}
