package com.satyarthdev.devansh

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Cream = Color(0xFFF5F0E7)
private val Paper = Color(0xFFFFFCF7)
private val Terracotta = Color(0xFFA65B32)
private val Ink = Color(0xFF352B27)
private val Muted = Color(0xFF85766B)
private val Gold = Color(0xFFC59A52)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DevanshApp() }
    }
}

@Composable
fun DevanshApp() {
    var tab by remember { mutableStateOf("Home") }
    var showLogin by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }
    var backendMessage by remember { mutableStateOf("Connecting to tournament database…") }

    LaunchedEffect(Unit) {
        backendMessage = try {
            val count = SupabaseRepository.fetchTournamentCount()
            "Online database connected • $count tournaments"
        } catch (_: Exception) {
            "Database connection unavailable • Please try again later"
        }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Terracotta, onPrimary = Color.White,
            background = Cream, surface = Paper, onSurface = Ink,
            secondary = Gold
        )
    ) {
        Scaffold(
            containerColor = Cream,
            bottomBar = {
                NavigationBar(containerColor = Paper, contentColor = Terracotta) {
                    val items = listOf("Home", "Matches", "Results", "Teams")
                    val icons = listOf(Icons.Rounded.Home, Icons.Rounded.CalendarMonth, Icons.Rounded.EmojiEvents, Icons.Rounded.Groups)
                    items.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = { tab = item },
                            icon = { Icon(icons[index], contentDescription = item) },
                            label = { Text(item, fontSize = 11.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Header(onLogin = { showLogin = true })
                when (tab) {
                    "Home" -> HomeScreen(
                        onMatches = { tab = "Matches" },
                        onRegister = { notice = "Tournament registration will open when the official tournament is published." },
                        backendMessage = backendMessage
                    )
                    "Matches" -> MatchesScreen()
                    "Results" -> ResultsScreen()
                    "Teams" -> TeamsScreen()
                }
            }
        }
        if (showLogin) LoginDialog(onDismiss = { showLogin = false }, onInfo = { notice = it })
        notice?.let { message ->
            AlertDialog(
                onDismissRequest = { notice = null },
                confirmButton = { TextButton(onClick = { notice = null }) { Text("OK", color = Terracotta) } },
                title = { Text("DEVANSH", color = Ink) },
                text = { Text(message, color = Muted) },
                containerColor = Paper
            )
        }
    }
}

@Composable
private fun Header(onLogin: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Paper).padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("DEVANSH", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
            Text("ESPORTS  •  TOURNAMENTS  •  COMMUNITY", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
        }
        FilledTonalIconButton(onClick = onLogin, colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = Cream, contentColor = Terracotta)) {
            Icon(Icons.Rounded.Person, contentDescription = "Login")
        }
    }
}

@Composable
private fun HomeScreen(onMatches: () -> Unit, onRegister: () -> Unit, backendMessage: String) {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("WELCOME TO THE ARENA", color = Terracotta, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Text("Play together.\nRise together.", color = Ink, fontSize = 30.sp, lineHeight = 35.sp, fontWeight = FontWeight.ExtraBold)
                Text("Your esports community starts here.", color = Muted, fontSize = 14.sp)
            }
        }
        item {
            Column(Modifier.fillMaxWidth().background(Terracotta, RoundedCornerShape(24.dp)).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = Color.White.copy(alpha = .18f), shape = RoundedCornerShape(50)) {
                        Text("FEATURED", Modifier.padding(horizontal = 12.dp, vertical = 6.dp), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Color(0xFFFFE0A3), modifier = Modifier.size(30.dp))
                }
                Text("Free Fire Arena", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("Tournament updates, match schedules and results in one place.", color = Color.White.copy(alpha = .85f), fontSize = 13.sp)
                Button(onClick = onMatches, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFF8ED), contentColor = Terracotta)) {
                    Text("Explore matches")
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Rounded.ArrowForward, contentDescription = null)
                }
            }
        }
        item {
            Surface(color = Paper, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Text(backendMessage, Modifier.padding(14.dp), color = Muted, fontSize = 12.sp)
            }
        }
        item { SectionTitle("Explore DEVANSH", "Everything you need for the competition") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FeatureRow(Icons.Rounded.CalendarMonth, "Match schedules", "Upcoming fixtures and match information")
                FeatureRow(Icons.Rounded.EmojiEvents, "Tournament results", "Published scores and standings")
                FeatureRow(Icons.Rounded.Groups, "Teams & players", "Discover squads and player profiles")
                FeatureRow(Icons.Rounded.Notifications, "Announcements", "Important tournament updates")
            }
        }
        item {
            OutlinedButton(onClick = onRegister, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Terracotta)) {
                Text("Tournament registration")
            }
        }
        item { Footer() }
    }
}

@Composable
private fun MatchesScreen() {
    var rows by remember { mutableStateOf<List<org.json.JSONObject>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        rows = runCatching { SupabaseRepository.fetchRows("matches", "id,title,starts_at,map_name,status") }.getOrDefault(emptyList())
        loading = false
    }
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SectionTitle("Matches", "Live fixtures from the tournament database") }
        if (loading) item { Text("Loading matches…", color = Muted) }
        else if (rows.isEmpty()) item { EmptyState(Icons.Rounded.CalendarMonth, "No fixtures published yet", "Official match schedules will appear here when the organizer adds them.") }
        else items(rows.size) { i ->
            val r = rows[i]
            DataCard(r.optString("title", "Match"), listOf(r.optString("map_name", "Map not set"), r.optString("starts_at", "Time to be announced"), r.optString("status", "scheduled").uppercase()).joinToString("  •  "))
        }
        item { Footer() }
    }
}

@Composable
private fun ResultsScreen() {
    var rows by remember { mutableStateOf<List<org.json.JSONObject>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        rows = runCatching { SupabaseRepository.fetchRows("results", "id,placement,points,kills,created_at") }.getOrDefault(emptyList())
        loading = false
    }
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SectionTitle("Results & leaderboard", "Published tournament standings") }
        if (loading) item { Text("Loading results…", color = Muted) }
        else if (rows.isEmpty()) item { EmptyState(Icons.Rounded.EmojiEvents, "No results published yet", "Verified scores will appear here after the organizer publishes them.") }
        else items(rows.size) { i ->
            val r = rows[i]
            DataCard("Placement ${r.optString("placement", "—")}", "${r.optString("points", "0")} points  •  ${r.optString("kills", "0")} kills")
        }
        item { Footer() }
    }
}

@Composable
private fun TeamsScreen() {
    var rows by remember { mutableStateOf<List<org.json.JSONObject>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        rows = runCatching { SupabaseRepository.fetchRows("teams", "id,name,game_uid,created_at") }.getOrDefault(emptyList())
        loading = false
    }
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SectionTitle("Teams & players", "Registered squads") }
        if (loading) item { Text("Loading teams…", color = Muted) }
        else if (rows.isEmpty()) item { EmptyState(Icons.Rounded.Groups, "No teams registered yet", "Squads will appear here after registration.") }
        else items(rows.size) { i ->
            val r = rows[i]
            DataCard(r.optString("name", "Team"), "Player UID: ${r.optString("game_uid", "Not provided")}")
        }
        item { Footer() }
    }
}

@Composable
private fun DataCard(title: String, subtitle: String) {
    Surface(color = Paper, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun FeatureRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, description: String) {
    Row(Modifier.fillMaxWidth().background(Paper, RoundedCornerShape(16.dp)).padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(color = Cream, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(44.dp)) {
            Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription = null, tint = Terracotta) }
        }
        Spacer(Modifier.width(13.dp))
        Column {
            Text(title, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(description, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun EmptyState(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, body: String) {
    Column(Modifier.fillMaxWidth().background(Paper, RoundedCornerShape(20.dp)).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, contentDescription = null, tint = Terracotta, modifier = Modifier.size(38.dp))
        Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Text(body, color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
    }
}

@Composable
private fun Footer() {
    Text("SatyarthDev", Modifier.fillMaxWidth().padding(vertical = 22.dp), color = Color(0xFFB0A194), fontSize = 10.sp, letterSpacing = 1.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
}

@Composable
private fun LoginDialog(onDismiss: () -> Unit, onInfo: (String) -> Unit) {
    var username by remember { mutableStateOf("") }
    var uid by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper,
        title = { Text("Welcome back", color = Ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Sign-in design preview. OTP is not used.", color = Muted, fontSize = 12.sp)
                OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, singleLine = true)
                OutlinedTextField(value = uid, onValueChange = { uid = it }, label = { Text("Player UID") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(value = pin, onValueChange = { pin = it.take(32) }, label = { Text("Private PIN / password") }, singleLine = true, visualTransformation = PasswordVisualTransformation())
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onDismiss()
                onInfo("Login is a UI preview only. Secure account creation and server verification will be connected before real accounts are enabled.")
            }) { Text("Continue", color = Terracotta) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Muted) } }
    )
}
