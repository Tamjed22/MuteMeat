package com.mutemate.smartsilence

import android.app.TimePickerDialog
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings as AndroidSettings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AlarmNotifications.createChannel(this)
        ScheduleStore.load(this).forEach { Scheduler.refresh(this, it) }
        Scheduler.applyCurrentMode(this)
        AlarmScheduler.restore(this)
        setContent { MuteMateApp() }
    }

    override fun onResume() {
        super.onResume()
        ScheduleStore.load(this).forEach { Scheduler.refresh(this, it) }
        Scheduler.applyCurrentMode(this)
        AlarmScheduler.restore(this)
    }
}

private val brand = Color(0xFF315BCE)
private val dayLabels = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

fun tr(language: String, key: String): String {
    val en = mapOf(
        "schedules" to "Schedules", "alarm" to "Alarm", "settings" to "Settings", "mySchedules" to "My schedules",
        "subtitle" to "Automatically manage your phone's sound mode", "noSchedules" to "No schedules yet. Tap + to add one.",
        "start" to "Start", "end" to "End", "addSchedule" to "Add schedule", "editSchedule" to "Edit schedule",
        "name" to "Schedule name", "soundMode" to "Sound mode", "silent" to "Silent", "vibrate" to "Vibrate",
        "days" to "Repeat on", "save" to "Save", "cancel" to "Cancel", "delete" to "Delete", "language" to "Language",
        "theme" to "Theme", "dark" to "Dark theme", "light" to "Light theme", "system" to "System default",
        "permissions" to "Do Not Disturb access", "permissionDetail" to "Required to change Silent mode automatically",
        "exactAlarm" to "Exact alarm access", "exactDetail" to "Allow schedules to run at the selected time",
        "about" to "About MuteMate", "version" to "Version 1.1.0", "aboutApp" to "About the app", "aboutCreator" to "About the creator", "creatorText" to "Created by Tamjid. MuteMate is designed to help you manage your phone’s sound mode automatically with schedules, so you can focus, rest, and avoid interruptions.", "appText" to "MuteMate is a smart Android app that automatically switches your phone between Silent, Vibrate, and Normal (Ring) according to the schedules you create. You control the schedule, days, and sound mode.", "permissionIntro" to "Allow the permissions below so MuteMate can run schedules reliably.", "done" to "Done", "alarmTitle" to "Daily alarm",
        "alarmDetail" to "Choose a time and turn on the alarm", "alarmOn" to "Alarm enabled", "changeTime" to "Change time",
        "stopAlarm" to "Stop alarm", "permissionNeeded" to "Permission required",
        "permissionMessage" to "Allow Do Not Disturb access in Android settings, then enable your schedule again.",
        "ok" to "OK", "everyDay" to "Every day", "selectedDays" to "Selected days", "deleteConfirm" to "Delete this schedule?",
        "normalRestore" to "When a schedule ends, your phone returns to Ring mode.", "alarmNotification" to "MuteMate alarm", "ringing" to "Your alarm is ringing", "notifications" to "Notifications", "notificationDetail" to "Allow alarm notifications", "mon" to "Mon", "tue" to "Tue", "wed" to "Wed", "thu" to "Thu", "fri" to "Fri", "sat" to "Sat", "sun" to "Sun"
    )
    val bn = mapOf(
        "schedules" to "সময়সূচি", "alarm" to "অ্যালার্ম", "settings" to "সেটিংস", "mySchedules" to "আমার সময়সূচি",
        "subtitle" to "ফোনের সাউন্ড মোড স্বয়ংক্রিয়ভাবে নিয়ন্ত্রণ করুন", "noSchedules" to "এখনো কোনো সময়সূচি নেই। + চাপ দিয়ে যোগ করুন।",
        "start" to "শুরু", "end" to "শেষ", "addSchedule" to "নতুন সময়সূচি", "editSchedule" to "সময় সম্পাদনা",
        "name" to "সময়সূচির নাম", "soundMode" to "সাউন্ড মোড", "silent" to "সাইলেন্ট", "vibrate" to "ভাইব্রেট",
        "days" to "যে দিনগুলোতে চলবে", "save" to "সংরক্ষণ", "cancel" to "বাতিল", "delete" to "মুছুন", "language" to "ভাষা",
        "theme" to "থিম", "dark" to "ডার্ক থিম", "light" to "লাইট থিম", "system" to "সিস্টেম ডিফল্ট",
        "permissions" to "Do Not Disturb অনুমতি", "permissionDetail" to "স্বয়ংক্রিয় সাইলেন্ট মোডের জন্য প্রয়োজন",
        "exactAlarm" to "Exact Alarm অনুমতি", "exactDetail" to "নির্ধারিত সময়ে চালানোর অনুমতি দিন",
        "about" to "MuteMate সম্পর্কে", "version" to "ভার্সন ১.১.০", "aboutApp" to "অ্যাপ সম্পর্কে", "aboutCreator" to "নির্মাতা সম্পর্কে", "creatorText" to "নির্মাতা: Tamjid। MuteMate এমনভাবে তৈরি, যাতে সময়সূচি অনুযায়ী ফোনের সাউন্ড মোড স্বয়ংক্রিয়ভাবে নিয়ন্ত্রণ করে কাজে মনোযোগ ও বিশ্রামে সহায়তা করে।", "appText" to "MuteMate একটি স্মার্ট Android অ্যাপ। আপনার তৈরি সময়সূচি অনুযায়ী এটি ফোনকে Silent, Vibrate ও Normal (Ring) মোডে পরিবর্তন করে। সময়, দিন ও মোড আপনি নিজেই নির্ধারণ করবেন।", "permissionIntro" to "সময়সূচি নির্ভরযোগ্যভাবে চালাতে নিচের অনুমতিগুলো দিন।", "done" to "সম্পন্ন", "alarmTitle" to "প্রতিদিনের অ্যালার্ম",
        "alarmDetail" to "সময় নির্বাচন করে অ্যালার্ম চালু করুন", "alarmOn" to "অ্যালার্ম চালু", "changeTime" to "সময় পরিবর্তন",
        "stopAlarm" to "অ্যালার্ম বন্ধ", "permissionNeeded" to "অনুমতি প্রয়োজন",
        "permissionMessage" to "Android Settings থেকে Do Not Disturb অনুমতি দিন, তারপর সময়সূচি আবার চালু করুন।",
        "ok" to "ঠিক আছে", "everyDay" to "প্রতিদিন", "selectedDays" to "নির্বাচিত দিন", "deleteConfirm" to "এই সময়সূচিটি মুছে ফেলবেন?",
        "normalRestore" to "সময় শেষ হলে ফোন Ring মোডে ফিরে যাবে।", "alarmNotification" to "MuteMate অ্যালার্ম", "ringing" to "আপনার অ্যালার্ম বাজছে", "notifications" to "নোটিফিকেশন", "notificationDetail" to "অ্যালার্মের নোটিফিকেশন চালু করুন", "mon" to "সোম", "tue" to "মঙ্গল", "wed" to "বুধ", "thu" to "বৃহঃ", "fri" to "শুক্র", "sat" to "শনি", "sun" to "রবি"
    )
    val ar = mapOf(
        "schedules" to "الجداول", "alarm" to "المنبه", "settings" to "الإعدادات", "mySchedules" to "جداولي",
        "subtitle" to "تحكم تلقائي في وضع الصوت", "noSchedules" to "لا توجد جداول. اضغط + للإضافة.",
        "start" to "البداية", "end" to "النهاية", "addSchedule" to "إضافة جدول", "editSchedule" to "تعديل الجدول",
        "name" to "اسم الجدول", "soundMode" to "وضع الصوت", "silent" to "صامت", "vibrate" to "اهتزاز",
        "days" to "التكرار في", "save" to "حفظ", "cancel" to "إلغاء", "delete" to "حذف", "language" to "اللغة",
        "theme" to "المظهر", "dark" to "الوضع الداكن", "light" to "الوضع الفاتح", "system" to "إعداد النظام",
        "permissions" to "إذن عدم الإزعاج", "permissionDetail" to "مطلوب لتفعيل الوضع الصامت تلقائياً",
        "exactAlarm" to "إذن المنبه الدقيق", "exactDetail" to "السماح بتشغيل الجداول في الوقت المحدد",
        "about" to "حول MuteMate", "version" to "الإصدار 1.1.0", "aboutApp" to "حول التطبيق", "aboutCreator" to "حول المطور", "creatorText" to "تم إنشاء التطبيق بواسطة Tamjid. يساعدك MuteMate على إدارة وضع صوت الهاتف تلقائياً وفق الجداول التي تحددها.", "appText" to "MuteMate تطبيق Android ذكي يبدّل الهاتف تلقائياً بين الصامت والاهتزاز والرنين وفق الجداول والأيام التي تختارها.", "permissionIntro" to "اسمح بالأذونات التالية لكي تعمل الجداول بشكل موثوق.", "done" to "تم", "alarmTitle" to "منبه يومي",
        "alarmDetail" to "اختر الوقت وقم بتفعيل المنبه", "alarmOn" to "تفعيل المنبه", "changeTime" to "تغيير الوقت",
        "stopAlarm" to "إيقاف المنبه", "permissionNeeded" to "الإذن مطلوب",
        "permissionMessage" to "اسمح بإذن عدم الإزعاج من إعدادات Android ثم فعّل الجدول مرة أخرى.",
        "ok" to "حسناً", "everyDay" to "كل يوم", "selectedDays" to "الأيام المحددة", "deleteConfirm" to "هل تريد حذف هذا الجدول؟",
        "normalRestore" to "عند انتهاء الجدول سيعود الهاتف إلى وضع الرنين.", "alarmNotification" to "منبه MuteMate", "ringing" to "المنبه يرن الآن", "notifications" to "الإشعارات", "notificationDetail" to "السماح بإشعارات المنبه", "mon" to "الإثنين", "tue" to "الثلاثاء", "wed" to "الأربعاء", "thu" to "الخميس", "fri" to "الجمعة", "sat" to "السبت", "sun" to "الأحد"
    )
    return when (language) { "বাংলা" -> bn[key] ?: en[key] ?: key; "العربية" -> ar[key] ?: en[key] ?: key; else -> en[key] ?: key }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MuteMateApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("mutemate_ui", 0) }
    var schedules by remember { mutableStateOf(ScheduleStore.load(context).toList()) }
    var language by remember { mutableStateOf(prefs.getString("language", "English") ?: "English") }
    var theme by remember { mutableStateOf(prefs.getString("theme", "System") ?: "System") }
    var page by remember { mutableIntStateOf(0) }
    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<SilentSchedule?>(null) }
    var showLanguage by remember { mutableStateOf(false) }
    var showTheme by remember { mutableStateOf(false) }
    var permissionDialog by remember { mutableStateOf(false) }\n    var showAbout by remember { mutableStateOf(false) }\n    var showFirstRunPermissions by remember { mutableStateOf(!prefs.getBoolean("permissions_intro_seen", false)) }
    var deleteTarget by remember { mutableStateOf<SilentSchedule?>(null) }
    val dark = when (theme) { "Dark" -> true; "Light" -> false; else -> androidx.compose.foundation.isSystemInDarkTheme() }
    val bg = if (dark) Color(0xFF101827) else Color(0xFFF3F5FA)
    val surface = if (dark) Color(0xFF1D293B) else Color.White
    val ink = if (dark) Color.White else Color(0xFF17243B)
    val sub = if (dark) Color(0xFFB5C0D1) else Color(0xFF697586)
    fun saveList(list: List<SilentSchedule>) {
        schedules = list
        ScheduleStore.save(context, list)
        list.forEach { Scheduler.refresh(context, it) }
        Scheduler.applyCurrentMode(context, restoreNormalWhenNone = true)
    }
    MaterialTheme(colorScheme = if (dark) darkColorScheme(primary = Color(0xFF8DAAFF), background = bg, surface = surface) else lightColorScheme(primary = brand, background = bg, surface = surface)) {
      CompositionLocalProvider(LocalLayoutDirection provides if (language == "العربية") LayoutDirection.Rtl else LayoutDirection.Ltr) {
        Scaffold(containerColor = bg, topBar = {
            TopAppBar(title = { Text("MuteMate", color = ink, fontWeight = FontWeight.Bold) }, actions = {
                Icon(if (page == 0) Icons.Default.VolumeOff else if (page == 1) Icons.Default.Alarm else Icons.Default.Settings, null, tint = brand, modifier = Modifier.padding(end = 16.dp))
            }, colors = TopAppBarDefaults.topAppBarColors(containerColor = bg))
        }, bottomBar = {
            NavigationBar(containerColor = surface) {
                NavigationBarItem(selected = page == 0, onClick = { page = 0 }, icon = { Icon(Icons.Default.VolumeOff, null) }, label = { Text(tr(language, "schedules")) })
                NavigationBarItem(selected = page == 1, onClick = { page = 1 }, icon = { Icon(Icons.Default.Alarm, null) }, label = { Text(tr(language, "alarm")) })
                NavigationBarItem(selected = page == 2, onClick = { page = 2 }, icon = { Icon(Icons.Default.Settings, null) }, label = { Text(tr(language, "settings")) })
            }
        }) { padding ->
            Box(Modifier.fillMaxSize().padding(padding).pointerInput(page) {
                var drag = 0f
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, amount -> drag += amount },
                    onDragEnd = {
                        if (drag > 80f) page = (page + 1).coerceAtMost(2)
                        else if (drag < -80f) page = (page - 1).coerceAtLeast(0)
                        drag = 0f
                    }
                )
            }) {
                when (page) {
                    0 -> SchedulePage(schedules, surface, ink, sub, language,
                        onAdd = { editing = null; showEditor = true }, onEdit = { editing = it; showEditor = true },
                        onToggle = { item, enabled ->
                            if (enabled && !Scheduler.hasDndAccess(context)) permissionDialog = true
                            else if (enabled && !Scheduler.hasExactAlarmAccess(context)) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) context.startActivity(Intent(AndroidSettings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")))
                            } else saveList(schedules.map { if (it.id == item.id) it.copy(enabled = enabled) else it })
                        }, onDelete = { deleteTarget = it })
                    1 -> AlarmPage(surface, ink, sub, language)
                    else -> SettingsPage(surface, ink, sub, language, theme,
                        onLanguage = { showLanguage = true }, onTheme = { showTheme = true },
                        onDnd = { context.startActivity(Intent(AndroidSettings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)) },
                        onExact = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) context.startActivity(Intent(AndroidSettings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")))
                        }, onNotifications = {
                            if (Build.VERSION.SDK_INT >= 33) context.requestNotificationPermissionCompat()
                            else context.startActivity(Intent(AndroidSettings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(AndroidSettings.EXTRA_APP_PACKAGE, context.packageName))
                        }, onAbout = { showAbout = true })
                }
            }
        }
        if (showEditor) ScheduleEditor(editing, language, onDismiss = { showEditor = false }, onSave = { item ->
            val list = if (editing == null) schedules + item else schedules.map { if (it.id == item.id) item else it }
            saveList(list); showEditor = false
        })
        if (showLanguage) ChoiceDialog(tr(language, "language"), listOf("English", "বাংলা", "العربية"), language, { language = it; prefs.edit().putString("language", it).apply(); showLanguage = false }, { showLanguage = false })
        if (showTheme) ChoiceDialog(tr(language, "theme"), listOf("System", "Light", "Dark"), theme, { theme = it; prefs.edit().putString("theme", it).apply(); showTheme = false }, { showTheme = false })
        if (showFirstRunPermissions) AlertDialog(
            onDismissRequest = { showFirstRunPermissions = false; prefs.edit().putBoolean("permissions_intro_seen", true).apply() },
            title = { Text("MuteMate permissions") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(tr(language, "permissionIntro"))
                OutlinedButton(onClick = { context.startActivity(Intent(AndroidSettings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)) }, modifier = Modifier.fillMaxWidth()) { Text(tr(language, "permissions")) }
                OutlinedButton(onClick = { if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) context.startActivity(Intent(AndroidSettings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}"))) }, modifier = Modifier.fillMaxWidth()) { Text(tr(language, "exactAlarm")) }
                OutlinedButton(onClick = { if (Build.VERSION.SDK_INT >= 33) context.requestNotificationPermissionCompat() }, modifier = Modifier.fillMaxWidth()) { Text(tr(language, "notifications")) }
            } },
            confirmButton = { TextButton(onClick = { showFirstRunPermissions = false; prefs.edit().putBoolean("permissions_intro_seen", true).apply() }) { Text(tr(language, "done")) } }
        )
        if (showAbout) AlertDialog(
            onDismissRequest = { showAbout = false },
            title = { Text("MuteMate") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(tr(language, "aboutApp"), fontWeight = FontWeight.Bold)
                Text(tr(language, "appText"))
                Text(tr(language, "aboutCreator"), fontWeight = FontWeight.Bold)
                Text(tr(language, "creatorText"))
                Text("Version 1.1.0", color = sub)
            } },
            confirmButton = { TextButton(onClick = { showAbout = false }) { Text("OK") } }
        )
        if (permissionDialog) AlertDialog(onDismissRequest = { permissionDialog = false }, title = { Text(tr(language, "permissionNeeded")) }, text = { Text(tr(language, "permissionMessage")) }, confirmButton = { TextButton(onClick = { permissionDialog = false; context.startActivity(Intent(AndroidSettings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)) }) { Text(tr(language, "ok")) } }, dismissButton = { TextButton(onClick = { permissionDialog = false }) { Text(tr(language, "cancel")) } })
        deleteTarget?.let { target -> AlertDialog(onDismissRequest = { deleteTarget = null }, title = { Text(tr(language, "delete")) }, text = { Text(tr(language, "deleteConfirm")) }, confirmButton = { TextButton(onClick = { Scheduler.cancel(context, target.id, true); Scheduler.cancel(context, target.id, false); saveList(schedules.filterNot { it.id == target.id }); deleteTarget = null }) { Text(tr(language, "delete")) } }, dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text(tr(language, "cancel")) } }) }
      }
    }
}

@Composable
private fun SchedulePage(items: List<SilentSchedule>, surface: Color, ink: Color, sub: Color, language: String,
                         onAdd: () -> Unit, onEdit: (SilentSchedule) -> Unit, onToggle: (SilentSchedule, Boolean) -> Unit, onDelete: (SilentSchedule) -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 12.dp)) {
            Text(tr(language, "mySchedules"), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = ink)
            Text(tr(language, "subtitle"), color = sub, fontSize = 13.sp)
            Spacer(Modifier.height(16.dp))
            if (items.isEmpty()) Text(tr(language, "noSchedules"), color = sub)
            LazyColumn(contentPadding = PaddingValues(bottom = 90.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                items(items, key = { it.id }) { item ->
                    Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth(0.92f)) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(item.name, color = ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                    Text(if (item.mode == "SILENT") tr(language, "silent") else tr(language, "vibrate"), color = brand, fontSize = 12.sp)
                                }
                                Switch(checked = item.enabled, onCheckedChange = { onToggle(item, it) })
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column { Text(tr(language, "start"), color = sub, fontSize = 11.sp); Text(formatTime(item.startMinutes), color = ink, fontSize = 23.sp, fontWeight = FontWeight.SemiBold) }
                                Text("→", color = sub, fontSize = 22.sp)
                                Column { Text(tr(language, "end"), color = sub, fontSize = 11.sp); Text(formatTime(item.endMinutes), color = ink, fontSize = 23.sp, fontWeight = FontWeight.SemiBold) }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(item.days.sorted().joinToString(" • ") { tr(language, listOf("mon", "tue", "wed", "thu", "fri", "sat", "sun")[it - 1]) }, color = sub, fontSize = 12.sp)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                IconButton(onClick = { onEdit(item) }) { Icon(Icons.Default.Edit, "Edit", tint = brand) }
                                IconButton(onClick = { onDelete(item) }) { Icon(Icons.Default.Delete, "Delete", tint = Color(0xFFE05A5A)) }
                            }
                        }
                    }
                    }
                }
            }
        }
        FloatingActionButton(onClick = onAdd, containerColor = brand, contentColor = Color.White, modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)) { Icon(Icons.Default.Add, "Add schedule") }
    }
}

private fun formatTime(minutes: Int) = String.format("%02d:%02d", minutes / 60, minutes % 60)

@Composable
private fun ScheduleEditor(existing: SilentSchedule?, language: String, onDismiss: () -> Unit, onSave: (SilentSchedule) -> Unit) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var start by remember { mutableIntStateOf(existing?.startMinutes ?: 9 * 60) }
    var end by remember { mutableIntStateOf(existing?.endMinutes ?: 10 * 60) }
    var mode by remember { mutableStateOf(existing?.mode ?: "SILENT") }
    var days by remember { mutableStateOf(existing?.days ?: setOf(1, 2, 3, 4, 5)) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(tr(language, if (existing == null) "addSchedule" else "editSchedule")) }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.heightIn(max = 520.dp)) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(tr(language, "name")) }, singleLine = true)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { pickTime(context, start) { start = it } }, modifier = Modifier.weight(1f)) { Text("${tr(language, "start")}: ${formatTime(start)}") }
                OutlinedButton(onClick = { pickTime(context, end) { end = it } }, modifier = Modifier.weight(1f)) { Text("${tr(language, "end")}: ${formatTime(end)}") }
            }
            Text(tr(language, "soundMode"), fontWeight = FontWeight.SemiBold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = mode == "SILENT", onClick = { mode = "SILENT" }); Text(tr(language, "silent"))
                Spacer(Modifier.width(12.dp)); RadioButton(selected = mode == "VIBRATE", onClick = { mode = "VIBRATE" }); Text(tr(language, "vibrate"))
            }
            Text(tr(language, "days"), fontWeight = FontWeight.SemiBold)
            Column(Modifier.fillMaxWidth().heightIn(max = 190.dp).verticalScroll(rememberScrollState())) {
                dayLabels.forEachIndexed { index, day ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = (index + 1) in days, onCheckedChange = { checked -> days = if (checked) days + (index + 1) else days - (index + 1) })
                        Text(when (language) { "বাংলা" -> listOf("সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার", "রবিবার")[index]; "العربية" -> listOf("الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت", "الأحد")[index]; else -> day })
                    }
                }
            }
        }
    }, confirmButton = { TextButton(enabled = name.isNotBlank() && days.isNotEmpty(), onClick = {
        onSave(SilentSchedule(existing?.id ?: System.currentTimeMillis(), name.trim(), start, end, mode, days, existing?.enabled ?: true))
    }) { Text(tr(language, "save")) } }, dismissButton = { TextButton(onClick = onDismiss) { Text(tr(language, "cancel")) } })
}

private fun pickTime(context: android.content.Context, current: Int, onPick: (Int) -> Unit) {
    TimePickerDialog(context, { _, h, m -> onPick(h * 60 + m) }, current / 60, current % 60, true).show()
}

@Composable
private fun AlarmPage(surface: Color, ink: Color, sub: Color, language: String) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("mutemate_alarm", 0) }
    var enabled by remember { mutableStateOf(prefs.getBoolean("enabled", false)) }
    var alarmMinutes by remember { mutableIntStateOf(prefs.getInt("minutes", 7 * 60)) }
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text(tr(language, "alarmTitle"), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = ink)
        Text(tr(language, "alarmDetail"), color = sub)
        Spacer(Modifier.height(20.dp))
        Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Alarm, null, tint = brand, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(12.dp))
                Text(formatTime(alarmMinutes), fontSize = 42.sp, color = ink, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = { pickTime(context, alarmMinutes) { alarmMinutes = it; prefs.edit().putInt("minutes", it).apply(); if (enabled) AlarmScheduler.schedule(context, it) } }) { Text(tr(language, "changeTime")) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tr(language, "alarmOn"), color = ink)
                    Spacer(Modifier.width(12.dp))
                    Switch(checked = enabled, onCheckedChange = { requested ->
                        if (requested && !Scheduler.hasExactAlarmAccess(context)) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) context.startActivity(Intent(AndroidSettings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")))
                        } else {
                            enabled = requested
                            prefs.edit().putBoolean("enabled", requested).apply()
                            if (requested) AlarmScheduler.schedule(context, alarmMinutes) else AlarmScheduler.cancel(context)
                        }
                    })
                }
            }
        }
    }
}

@Composable
private fun SettingsPage(surface: Color, ink: Color, sub: Color, language: String, theme: String,
                         onLanguage: () -> Unit, onTheme: () -> Unit, onDnd: () -> Unit, onExact: () -> Unit, onNotifications: () -> Unit, onAbout: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Text(tr(language, "settings"), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = ink)
        Spacer(Modifier.height(14.dp))
        Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(18.dp)) {
            Column {
                SettingsRow(Icons.Default.Language, tr(language, "language"), language, onLanguage, ink, sub)
                HorizontalDivider()
                SettingsRow(Icons.Default.Settings, tr(language, "theme"), when (theme) { "Dark" -> tr(language, "dark"); "Light" -> tr(language, "light"); else -> tr(language, "system") }, onTheme, ink, sub)
                HorizontalDivider()
                SettingsRow(Icons.Default.VolumeOff, tr(language, "permissions"), tr(language, "permissionDetail"), onDnd, ink, sub)
                HorizontalDivider()
                SettingsRow(Icons.Default.Alarm, tr(language, "exactAlarm"), tr(language, "exactDetail"), onExact, ink, sub)
                HorizontalDivider()
                SettingsRow(Icons.Default.Alarm, tr(language, "notifications"), tr(language, "notificationDetail"), onNotifications, ink, sub)
                HorizontalDivider()
                SettingsRow(Icons.Default.Settings, tr(language, "about"), tr(language, "version"), onAbout, ink, sub)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(tr(language, "normalRestore"), color = sub, fontSize = 12.sp)
    }
}

@Composable
private fun SettingsRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, detail: String, onClick: () -> Unit, ink: Color, sub: Color) {
    TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 5.dp)) {
        Icon(icon, null, tint = brand)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.Start) { Text(title, color = ink, fontWeight = FontWeight.Medium); Text(detail, color = sub, fontSize = 12.sp) }
    }
}

@Composable
private fun ChoiceDialog(title: String, choices: List<String>, selected: String, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text(title) }, text = {
        Column { choices.forEach { choice -> Row(verticalAlignment = Alignment.CenterVertically) { RadioButton(selected = selected == choice, onClick = { onSelect(choice) }); Text(choice) } } }
    }, confirmButton = { TextButton(onClick = onDismiss) { Text("OK") } })
}

private fun android.content.Context.requestNotificationPermissionCompat() {
    if (Build.VERSION.SDK_INT >= 33 && this is ComponentActivity) {
        requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 301)
    }
}
