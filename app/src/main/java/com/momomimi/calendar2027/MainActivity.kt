package com.momomimi.calendar2027

import android.os.Bundle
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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

private val Cream = Color(0xFFFFF7F2)
private val Cocoa = Color(0xFF50352F)
private val Pink = Color(0xFFEA83A5)
private val SoftPink = Color(0xFFFFE5ED)
private val Muted = Color(0xFF9B817B)
private val Green = Color(0xFF4D987A)
private val SoftGreen = Color(0xFFE4F4EC)
private val Red = Color(0xFFD66C76)
private val SoftRed = Color(0xFFFFE9E9)

private val holidays2027 = mapOf(
 "2027-01-01" to "နှစ်သစ်ကူးနေ့", "2027-01-04" to "လွတ်လပ်ရေးနေ့",
 "2027-01-08" to "ကရင်နှစ်သစ်ကူးနေ့", "2027-02-12" to "ပြည်ထောင်စုနေ့",
 "2027-03-02" to "တောင်သူလယ်သမားနေ့", "2027-03-22" to "တပေါင်းလပြည့်နေ့",
 "2027-03-27" to "တပ်မတော်နေ့", "2027-04-13" to "သင်္ကြန်ပိတ်ရက်",
 "2027-04-14" to "သင်္ကြန်ပိတ်ရက်", "2027-04-15" to "သင်္ကြန်ပိတ်ရက်",
 "2027-04-16" to "သင်္ကြန်ပိတ်ရက်", "2027-04-17" to "မြန်မာနှစ်ဆန်းတစ်ရက်နေ့",
 "2027-05-01" to "အလုပ်သမားနေ့", "2027-05-20" to "ကဆုန်လပြည့်နေ့",
 "2027-07-18" to "ဝါဆိုလပြည့်နေ့", "2027-07-19" to "အာဇာနည်နေ့",
 "2027-10-14" to "သီတင်းကျွတ်ပိတ်ရက်", "2027-10-15" to "သီတင်းကျွတ်ပိတ်ရက်",
 "2027-10-16" to "သီတင်းကျွတ်ပိတ်ရက်", "2027-11-12" to "တန်ဆောင်တိုင်ကာလ",
 "2027-11-13" to "တန်ဆောင်တိုင်လပြည့်နေ့", "2027-11-25" to "အမျိုးသားနေ့",
 "2027-12-25" to "ခရစ္စမတ်နေ့", "2027-12-28" to "ကရင်နှစ်သစ်ကူးနေ့"
)

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  setContent { MomoMimiCalendar() }
 }
}

@Composable
fun MomoMimiCalendar() {
 var loading by remember { mutableStateOf(true) }
 LaunchedEffect(Unit) { delay(1400); loading = false }
 val ctx = androidx.compose.ui.platform.LocalContext.current
 val prefs = remember { ctx.getSharedPreferences("momo_mimi_calendar", android.content.Context.MODE_PRIVATE) }
 var month by remember { mutableStateOf(YearMonth.now()) }
 var selected by remember { mutableStateOf(LocalDate.now()) }
 var yearDialog by remember { mutableStateOf(false) }
 var yearInput by remember { mutableStateOf(month.year.toString()) }
 var noteDialog by remember { mutableStateOf(false) }
 var settings by remember { mutableStateOf(false) }
 var saturdayOff by remember { mutableStateOf(prefs.getBoolean("saturday_off", true)) }
 var note by remember(selected) { mutableStateOf(prefs.getString("note_" + selected.toString(), "") ?: "") }

 val holiday = holidays2027[selected.toString()]
 val weekend = selected.dayOfWeek.value == 7 || (saturdayOff && selected.dayOfWeek.value == 6)
 val off = holiday != null || weekend
 val count = month.lengthOfMonth()
 val holidayDays = (1..count).count { holidays2027.containsKey(month.atDay(it).toString()) }
 val weekendDays = (1..count).count {
  val d = month.atDay(it).dayOfWeek.value
  d == 7 || (saturdayOff && d == 6)
 }
 val offCount = (1..count).count {
  val date = month.atDay(it)
  holidays2027.containsKey(date.toString()) || date.dayOfWeek.value == 7 || (saturdayOff && date.dayOfWeek.value == 6)
 }
 val cells = buildList<Int?> {
  repeat(month.atDay(1).dayOfWeek.value - 1) { add(null) }
  for (d in 1..count) add(d)
  while (size % 7 != 0) add(null)
 }

 MaterialTheme(colorScheme = lightColorScheme(primary = Pink, secondary = Cocoa, background = Cream)) {
  Surface(Modifier.fillMaxSize(), color = Cream) {
   if (loading) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
     Text("🧸     🎀", fontSize = 68.sp); Spacer(Modifier.height(18.dp))
     Text("Momo & Mimi", color = Cocoa, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
     Text("Your lovely days are getting ready...", color = Muted)
     Spacer(Modifier.height(22.dp)); CircularProgressIndicator(color = Pink)
    }
   } else Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
     Column(Modifier.weight(1f)) {
      Text("MOMO & MIMI  •  SMART CALENDAR", color = Pink, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
      Text("Your lovely days", color = Cocoa, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
      Text("နေ့ရက်တိုင်းကို အမှတ်တရဖြစ်စေဖို့", color = Muted, fontSize = 12.sp)
     }
     Surface(shape = CircleShape, color = SoftPink, modifier = Modifier.clickable { settings = true }) {
      Text("⚙️", Modifier.padding(13.dp), fontSize = 22.sp)
     }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
     Card(Modifier.weight(1f), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = SoftRed)) {
      Column(Modifier.padding(14.dp)) { Text("ဒီလ ပိတ်ရက်", color = Cocoa, fontSize = 11.sp); Text(offCount.toString(), color = Red, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold); Text("OFF DAYS", color = Muted, fontSize = 9.sp) }
     }
     Card(Modifier.weight(1f), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = SoftGreen)) {
      Column(Modifier.padding(14.dp)) { Text("ဒီလ ဖွင့်ရက်", color = Cocoa, fontSize = 11.sp); Text((count-offCount).toString(), color = Green, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold); Text("WORK DAYS", color = Muted, fontSize = 9.sp) }
     }
    }
    Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(3.dp)) {
     Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
       IconButton(onClick = { month = month.minusMonths(1); selected = month.atDay(1) }) { Icon(Icons.Default.ChevronLeft, null, tint = Cocoa) }
       Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(month.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH), color = Cocoa, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(month.year.toString() + "  ▾", color = Pink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold,
         modifier = Modifier.clip(RoundedCornerShape(9.dp)).clickable { yearInput = month.year.toString(); yearDialog = true }.padding(5.dp))
       }
       IconButton(onClick = { month = month.plusMonths(1); selected = month.atDay(1) }) { Icon(Icons.Default.ChevronRight, null, tint = Cocoa) }
      }
      Text("နှစ်ကိုနှိပ်ပြီး အရင်နှစ်၊ နောက်နှစ်ကို တိုက်ရိုက်ရွေးနိုင်ပါတယ်", color = Muted, fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
      Row { listOf("Mon","Tue","Wed","Thu","Fri","Sat","Sun").forEachIndexed { i, s ->
       Text(s, Modifier.weight(1f), textAlign = TextAlign.Center, color = if (i > 4) Red else Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
      } }
      LazyVerticalGrid(columns = GridCells.Fixed(7), modifier = Modifier.height((cells.size / 7 * 46).dp), userScrollEnabled = false, verticalArrangement = Arrangement.spacedBy(4.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
       items(cells) { day ->
        if (day == null) Box(Modifier.height(43.dp)) else {
         val date = month.atDay(day)
         val h = holidays2027[date.toString()]
         val w = date.dayOfWeek.value == 7 || (saturdayOff && date.dayOfWeek.value == 6)
         val active = date == selected
         val bg = when { active -> Pink; h != null -> SoftRed; w -> SoftPink; else -> Color.Transparent }
         Box(Modifier.fillMaxWidth().height(43.dp).clip(RoundedCornerShape(12.dp)).background(bg).clickable { selected = date }, contentAlignment = Alignment.Center) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
           Text(day.toString(), color = if (active) Color.White else if (h != null || w) Red else Cocoa, fontSize = 14.sp, fontWeight = if (active || h != null) FontWeight.Bold else FontWeight.Medium)
           if (h != null) Box(Modifier.size(4.dp).clip(CircleShape).background(if (active) Color.White else Red))
          }
         }
        }
       }
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
       Legend(SoftRed, "ရုံးပိတ်ရက်"); Legend(SoftPink, "အပတ်စဉ်ပိတ်"); Legend(SoftGreen, "ဖွင့်ရက်")
      }
     }
    }
    Card(shape = RoundedCornerShape(23.dp), colors = CardDefaults.cardColors(containerColor = if (off) SoftRed else SoftGreen)) {
     Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
       Column(Modifier.weight(1f)) {
        Text("ရွေးချယ်ထားသောနေ့", color = Muted, fontSize = 11.sp)
        Text(selected.dayOfMonth.toString() + " " + selected.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + selected.year, color = Cocoa, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Text(selected.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH), color = Muted, fontSize = 12.sp)
       }
       Text(if (off) "ပိတ်ရက်" else "ဖွင့်ရက်", color = if (off) Red else Green, fontWeight = FontWeight.Bold)
      }
      Text(holiday ?: if (weekend) "အပတ်စဉ်ပိတ်ရက်" else "ပုံမှန်အလုပ်ဖွင့်ရက်", color = Cocoa, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
      FilledTonalButton(onClick = { noteDialog = true }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color.White)) {
       Icon(Icons.Default.EditNote, null); Spacer(Modifier.width(6.dp)); Text("ဒီနေ့အတွက် မှတ်စုရေးရန်")
      }
     }
    }
    Text("🐻 Momo & Mimi — Make every day lovely!", color = Cocoa, fontSize = 12.sp)
    Text("* 2027 အတွက် ရရှိထားသော ပိတ်ရက်စာရင်းကိုသာ အမည်တပ်ထားသည်။ အခြားနှစ်များတွင် စနေ/တနင်္ဂနွေ စည်းမျဉ်းကို ပြသသည်။", color = Muted, fontSize = 10.sp)
   }
  }
 }
 if (yearDialog) AlertDialog(onDismissRequest = { yearDialog = false }, title = { Text("နှစ်ရွေးချယ်ရန်") },
  text = { OutlinedTextField(value = yearInput, onValueChange = { yearInput = it.filter(Char::isDigit).take(4) }, label = { Text("ဥပမာ 1990 / 2027 / 2035") }, singleLine = true) },
  confirmButton = { TextButton(onClick = { val y = yearInput.toIntOrNull(); if (y != null && y in 1..9999) { month = YearMonth.of(y, month.monthValue); selected = month.atDay(1) }; yearDialog = false }) { Text("သွားမယ်") } },
  dismissButton = { TextButton(onClick = { yearDialog = false }) { Text("မလုပ်တော့ပါ") } })
 if (noteDialog) AlertDialog(onDismissRequest = { noteDialog = false }, title = { Text(selected.toString() + " အတွက် မှတ်စု") },
  text = { OutlinedTextField(value = note, onValueChange = { note = it }, placeholder = { Text("ဒီနေ့အတွက် မှတ်စုရေးပါ...") }, minLines = 3) },
  confirmButton = { TextButton(onClick = { prefs.edit().putString("note_" + selected.toString(), note).apply(); noteDialog = false }) { Text("သိမ်းမယ်") } },
  dismissButton = { TextButton(onClick = { noteDialog = false }) { Text("ပိတ်မယ်") } })
 if (settings) AlertDialog(onDismissRequest = { settings = false }, title = { Text("Calendar Settings") },
  text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
   Text("စနေနေ့ကို အပတ်စဉ်ပိတ်ရက် သတ်မှတ်မလား?")
   Row(verticalAlignment = Alignment.CenterVertically) { Text(if (saturdayOff) "စနေ၊ တနင်္ဂနွေ ပိတ်" else "တနင်္ဂနွေ ပိတ်သာ", Modifier.weight(1f)); Switch(checked = saturdayOff, onCheckedChange = { saturdayOff = it; prefs.edit().putBoolean("saturday_off", it).apply() }) }
  } }, confirmButton = { TextButton(onClick = { settings = false }) { Text("ပြီးပါပြီ") } })
}

@Composable
private fun Legend(color: Color, label: String) {
 Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(end = 6.dp)) {
  Box(Modifier.size(8.dp).clip(CircleShape).background(color)); Text(label, color = Muted, fontSize = 9.sp, maxLines = 1)
 }
}
