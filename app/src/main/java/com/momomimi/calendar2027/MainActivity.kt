package com.momomimi.calendar2027

import android.os.Bundle
import androidx.compose.ui.platform.LocalContext
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private val Cream = Color(0xFFFFF8F1)
private val Cocoa = Color(0xFF57372D)
private val Pink = Color(0xFFF18BAA)
private val SoftPink = Color(0xFFFFE4EC)
private val Muted = Color(0xFF9A8179)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MomoMimiCalendar() }
    }
}

@Composable
fun MomoMimiCalendar() {
    var isLoading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1800)
        isLoading = false
    }
    var month by remember { mutableStateOf(YearMonth.of(2027, 1)) }
    var selected by remember { mutableStateOf(LocalDate.of(2027, 1, 1)) }
    val context = LocalContext.current
    val preferences = remember { context.getSharedPreferences("calendar_notes_2027", android.content.Context.MODE_PRIVATE) }
    var note by remember(selected) { mutableStateOf(preferences.getString(selected.toString(), "") ?: "") }
    var showNote by remember { mutableStateOf(false) }

    MaterialTheme(colorScheme = lightColorScheme(primary = Pink, secondary = Cocoa, background = Cream)) {
        Surface(Modifier.fillMaxSize(), color = Cream) {
            if (isLoading) {
                LoadingScreen()
            } else Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Momo & Mimi", fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, color = Cocoa)
                        Text("A little calendar full of lovely days", color = Muted, fontSize = 12.sp)
                    }
                    Surface(color = SoftPink, shape = CircleShape) {
                        Text("2027", Modifier.padding(horizontal = 15.dp, vertical = 9.dp), color = Cocoa, fontWeight = FontWeight.Bold)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CharacterTile("Momo", "Your gentle bear", "🧸", Modifier.weight(1f))
                    CharacterTile("Mimi", "Your lovely bear", "🎀", Modifier.weight(1f))
                }
                Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (month.monthValue > 1) month = month.minusMonths(1) }) {
                                Icon(Icons.Default.ChevronLeft, contentDescription = "Previous month", tint = Cocoa)
                            }
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(month.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH), fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Cocoa)
                                Text("2027", color = Muted, fontSize = 12.sp)
                            }
                            IconButton(onClick = { if (month.monthValue < 12) month = month.plusMonths(1) }) {
                                Icon(Icons.Default.ChevronRight, contentDescription = "Next month", tint = Cocoa)
                            }
                        }
                        Row {
                            listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach {
                                Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, color = Muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        val cells = buildList<Int?> {
                            repeat(month.atDay(1).dayOfWeek.value - 1) { add(null) }
                            for (d in 1..month.lengthOfMonth()) add(d)
                        }
                        LazyVerticalGrid(columns = GridCells.Fixed(7), modifier = Modifier.height(225.dp), userScrollEnabled = false, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            items(cells) { day ->
                                if (day == null) Box(Modifier.aspectRatio(1f)) else {
                                    val date = month.atDay(day)
                                    val active = selected == date
                                    Box(Modifier.aspectRatio(1f).clip(CircleShape).background(if (active) Pink else Color.Transparent).clickable { selected = date }, contentAlignment = Alignment.Center) {
                                        Text(day.toString(), color = if (active) Color.White else Cocoa, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
                                    }
                                }
                            }
                        }
                    }
                }
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = SoftPink)) {
                    Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("YOUR SELECTED DAY", color = Muted, fontSize = 10.sp)
                            Text(selected.dayOfMonth.toString() + " " + selected.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH), color = Cocoa, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text(if (preferences.contains(selected.toString())) "Saved memory ♥" else "2027 · Add a little memory", color = Muted, fontSize = 11.sp)
                        }
                        FilledTonalButton(onClick = { showNote = true }, colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color.White)) {
                            Icon(Icons.Default.EditNote, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Add note")
                        }
                    }
                }
                Text("🐻  Momo and Mimi wish you a happy day!", color = Cocoa, fontSize = 12.sp)
            }
        }
    }
    if (showNote) AlertDialog(
        onDismissRequest = { showNote = false },
        title = { Text("A note for " + selected.toString()) },
        text = { OutlinedTextField(value = note, onValueChange = { note = it }, placeholder = { Text("Write a little memory...") }, minLines = 3) },
        confirmButton = { TextButton(onClick = { preferences.edit().putString(selected.toString(), note).apply(); showNote = false }) { Text("Save") } },
        dismissButton = { TextButton(onClick = { showNote = false }) { Text("Close") } }
    )
}

@Composable
private fun CharacterTile(name: String, caption: String, emoji: String, modifier: Modifier = Modifier) {
    Card(modifier.height(112.dp), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.fillMaxSize().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(62.dp).clip(RoundedCornerShape(16.dp)).background(SoftPink), contentAlignment = Alignment.Center) {
                Text(emoji, fontSize = 38.sp)
            }
            Spacer(Modifier.width(8.dp))
            Column {
                Text(name, color = Cocoa, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(caption, color = Muted, fontSize = 10.sp)
            }
        }
    }
}


@Composable
private fun LoadingScreen() {
    Column(
        modifier = Modifier.fillMaxSize().background(Cream).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(22.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("🧸", fontSize = 76.sp)
            Text("🎀", fontSize = 76.sp)
        }
        Spacer(Modifier.height(24.dp))
        Text("Momo & Mimi", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Cocoa)
        Spacer(Modifier.height(8.dp))
        Text("Getting your lovely days ready...", fontSize = 13.sp, color = Muted)
        Spacer(Modifier.height(28.dp))
        CircularProgressIndicator(color = Pink, strokeWidth = 3.dp)
    }
}
