package com.takano3d.netplay

import android.os.Bundle
import androidx.activity.ComponentActivity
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
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.compose.ui.viewinterop.AndroidView

private val Ink = Color(0xFF090B10)
private val Panel = Color(0xFF171B24)
private val Accent = Color(0xFF62E6D5)
private data class Film(val title:String, val genre:String, val year:String, val poster:String, val stream:String = "")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NetplayApp() }
    }
}

@Composable
fun NetplayApp() {
    var tab by remember { mutableStateOf("Home") }
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<Film?>(null) }
    val films = remember { listOf(
        Film("Big Buck Bunny", "Animation • Short film", "2008", "https://storage.googleapis.com/gtv-videos-bucket/sample/images/BigBuckBunny.jpg", "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"),
        Film("Elephant Dream", "Sci-Fi • Short film", "2006", "https://storage.googleapis.com/gtv-videos-bucket/sample/images/ElephantsDream.jpg", "https://storage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"),
        Film("For Bigger Escape", "Adventure • Demo", "2013", "https://storage.googleapis.com/gtv-videos-bucket/sample/images/ForBiggerEscapes.jpg", "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4")
    ) }
    MaterialTheme(colorScheme = darkColorScheme(background=Ink, surface=Panel, primary=Accent)) {
        Scaffold(containerColor=Ink, bottomBar={
            NavigationBar(containerColor=Panel) {
                listOf("Home" to Icons.Default.Home, "Search" to Icons.Default.Search, "Watchlist" to Icons.Default.Bookmark).forEach { (name, icon) ->
                    NavigationBarItem(selected=tab==name, onClick={tab=name; selected=null}, icon={Icon(icon, null)}, label={Text(name)})
                }
            }
        }) { padding ->
            if (selected != null) {
                PlayerScreen(film=selected!!, onBack={selected=null})
            } else {
                Column(Modifier.fillMaxSize().padding(padding).padding(horizontal=18.dp)) {
                    Spacer(Modifier.height(18.dp))
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text("NET", color=Color.White, fontSize=28.sp, fontWeight=FontWeight.Black)
                        Text("PLAY", color=Accent, fontSize=28.sp, fontWeight=FontWeight.Black)
                        Spacer(Modifier.weight(1f))
                        Icon(Icons.Default.Cast, contentDescription="Cast", tint=Color.White)
                    }
                    Text("Movies. Series. Your screen.", color=Color.LightGray, fontSize=13.sp)
                    Spacer(Modifier.height(22.dp))
                    if (tab=="Search") {
                        OutlinedTextField(value=query, onValueChange={query=it}, modifier=Modifier.fillMaxWidth(), placeholder={Text("Search titles")}, leadingIcon={Icon(Icons.Default.Search,null)}, singleLine=true)
                    } else {
                        Text(if(tab=="Watchlist") "YOUR WATCHLIST" else "DISCOVER", color=Accent, fontSize=12.sp, fontWeight=FontWeight.Bold)
                        Text(if(tab=="Watchlist") "Saved for later" else "Welcome to Netplay", color=Color.White, fontSize=25.sp, fontWeight=FontWeight.Bold)
                        Text("A clean home for your next movie night.", color=Color.Gray)
                    }
                    Spacer(Modifier.height(18.dp))
                    Text("FEATURED", color=Color.Gray, fontSize=11.sp, fontWeight=FontWeight.Bold)
                    Card(colors=CardDefaults.cardColors(containerColor=Panel), shape=RoundedCornerShape(22.dp), modifier=Modifier.fillMaxWidth().clickable { selected=films.first() }) {
                        Column(Modifier.padding(20.dp)) {
                            Text("NETPLAY ORIGINAL", color=Accent, fontSize=11.sp, fontWeight=FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text("Press play.\nEscape reality.", color=Color.White, fontSize=27.sp, fontWeight=FontWeight.ExtraBold, lineHeight=32.sp)
                            Spacer(Modifier.height(12.dp))
                            Button(onClick={selected=films.first()}, colors=ButtonDefaults.buttonColors(containerColor=Accent, contentColor=Ink)) { Icon(Icons.Default.PlayArrow,null); Text("  Play demo") }
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    Text(if(tab=="Watchlist") "SAVED TITLES" else "SAMPLE STREAMS", color=Color.White, fontSize=17.sp, fontWeight=FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    val visible = films.filter { it.title.contains(query,true) }
                    LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp)) {
                        items(visible) { film ->
                            Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).clickable { selected=film }.padding(16.dp), verticalAlignment=Alignment.CenterVertically) {
                                Box(Modifier.size(52.dp).background(Color(0xFF293440), RoundedCornerShape(12.dp)), contentAlignment=Alignment.Center) { Icon(Icons.Default.Movie, null, tint=Accent) }
                                Spacer(Modifier.width(14.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(film.title, color=Color.White, fontWeight=FontWeight.Bold)
                                    Text("${film.year}  •  ${film.genre}", color=Color.Gray, fontSize=12.sp)
                                }
                                Icon(Icons.Default.PlayCircle, null, tint=Accent)
                            }
                        }
                    }
                    Text("Demo catalogue only • Add your licensed catalogue/API to publish.", color=Color.Gray, fontSize=10.sp, modifier=Modifier.padding(vertical=10.dp))
                }
            }
        }
    }
}

@Composable
private fun PlayerScreen(film:Film, onBack:()->Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val player = remember(film) { ExoPlayer.Builder(context).build().apply { setMediaItem(MediaItem.fromUri(film.stream)); prepare() } }
    DisposableEffect(player) { onDispose { player.release() } }
    Column(Modifier.fillMaxSize().background(Ink)) {
        TextButton(onClick=onBack) { Icon(Icons.Default.ArrowBack,null); Text("  Back") }
        AndroidView(factory={ ctx -> PlayerView(ctx).apply { this.player=player; useController=true } }, modifier=Modifier.fillMaxWidth().aspectRatio(16f/9f))
        Text(film.title, color=Color.White, fontSize=23.sp, fontWeight=FontWeight.Bold, modifier=Modifier.padding(18.dp))
        Text("Media3 player • Demo stream • Playback controls available", color=Color.Gray, modifier=Modifier.padding(horizontal=18.dp))
    }
}
