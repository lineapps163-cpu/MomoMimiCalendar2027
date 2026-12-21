package com.momomimi.calendar2027
import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.delay
import java.time.*
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val pink=Color(0xFFE77FA4); private val ink=Color(0xFF49343F); private val bg=Color(0xFFFFF8F5); private val blush=Color(0xFFFFE8EF); private val mint=Color(0xFFE6F4ED); private val gold=Color(0xFFFFF1D7); private val gray=Color(0xFF9A8790)
private val holidays=mapOf("2027-01-01" to "New Year's Day","2027-01-04" to "Independence Day","2027-01-08" to "Kayin New Year","2027-02-12" to "Union Day","2027-03-02" to "Peasants' Day","2027-03-22" to "Full Moon Day of Tabaung","2027-03-27" to "Armed Forces Day","2027-04-13" to "Thingyan Holiday","2027-04-14" to "Thingyan Holiday","2027-04-15" to "Thingyan Holiday","2027-04-16" to "Thingyan Holiday","2027-04-17" to "Myanmar New Year","2027-05-01" to "Labour Day","2027-05-20" to "Full Moon Day of Kasone","2027-07-18" to "Full Moon Day of Waso","2027-07-19" to "Martyrs' Day","2027-10-14" to "Thadingyut Holiday","2027-10-15" to "Thadingyut Holiday","2027-10-16" to "Thadingyut Holiday","2027-11-12" to "Tazaungdaing Holiday","2027-11-13" to "Full Moon Day of Tazaungdaing","2027-11-25" to "National Day","2027-12-25" to "Christmas Day","2027-12-28" to "Kayin New Year")
private val en=mapOf("subtitle" to "A little joy in every day","off" to "Days off","work" to "Work days","selected" to "Selected date","holiday" to "Public holiday","weekend" to "Weekend","working" to "Working day","save" to "Save a note","edit" to "Edit note","note" to "Your note","empty" to "No note saved for this day yet.","write" to "Write a memory or reminder…","saveBtn" to "Save","cancel" to "Cancel","settings" to "Settings","language" to "Language","sat" to "Treat Saturday as a day off","reminder" to "Reminder set for 9:00 AM on this date","year" to "Jump to year","go" to "Go","close" to "Close","loading" to "A lovely day is on its way…","all" to "Your lovely days","today" to "Today")
private val my=mapOf("subtitle" to "နေ့တိုင်းမှာ ပျော်ရွှင်မှုလေးတွေ","off" to "ပိတ်ရက်","work" to "အလုပ်ဖွင့်ရက်","selected" to "ရွေးထားသောနေ့","holiday" to "အများပြည်သူရုံးပိတ်ရက်","weekend" to "အပတ်စဉ်ပိတ်ရက်","working" to "ပုံမှန်အလုပ်ဖွင့်ရက်","save" to "မှတ်စုရေးရန်","edit" to "မှတ်စု ပြင်ရန်","note" to "သိမ်းထားသောမှတ်စု","empty" to "ဒီနေ့အတွက် မှတ်စုမရှိသေးပါ။","write" to "အမှတ်တရ သို့မဟုတ် သတိပေးချက်ရေးပါ…","saveBtn" to "သိမ်းမည်","cancel" to "မလုပ်တော့ပါ","settings" to "ဆက်တင်များ","language" to "ဘာသာစကား","sat" to "စနေနေ့ကို ပိတ်ရက်အဖြစ် သတ်မှတ်ရန်","reminder" to "ရွေးထားသောနေ့ မနက် ၉ နာရီတွင် အသိပေးမည်","year" to "ခုနှစ်သို့ သွားရန်","go" to "သွားမည်","close" to "ပိတ်မည်","loading" to "ပျော်ရွှင်စရာနေ့လေး ပြင်ဆင်နေပါတယ်…","all" to "နေ့ရက်တိုင်းကို လှပစွာ စီစဉ်ပါ","today" to "ယနေ့")
private val ja=mapOf("subtitle" to "毎日に小さな幸せを","off" to "休日","work" to "勤務日","selected" to "選択した日","holiday" to "祝日","weekend" to "週末休み","working" to "通常勤務日","save" to "メモを保存","edit" to "メモを編集","note" to "保存したメモ","empty" to "この日のメモはまだありません。","write" to "思い出やリマインダーを書く…","saveBtn" to "保存","cancel" to "キャンセル","settings" to "設定","language" to "言語","sat" to "土曜日を休日にする","reminder" to "この日の午前9時に通知します","year" to "年を指定","go" to "移動","close" to "閉じる","loading" to "素敵な一日を準備しています…","all" to "あなたの素敵な毎日","today" to "今日")
private fun t(l:String,k:String)=when(l){"my"->my[k];"ja"->ja[k];else->en[k]}?:k
private fun locale(l:String)=when(l){"my"->Locale.forLanguageTag("my-MM");"ja"->Locale.JAPAN;else->Locale.US}
private fun hname(date:LocalDate,l:String):String? {val n=holidays[date.toString()]?:return null;if(l=="my")return mapOf("New Year's Day" to "နှစ်သစ်ကူးနေ့","Independence Day" to "လွတ်လပ်ရေးနေ့","Kayin New Year" to "ကရင်နှစ်သစ်ကူးနေ့","Union Day" to "ပြည်ထောင်စုနေ့","Peasants' Day" to "တောင်သူလယ်သမားနေ့","Full Moon Day of Tabaung" to "တပေါင်းလပြည့်နေ့","Armed Forces Day" to "တပ်မတော်နေ့","Thingyan Holiday" to "သင်္ကြန်ပိတ်ရက်","Myanmar New Year" to "မြန်မာနှစ်ဆန်းတစ်ရက်နေ့","Labour Day" to "အလုပ်သမားနေ့","Full Moon Day of Kasone" to "ကဆုန်လပြည့်နေ့","Full Moon Day of Waso" to "ဝါဆိုလပြည့်နေ့","Martyrs' Day" to "အာဇာနည်နေ့","Thadingyut Holiday" to "သီတင်းကျွတ်ပိတ်ရက်","Tazaungdaing Holiday" to "တန်ဆောင်တိုင်ပိတ်ရက်","Full Moon Day of Tazaungdaing" to "တန်ဆောင်တိုင်လပြည့်နေ့","National Day" to "အမျိုးသားနေ့","Christmas Day" to "ခရစ္စမတ်နေ့")[n]?:n;if(l=="ja")return mapOf("New Year's Day" to "元日","Independence Day" to "独立記念日","Union Day" to "連邦記念日","Thingyan Holiday" to "水祭り休暇","Myanmar New Year" to "ミャンマー新年","Labour Day" to "メーデー","Martyrs' Day" to "殉難者の日","Christmas Day" to "クリスマス")[n]?:n;return n}

class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);makeChannel(this);setContent{CalendarApp()}}}
@Composable private fun CalendarApp(){
 val c=androidx.compose.ui.platform.LocalContext.current;val p=remember{c.getSharedPreferences("momo_mimi_calendar",Context.MODE_PRIVATE)}
 var lang by remember{mutableStateOf(p.getString("language","en")?:"en")};var loading by remember{mutableStateOf(true)};LaunchedEffect(Unit){delay(1500);loading=false}
 var month by remember{mutableStateOf(YearMonth.now())};var selected by remember{mutableStateOf(LocalDate.now())};var note by remember(selected){mutableStateOf(p.getString("note_"+selected.toString(),"")?:"")};var draft by remember{mutableStateOf("")}
 var noteDialog by remember{mutableStateOf(false)};var yearDialog by remember{mutableStateOf(false)};var yearText by remember{mutableStateOf(month.year.toString())};var settings by remember{mutableStateOf(false)}
 var sat by remember{mutableStateOf(p.getBoolean("saturday_off",true))}
 val ask=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){}
 val loc=locale(lang);val offCount=(1..month.lengthOfMonth()).count{val d=month.atDay(it);holidays.containsKey(d.toString())||d.dayOfWeek.value==7||(sat&&d.dayOfWeek.value==6)}
 val cells=buildList<Int?>{repeat(month.atDay(1).dayOfWeek.value-1){add(null)};for(d in 1..month.lengthOfMonth())add(d);while(size%7!=0)add(null)}
 val holiday=hname(selected,lang);val weekend=selected.dayOfWeek.value==7||(sat&&selected.dayOfWeek.value==6);val off=holiday!=null||weekend
 MaterialTheme(colorScheme=lightColorScheme(primary=pink,secondary=ink,background=bg)){Surface(Modifier.fillMaxSize(),color=bg){
 if(loading)Column(Modifier.fillMaxSize().padding(24.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
 Image(painterResource(R.drawable.momo_mimi_characters),null,Modifier.fillMaxWidth().height(300.dp),contentScale=ContentScale.Fit)
 Text("MOMO  ✦  MIMI",color=ink,fontSize=28.sp,fontWeight=FontWeight.Black);Text(t(lang,"loading"),color=gray)
 Spacer(Modifier.height(16.dp));LinearProgressIndicator(Modifier.width(140.dp).clip(CircleShape),color=pink,trackColor=blush)
 }else Column(Modifier.fillMaxSize().verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(17.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
 Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("MOMO & MIMI  /  CALENDAR",color=pink,fontSize=10.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=1.3.sp);Text(t(lang,"all"),color=ink,fontSize=26.sp,fontWeight=FontWeight.ExtraBold);Text(t(lang,"subtitle"),color=gray,fontSize=12.sp)}
 Surface(shape=RoundedCornerShape(15.dp),color=Color.White,modifier=Modifier.clickable{settings=true}){Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.Language,null,tint=pink);Spacer(Modifier.width(5.dp));Text(lang.uppercase(),color=ink,fontWeight=FontWeight.Bold)}}}
 Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){Summary(t(lang,"off"),offCount.toString(),"✿",blush,Color(0xFFC65D81),Modifier.weight(1f));Summary(t(lang,"work"),(month.lengthOfMonth()-offCount).toString(),"☀",mint,Color(0xFF4A9476),Modifier.weight(1f))}
 Card(shape=RoundedCornerShape(27.dp),colors=CardDefaults.cardColors(containerColor=Color.White),elevation=CardDefaults.cardElevation(5.dp)){Column(Modifier.padding(15.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
 Row(verticalAlignment=Alignment.CenterVertically){IconButton(onClick = {month=month.minusMonths(1);selected=month.atDay(1)}){Icon(Icons.Default.ChevronLeft,null,tint=ink)}
 Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally){Text(month.month.getDisplayName(TextStyle.FULL,loc),color=ink,fontSize=22.sp,fontWeight=FontWeight.ExtraBold);Text("${month.year}  ▾",color=pink,fontWeight=FontWeight.Bold,modifier=Modifier.clickable{yearText=month.year.toString();yearDialog=true}.padding(5.dp))}
 TextButton(onClick = {month=YearMonth.now();selected=LocalDate.now()},contentPadding=PaddingValues(horizontal=8.dp, vertical=4.dp)){Text(t(lang,"today"),fontSize=11.sp,color=pink,fontWeight=FontWeight.Bold)}
 IconButton(onClick = {month=month.plusMonths(1);selected=month.atDay(1)}){Icon(Icons.Default.ChevronRight,null,tint=ink)}}
 Row{val days=if(lang=="ja")listOf("月","火","水","木","金","土","日")else if(lang=="my")listOf("တနင်္လာ","အင်္ဂါ","ဗုဒ္ဓဟူး","ကြာ","သော","စနေ","တနင်္ဂနွေ")else listOf("Mon","Tue","Wed","Thu","Fri","Sat","Sun");days.forEachIndexed{i,s->Text(s,Modifier.weight(1f),textAlign=TextAlign.Center,fontSize=if(lang=="my")8.sp else 10.sp,color=if(i>4)pink else gray,fontWeight=FontWeight.Bold)}}
 LazyVerticalGrid(columns=GridCells.Fixed(7),modifier=Modifier.height((cells.size/7*47).dp),userScrollEnabled=false,verticalArrangement=Arrangement.spacedBy(4.dp),horizontalArrangement=Arrangement.spacedBy(3.dp)){items(cells){d->if(d==null)Box(Modifier.height(43.dp))else{val date=month.atDay(d);val h=holidays.containsKey(date.toString());val w=date.dayOfWeek.value==7||(sat&&date.dayOfWeek.value==6);val active=date==selected;val saved=(p.getString("note_"+date.toString(),"")?:"").isNotBlank();Box(Modifier.fillMaxWidth().height(43.dp).clip(RoundedCornerShape(12.dp)).background(if(active)pink else if(h)gold else if(w)blush else Color(0xFFFDFBFA)).clickable{selected=date},contentAlignment=Alignment.Center){Column(horizontalAlignment=Alignment.CenterHorizontally){Text(d.toString(),color=if(active)Color.White else ink,fontWeight=if(active)FontWeight.ExtraBold else FontWeight.Medium);Row(horizontalArrangement=Arrangement.spacedBy(2.dp)){if(h)Box(Modifier.size(4.dp).clip(CircleShape).background(if(active)Color.White else Color(0xFFE1A34B)));if(saved)Box(Modifier.size(4.dp).clip(CircleShape).background(if(active)Color.White else pink))}}}}}}
 Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){Dot(gold,if(lang=="my")"ပိတ်ရက်" else if(lang=="ja")"祝日" else "Holiday");Dot(blush,if(lang=="my")"စနေ/တနင်္ဂနွေ" else if(lang=="ja")"週末" else "Weekend");Dot(pink,if(lang=="my")"မှတ်စု" else if(lang=="ja")"メモ" else "Note")}}}
 Card(shape=RoundedCornerShape(24.dp),colors=CardDefaults.cardColors(containerColor=if(off)blush else mint)){Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
 Text(t(lang,"selected").uppercase(),color=gray,fontSize=10.sp,fontWeight=FontWeight.Bold);Text(selected.format(DateTimeFormatter.ofPattern("d MMMM yyyy",loc)),color=ink,fontSize=20.sp,fontWeight=FontWeight.ExtraBold);Text(selected.dayOfWeek.getDisplayName(TextStyle.FULL,loc),color=gray,fontSize=12.sp)
 Text(holiday?:if(weekend)t(lang,"weekend")else t(lang,"working"),color=ink,fontWeight=FontWeight.SemiBold)
 HorizontalDivider(color=ink.copy(alpha=.08f));Text(t(lang,"note"),color=gray,fontSize=11.sp,fontWeight=FontWeight.Bold)
 if(note.isBlank())Text(t(lang,"empty"),color=gray,fontSize=13.sp)else Text(note,color=ink,fontSize=14.sp,lineHeight=21.sp)
 Button(onClick = {draft=note;noteDialog=true},modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(14.dp),colors=ButtonDefaults.buttonColors(containerColor=pink)){Icon(if(note.isBlank())Icons.Default.Add else Icons.Default.Edit,null);Spacer(Modifier.width(6.dp));Text(if(note.isBlank())t(lang,"save")else t(lang,"edit"))}
 if(note.isNotBlank())Text(t(lang,"reminder"),color=gray,fontSize=10.sp)
 }}
 Text(if(lang=="my") "Momo 🧸  Mimi 🎀  •  နေ့တိုင်းကို ပျော်ရွှင်စေပါ" else if(lang=="ja") "Momo 🧸  Mimi 🎀  •  毎日を素敵に" else "Momo 🧸  Mimi 🎀  •  Make every day lovely",Modifier.fillMaxWidth(),textAlign=TextAlign.Center,color=gray,fontSize=11.sp)
 }}
 if(yearDialog)AlertDialog(onDismissRequest = {yearDialog=false},title = {Text(t(lang,"year"))},text = {OutlinedTextField(value=yearText,onValueChange = {yearText=it.filter(Char::isDigit).take(4)},singleLine=true)},confirmButton = {TextButton(onClick = {yearText.toIntOrNull()?.takeIf{it in 1..9999}?.let{month=YearMonth.of(it,month.monthValue);selected=month.atDay(1)};yearDialog=false}){Text(t(lang,"go"))}},dismissButton = {TextButton(onClick = {yearDialog=false}){Text(t(lang,"cancel"))}})
 if(noteDialog)AlertDialog(onDismissRequest = {noteDialog=false},title = {Text(t(lang,"note"))},text = {OutlinedTextField(value=draft,onValueChange = {draft=it},placeholder = {Text(t(lang,"write"))},minLines=4)},confirmButton = {TextButton(onClick = {
 p.edit().putString("note_"+selected.toString(),draft.trim()).apply();note=draft.trim()
 if(note.isNotBlank()){val time=selected.atTime(9,0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();val fire=if(time>System.currentTimeMillis())time else if(selected==LocalDate.now())System.currentTimeMillis()+5000 else 0L;if(fire>0)schedule(c,selected.toString(),note,fire);if(Build.VERSION.SDK_INT>=33&&c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)ask.launch(Manifest.permission.POST_NOTIFICATIONS)}else cancel(c,selected.toString())
 noteDialog=false}){Text(t(lang,"saveBtn"))}},dismissButton = {TextButton(onClick = {noteDialog=false}){Text(t(lang,"cancel"))}})
 if(settings)AlertDialog(onDismissRequest = {settings=false},title = {Text(t(lang,"settings"))},text = {Column(verticalArrangement=Arrangement.spacedBy(8.dp)){Text(t(lang,"language"),fontWeight=FontWeight.Bold);listOf("en" to "English","ja" to "日本語","my" to "မြန်မာ").forEach{(code,label)->Row(Modifier.fillMaxWidth().clickable{lang=code;p.edit().putString("language",code).apply()}.padding(7.dp),verticalAlignment=Alignment.CenterVertically){RadioButton(selected=lang==code,onClick = {lang=code;p.edit().putString("language",code).apply()});Text(label,color=ink)}};HorizontalDivider();Row(verticalAlignment=Alignment.CenterVertically){Text(t(lang,"sat"),Modifier.weight(1f),fontSize=12.sp);Switch(checked=sat,onCheckedChange = {sat=it;p.edit().putBoolean("saturday_off",it).apply()})}}},confirmButton = {TextButton(onClick = {settings=false}){Text(t(lang,"close"))}})
 }
}
@Composable private fun Summary(label:String,value:String,mark:String,color:Color,fg:Color,mod:Modifier){Card(mod,shape=RoundedCornerShape(21.dp),colors=CardDefaults.cardColors(containerColor=color)){Column(Modifier.padding(14.dp)){Text(mark,color=fg,fontSize=18.sp);Text(value,color=fg,fontSize=28.sp,fontWeight=FontWeight.ExtraBold);Text(label,color=ink,fontSize=12.sp,fontWeight=FontWeight.SemiBold)}}}
@Composable private fun Dot(color:Color,label:String){Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)){Box(Modifier.size(7.dp).clip(CircleShape).background(color));Text(label,color=gray,fontSize=9.sp)}}
private const val CHANNEL="momo_note_reminders"
private fun makeChannel(c:Context){if(Build.VERSION.SDK_INT>=26)c.getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(CHANNEL,"Momo & Mimi reminders",NotificationManager.IMPORTANCE_DEFAULT))}
private fun schedule(c:Context,date:String,note:String,time:Long){val i=Intent(c,NoteReminderReceiver::class.java).putExtra("date",date).putExtra("note",note);val pi=PendingIntent.getBroadcast(c,date.hashCode(),i,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE);c.getSystemService(AlarmManager::class.java).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,time,pi)}
private fun cancel(c:Context,date:String){val pi=PendingIntent.getBroadcast(c,date.hashCode(),Intent(c,NoteReminderReceiver::class.java),PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE);if(pi!=null)c.getSystemService(AlarmManager::class.java).cancel(pi)}
class NoteReminderReceiver:BroadcastReceiver(){override fun onReceive(c:Context,i:Intent){makeChannel(c);val date=i.getStringExtra("date")?:return;val note=i.getStringExtra("note")?:return;if(Build.VERSION.SDK_INT>=33&&c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)return;val n=NotificationCompat.Builder(c,CHANNEL).setSmallIcon(R.drawable.app_icon).setContentTitle("Momo & Mimi • $date").setContentText(note).setStyle(NotificationCompat.BigTextStyle().bigText(note)).setAutoCancel(true).build();NotificationManagerCompat.from(c).notify(date.hashCode(),n)}}
