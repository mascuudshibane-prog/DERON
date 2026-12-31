package com.deron.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

private val Bg = Color(0xFF080B13)
private val Panel = Color(0xFF111827)
private val Cyan = Color(0xFF20DDF5)
private val Purple = Color(0xFF8B5CF6)
private val Muted = Color(0xFF9AA8BC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val api = DeronApi(this)
        setContent { DeronApp(api) }
    }
}

@Composable
fun DeronApp(api: DeronApi) {
    var signedIn by remember { mutableStateOf(api.token() != null) }
    var tab by remember { mutableStateOf("Home") }
    var user by remember { mutableStateOf(JSONObject()) }
    var communities by remember { mutableStateOf(JSONArray()) }
    var posts by remember { mutableStateOf(JSONArray()) }
    var messages by remember { mutableStateOf(JSONArray()) }
    var friends by remember { mutableStateOf(JSONArray()) }
    var busy by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf("") }
    var refresh by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    fun loadAll() {
        scope.launch {
            busy = true
            try {
                val loaded = withContext(Dispatchers.IO) {
                    val me = api.me()
                    val c = api.communities()
                    val p = api.posts()
                    val m = api.messages()
                    val f = api.friends()
                    arrayOf(me, c, p, m, f)
                }
                user = loaded[0] as JSONObject
                communities = loaded[1] as JSONArray
                posts = loaded[2] as JSONArray
                messages = loaded[3] as JSONArray
                friends = loaded[4] as JSONArray
                notice = "Connected to DERON SERVER"
            } catch (e: Exception) { notice = e.message ?: "Could not connect to server" }
            busy = false
        }
    }
    LaunchedEffect(signedIn, refresh) { if (signedIn) loadAll() }

    MaterialTheme(colorScheme = darkColorScheme(background = Bg, surface = Panel, primary = Cyan, secondary = Purple, onBackground = Color.White, onSurface = Color.White)) {
        if (!signedIn) {
            AuthScreen(api, onSignedIn = { signedIn = true; refresh++ }, onNotice = { notice = it })
        } else {
            Scaffold(containerColor = Bg, bottomBar = {
                NavigationBar(containerColor = Color(0xFF0D1320)) {
                    listOf(Triple("Home", Icons.Default.Home, "Home"), Triple("Explore", Icons.Default.Explore, "Explore"), Triple("Chats", Icons.Default.ChatBubbleOutline, "Chats"), Triple("Profile", Icons.Default.PersonOutline, "Profile")).forEach { (label, icon, route) ->
                        NavigationBarItem(selected = tab == route, onClick = { tab = route }, icon = { Icon(icon, null) }, label = { Text(label) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Cyan, selectedTextColor = Cyan, indicatorColor = Color(0xFF173044), unselectedIconColor = Muted, unselectedTextColor = Muted))
                    }
                }
            }) { padding ->
                Column(Modifier.fillMaxSize().padding(padding)) {
                    AppHeader(user.optString("username", "Member"), busy, onRefresh = { refresh++ })
                    if (notice.isNotBlank()) Text(notice, color = if (notice.startsWith("Connected")) Cyan else Color(0xFFFF9C9C), fontSize = 11.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp))
                    when (tab) {
                        "Home" -> HomeScreen(posts, communities, onPost = { body -> scope.launch { try { withContext(Dispatchers.IO) { api.sendPost(body) }; notice = "Post published"; refresh++ } catch (e: Exception) { notice = e.message ?: "Post failed" } } })
                        "Explore" -> ExploreScreen(communities)
                        "Chats" -> ChatsScreen(messages, user, api, onNotice = { notice = it; refresh++ })
                        else -> ProfileScreen(user, friends, api, onLogout = { api.logout(); signedIn = false; user = JSONObject() }, onFriend = { id -> scope.launch { try { withContext(Dispatchers.IO) { api.sendFriendRequest(id) }; notice = "Friend request sent"; refresh++ } catch (e: Exception) { notice = e.message ?: "Request failed" } } }, onSaveUrl = { url -> api.saveBaseUrl(url); notice = "Server URL saved. Re-login to test." })
                    }
                }
            }
        }
    }
}

@Composable
private fun AppHeader(username: String, busy: Boolean, onRefresh: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("DERON", fontSize = 23.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp, color = Color.White)
            Text("Connected as @$username", color = Muted, fontSize = 11.sp)
        }
        if (busy) CircularProgressIndicator(Modifier.size(22.dp), color = Cyan, strokeWidth = 2.dp)
        else Text("SYNC", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clip(CircleShape).border(1.dp, Cyan.copy(.5f), CircleShape).clickable { onRefresh() }.padding(horizontal = 14.dp, vertical = 8.dp))
    }
}

@Composable
private fun AuthScreen(api: DeronApi, onSignedIn: () -> Unit, onNotice: (String) -> Unit) {
    var register by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var server by remember { mutableStateOf(api.baseUrl()) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().background(Bg).padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("DERON", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Black, letterSpacing = 4.sp)
        Text("Your world. Your people.", color = Cyan, fontSize = 14.sp)
        Spacer(Modifier.height(26.dp))
        Text(if (register) "Create your account" else "Welcome back", fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        if (register) DarkField(username, { username = it }, "Username")
        DarkField(email, { email = it }, "Email", KeyboardType.Email)
        OutlinedTextField(password, { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation(), colors = fieldColors())
        Spacer(Modifier.height(10.dp))
        DarkField(server, { server = it }, "Server URL (default: http://127.0.0.1:8000)")
        Spacer(Modifier.height(16.dp))
        Button(onClick = {
            scope.launch {
                busy = true
                try {
                    api.saveBaseUrl(server)
                    withContext(Dispatchers.IO) {
                        if (register) api.register(username, email, password)
                        val result = api.login(email, password)
                        api.saveToken(result.getString("token"))
                    }
                    onNotice(if (register) "Account created and signed in" else "Signed in")
                    onSignedIn()
                } catch (e: Exception) { onNotice(e.message ?: "Sign in failed") }
                busy = false
            }
        }, enabled = !busy && email.isNotBlank() && password.isNotBlank() && (!register || username.length >= 3), modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Color(0xFF07111B))) {
            if (busy) CircularProgressIndicator(Modifier.size(18.dp), color = Color.Black) else Text(if (register) "CREATE ACCOUNT" else "SIGN IN", fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = { register = !register }) { Text(if (register) "Already have an account? Sign in" else "New to DERON? Create account", color = Cyan) }
        Text("Use the same server URL where DERON SERVER is running.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun DarkField(value: String, onValue: (String) -> Unit, label: String, keyboard: KeyboardType = KeyboardType.Text) {
    OutlinedTextField(value, onValue, label = { Text(label) }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = keyboard), colors = fieldColors())
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(focusedBorderColor = Cyan, unfocusedBorderColor = Color(0xFF344256), focusedLabelColor = Cyan, unfocusedLabelColor = Muted, focusedTextColor = Color.White, unfocusedTextColor = Color.White, cursorColor = Cyan)

@Composable
private fun HomeScreen(posts: JSONArray, communities: JSONArray, onPost: (String) -> Unit) {
    var draft by remember { mutableStateOf("") }
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Brush.linearGradient(listOf(Color(0xFF123A57), Color(0xFF25174C), Panel))).padding(20.dp)) {
                Column {
                    Text("WELCOME TO DERON", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp)); Text("Your world. Your people.", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text("Communities and updates synced from your server.", color = Muted, fontSize = 12.sp)
                }
            }
        }
        item { SectionTitle("Share an update")
            OutlinedTextField(draft, { draft = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Write something...") }, colors = fieldColors(), minLines = 2)
            Button(onClick = { onPost(draft); draft = "" }, enabled = draft.isNotBlank(), colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Bg)) { Text("Publish post") }
        }
        item { SectionTitle("Communities (${communities.length()})") }
        items((0 until communities.length()).map { communities.optJSONObject(it) ?: JSONObject() }) { c -> CommunityCard(c) }
        item { SectionTitle("Latest activity") }
        items((0 until posts.length()).map { posts.optJSONObject(it) ?: JSONObject() }) { p -> PostCard(p) }
        if (posts.length() == 0) item { EmptyPanel("No posts yet", "Your community feed will appear here when members publish updates.") }
    }
}

@Composable
private fun ExploreScreen(communities: JSONArray) {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SectionTitle("Explore communities"); Text("Live community directory from DERON SERVER", color = Muted, fontSize = 12.sp) }
        items((0 until communities.length()).map { communities.optJSONObject(it) ?: JSONObject() }) { CommunityCard(it) }
        if (communities.length() == 0) item { EmptyPanel("No communities yet", "The owner can create communities from the browser Admin Panel.") }
    }
}

@Composable
private fun ChatsScreen(messages: JSONArray, user: JSONObject, api: DeronApi, onNotice: (String) -> Unit) {
    var receiver by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        SectionTitle("Private messages")
        Text("Messages are stored on your DERON server. Enter the recipient user ID to start a conversation.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(10.dp))
        DarkField(receiver, { receiver = it }, "Recipient user ID")
        OutlinedTextField(body, { body = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Write a message") }, colors = fieldColors())
        Button(onClick = { scope.launch { try { withContext(Dispatchers.IO) { api.sendMessage(receiver, body) }; body = ""; onNotice("Message sent") } catch (e: Exception) { onNotice(e.message ?: "Message failed") } } }, enabled = receiver.isNotBlank() && body.isNotBlank(), colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Bg)) { Text("Send message") }
        Spacer(Modifier.height(12.dp)); SectionTitle("Inbox")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items((0 until messages.length()).map { messages.optJSONObject(it) ?: JSONObject() }) { m ->
                Surface(color = Panel, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) { Text("From: ${m.optString("sender_id")}", color = Cyan, fontSize = 11.sp); Text(m.optString("body"), color = Color.White); Text("${m.optLong("created_at")}", color = Muted, fontSize = 10.sp) }
                }
            }
            if (messages.length() == 0) item { EmptyPanel("No messages", "Your received and sent messages will appear here.") }
        }
    }
}

@Composable
private fun ProfileScreen(user: JSONObject, friends: JSONArray, api: DeronApi, onLogout: () -> Unit, onFriend: (String) -> Unit, onSaveUrl: (String) -> Unit) {
    var friendId by remember { mutableStateOf("") }
    var server by remember { mutableStateOf(api.baseUrl()) }
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            SectionTitle("Your profile")
            Surface(color = Panel, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp)) {
                    Text("@${user.optString("username")}", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(user.optString("email"), color = Muted)
                    Text("Role: ${user.optString("role", "user")} ${user.optString("title")}", color = Cyan)
                    Text("Coins: ${user.optInt("coins")}", color = Color.White)
                    Text(if (user.optBoolean("dplus_active")) "D+ ACTIVE" else "D+ not active", color = if (user.optBoolean("dplus_active")) Cyan else Muted)
                }
            }
        }
        item { SectionTitle("Friends"); DarkField(friendId, { friendId = it }, "User ID to add"); Button(onClick = { onFriend(friendId); friendId = "" }, enabled = friendId.isNotBlank(), colors = ButtonDefaults.buttonColors(containerColor = Purple)) { Text("Send friend request") }; Text("Friend requests: ${friends.length()}", color = Muted) }
        item { SectionTitle("Server connection"); DarkField(server, { server = it }, "API base URL"); Button(onClick = { onSaveUrl(server) }, colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Bg)) { Text("Save server URL") } }
        item { OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("SIGN OUT", color = Color(0xFFFF8C8C)) } }
    }
}

@Composable
private fun CommunityCard(c: JSONObject) {
    Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(Color(0xFF1A3145)), contentAlignment = Alignment.Center) { Text("D", color = Cyan, fontWeight = FontWeight.Black, fontSize = 20.sp) }
            Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) { Text(c.optString("name", "Community"), fontWeight = FontWeight.Bold); Text(c.optString("description"), color = Muted, fontSize = 12.sp) }
            if (c.optInt("pinned") == 1) Text("PIN", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PostCard(p: JSONObject) {
    Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(15.dp)) { Text("@${p.optString("username", "DERON member")}", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 12.sp); Spacer(Modifier.height(6.dp)); Text(p.optString("body"), color = Color.White); Text("DERON COMMUNITY", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 8.dp)) }
    }
}

@Composable
private fun SectionTitle(title: String) { Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(vertical = 4.dp)) }

@Composable
private fun EmptyPanel(title: String, description: String) {
    Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) { Column(Modifier.padding(20.dp)) { Text(title, fontWeight = FontWeight.Bold); Text(description, color = Muted, fontSize = 12.sp) } }
}
