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
import kotlinx.coroutines.launch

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
    var session by remember { mutableStateOf<AuthSession?>(null) }
    var showAdminPanel by remember { mutableStateOf(false) }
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
                Header(onLogin = { showLogin = true }, isAdmin = session?.isAdmin == true, onAdmin = { showAdminPanel = true })
                if (showAdminPanel && session?.isAdmin == true) {
                    AdminPanel(token = session!!.accessToken, onBack = { showAdminPanel = false }, onInfo = { notice = it })
                } else when (tab) {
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
        if (showLogin) LoginDialog(
            onDismiss = { showLogin = false },
            onAuthenticated = { session = it; showLogin = false; notice = if (it.isAdmin) "Admin access verified." else "You are signed in." }
        )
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
private fun Header(onLogin: () -> Unit, isAdmin: Boolean, onAdmin: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Paper).padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("DEVANSH", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
            Text("ESPORTS  •  TOURNAMENTS  •  COMMUNITY", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (isAdmin) FilledTonalIconButton(onClick = onAdmin, colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = Cream, contentColor = Terracotta)) {
                Icon(Icons.Rounded.AdminPanelSettings, contentDescription = "Admin panel")
            }
            FilledTonalIconButton(onClick = onLogin, colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = Cream, contentColor = Terracotta)) {
                Icon(Icons.Rounded.Person, contentDescription = "Login")
            }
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
private fun LoginDialog(
    onDismiss: () -> Unit,
    onAuthenticated: (AuthSession) -> Unit
) {
    var username by remember { mutableStateOf("") }
    var uid by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isRegister by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = { if (!loading) onDismiss() },
        containerColor = Paper,
        title = { Text(if (isRegister) "Create account" else "Welcome back", color = Ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("No OTP. Your password is private; never share it.", color = Muted, fontSize = 12.sp)
                OutlinedTextField(value = username, onValueChange = { username = it.trim().take(20) }, label = { Text("Username") }, singleLine = true)
                OutlinedTextField(value = uid, onValueChange = { uid = it.filter(Char::isDigit).take(20) }, label = { Text("Free Fire Player UID") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(value = password, onValueChange = { password = it.take(72) }, label = { Text("Password (8+ characters)") }, singleLine = true, visualTransformation = PasswordVisualTransformation())
                if (error != null) Text(error!!, color = Terracotta, fontSize = 12.sp)
                TextButton(onClick = { isRegister = !isRegister; error = null }, enabled = !loading) {
                    Text(if (isRegister) "Already registered? Sign in" else "New player? Create account", color = Terracotta)
                }
            }
        },
        confirmButton = {
            TextButton(enabled = !loading, onClick = {
                if (username.isBlank() || uid.isBlank() || password.length < 8) {
                    error = "Enter username, numeric UID and a password of at least 8 characters."
                    return@TextButton
                }
                loading = true
                error = null
                scope.launch {
                    try {
                        if (isRegister) SupabaseRepository.register(username, uid, password)
                        val signedIn = SupabaseRepository.signIn(username, uid, password)
                        onAuthenticated(signedIn)
                    } catch (e: Exception) {
                        error = e.message ?: "Could not complete request. Please try again."
                    } finally { loading = false }
                }
            }) { Text(if (loading) "Please wait…" else if (isRegister) "Create & sign in" else "Sign in", color = Terracotta) }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !loading) { Text("Cancel", color = Muted) } }
    )
}

@Composable
private fun AdminPanel(token: String, onBack: () -> Unit, onInfo: (String) -> Unit) {
    var tournamentTitle by remember { mutableStateOf("") }
    var game by remember { mutableStateOf("Free Fire") }
    var description by remember { mutableStateOf("") }
    var tournamentId by remember { mutableStateOf("") }
    var matchTitle by remember { mutableStateOf("") }
    var mapName by remember { mutableStateOf("Bermuda") }
    var startsAt by remember { mutableStateOf("") }
    var announcementTitle by remember { mutableStateOf("") }
    var announcementBody by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    var matches by remember { mutableStateOf<List<org.json.JSONObject>>(emptyList()) }
    var teams by remember { mutableStateOf<List<org.json.JSONObject>>(emptyList()) }
    var selectedMatchId by remember { mutableStateOf("") }
    var selectedTeamId by remember { mutableStateOf("") }
    var matchMenu by remember { mutableStateOf(false) }
    var teamMenu by remember { mutableStateOf(false) }
    var roomId by remember { mutableStateOf("") }
    var roomPassword by remember { mutableStateOf("") }

    LaunchedEffect(token) {
        matches = runCatching { SupabaseRepository.fetchRows("matches", "id,title,map_name") }.getOrDefault(emptyList())
        teams = runCatching { SupabaseRepository.fetchRows("teams", "id,name") }.getOrDefault(emptyList())
    }

    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            TextButton(onClick = onBack) { Text("← Back to app", color = Terracotta) }
            SectionTitle("Admin control room", "Private organizer tools • verified admin session")
        }
        item {
            Surface(color = Paper, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("1. Publish tournament", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = tournamentTitle, onValueChange = { tournamentTitle = it.take(80) }, label = { Text("Tournament name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = game, onValueChange = { game = it.take(40) }, label = { Text("Game") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = description, onValueChange = { description = it.take(500) }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                    Button(enabled = !busy && tournamentTitle.isNotBlank(), onClick = {
                        busy = true; error = null
                        scope.launch {
                            try {
                                SupabaseRepository.createTournament(token, tournamentTitle, game, description)
                                onInfo("Tournament published as upcoming.")
                                tournamentTitle = ""; description = ""
                            } catch (e: Exception) { error = e.message ?: "Could not publish tournament." }
                            finally { busy = false }
                        }
                    }, colors = ButtonDefaults.buttonColors(containerColor = Terracotta)) { Text(if (busy) "Saving…" else "Publish tournament") }
                }
            }
        }
        item {
            Surface(color = Paper, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("2. Add match schedule", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = tournamentId, onValueChange = { tournamentId = it.trim() }, label = { Text("Tournament UUID") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = matchTitle, onValueChange = { matchTitle = it.take(80) }, label = { Text("Match title") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = mapName, onValueChange = { mapName = it.take(40) }, label = { Text("Map") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = startsAt, onValueChange = { startsAt = it.take(35) }, label = { Text("Start time (ISO 8601, optional)") }, modifier = Modifier.fillMaxWidth())
                    Button(enabled = !busy && tournamentId.isNotBlank() && matchTitle.isNotBlank(), onClick = {
                        busy = true; error = null
                        scope.launch {
                            try {
                                SupabaseRepository.createMatch(token, tournamentId, matchTitle, mapName, startsAt)
                                onInfo("Match schedule added.")
                                matchTitle = ""; startsAt = ""
                            } catch (e: Exception) { error = e.message ?: "Could not add match." }
                            finally { busy = false }
                        }
                    }, colors = ButtonDefaults.buttonColors(containerColor = Terracotta)) { Text(if (busy) "Saving…" else "Add match") }
                }
            }
        }
        item {
            Surface(color = Paper, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("3. Publish announcement", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = announcementTitle, onValueChange = { announcementTitle = it.take(100) }, label = { Text("Announcement title") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = announcementBody, onValueChange = { announcementBody = it.take(1000) }, label = { Text("Message") }, modifier = Modifier.fillMaxWidth())
                    Button(enabled = !busy && announcementTitle.isNotBlank() && announcementBody.isNotBlank(), onClick = {
                        busy = true; error = null
                        scope.launch {
                            try {
                                SupabaseRepository.createAnnouncement(token, announcementTitle, announcementBody)
                                onInfo("Announcement published.")
                                announcementTitle = ""; announcementBody = ""
                            } catch (e: Exception) { error = e.message ?: "Could not publish announcement." }
                            finally { busy = false }
                        }
                    }, colors = ButtonDefaults.buttonColors(containerColor = Terracotta)) { Text(if (busy) "Publishing…" else "Publish announcement") }
                }
            }
        }
        item {
            var resultMatchId by remember { mutableStateOf("") }
            var resultTeamId by remember { mutableStateOf("") }
            var placement by remember { mutableStateOf("1") }
            var points by remember { mutableStateOf("0") }
            var kills by remember { mutableStateOf("0") }
            Surface(color = Paper, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("4. Publish verified result", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Box {
                        TextButton(onClick = { matchMenu = true }) { Text(matches.firstOrNull { it.optString("id") == resultMatchId }?.optString("title") ?: "Select match", color = Terracotta) }
                        DropdownMenu(expanded = matchMenu, onDismissRequest = { matchMenu = false }) {
                            matches.forEach { match ->
                                DropdownMenuItem(text = { Text(match.optString("title", "Match")) }, onClick = { resultMatchId = match.optString("id"); matchMenu = false })
                            }
                        }
                    }
                    Box {
                        TextButton(onClick = { teamMenu = true }) { Text(teams.firstOrNull { it.optString("id") == resultTeamId }?.optString("name") ?: "Select team", color = Terracotta) }
                        DropdownMenu(expanded = teamMenu, onDismissRequest = { teamMenu = false }) {
                            teams.forEach { team ->
                                DropdownMenuItem(text = { Text(team.optString("name", "Team")) }, onClick = { resultTeamId = team.optString("id"); teamMenu = false })
                            }
                        }
                    }
                    OutlinedTextField(value = placement, onValueChange = { placement = it.filter(Char::isDigit).take(3) }, label = { Text("Placement") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = points, onValueChange = { points = it.filter { ch -> ch.isDigit() || ch == '.' }.take(8) }, label = { Text("Points") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = kills, onValueChange = { kills = it.filter(Char::isDigit).take(3) }, label = { Text("Kills") }, modifier = Modifier.fillMaxWidth())
                    Button(enabled = !busy && resultMatchId.isNotBlank() && resultTeamId.isNotBlank(), onClick = {
                        busy = true; error = null
                        scope.launch {
                            try {
                                SupabaseRepository.createResult(token, resultMatchId, resultTeamId, placement.toIntOrNull() ?: 1, points.toDoubleOrNull() ?: 0.0, kills.toIntOrNull() ?: 0)
                                onInfo("Verified result published.")
                                resultMatchId = ""; resultTeamId = ""
                            } catch (e: Exception) { error = e.message ?: "Could not publish result." }
                            finally { busy = false }
                        }
                    }, colors = ButtonDefaults.buttonColors(containerColor = Terracotta)) { Text(if (busy) "Saving…" else "Publish result") }
                }
            }
        }
        item {
            Surface(color = Paper, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("5. Match room access", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Only approved team captains can read these details.", color = Muted, fontSize = 12.sp)
                    Box {
                        TextButton(onClick = { matchMenu = true }) { Text(matches.firstOrNull { it.optString("id") == selectedMatchId }?.optString("title") ?: "Select match", color = Terracotta) }
                        DropdownMenu(expanded = matchMenu, onDismissRequest = { matchMenu = false }) {
                            matches.forEach { match ->
                                DropdownMenuItem(text = { Text(match.optString("title", "Match")) }, onClick = { selectedMatchId = match.optString("id"); matchMenu = false })
                            }
                        }
                    }
                    OutlinedTextField(value = roomId, onValueChange = { roomId = it.take(80) }, label = { Text("Room ID") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = roomPassword, onValueChange = { roomPassword = it.take(80) }, label = { Text("Room password") }, modifier = Modifier.fillMaxWidth())
                    Button(enabled = !busy && selectedMatchId.isNotBlank() && roomId.isNotBlank(), onClick = {
                        busy = true; error = null
                        scope.launch {
                            try {
                                SupabaseRepository.saveMatchPrivateDetails(token, selectedMatchId, roomId, roomPassword)
                                onInfo("Private room details saved. Approved captains can access them.")
                                roomId = ""; roomPassword = ""
                            } catch (e: Exception) { error = e.message ?: "Could not save room details." }
                            finally { busy = false }
                        }
                    }, colors = ButtonDefaults.buttonColors(containerColor = Terracotta)) { Text(if (busy) "Saving…" else "Save room details") }
                }
            }
        }
        if (error != null) item { Text(error!!, color = Terracotta, fontSize = 12.sp) }
        item { Text("Admin permissions are enforced by Supabase Row Level Security. Keep your admin account private.", color = Muted, fontSize = 11.sp) }
        item { Footer() }
    }
}
