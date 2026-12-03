package ir.zoomjo.najoom.ui

import android.Manifest
import android.app.Activity
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import ir.zoomjo.najoom.R
import ir.zoomjo.najoom.calendar.CalendarDay
import ir.zoomjo.najoom.calendar.PersianCalendarUtils
import ir.zoomjo.najoom.data.CalendarEvent
import ir.zoomjo.najoom.data.EventRules
import ir.zoomjo.najoom.data.EventStore
import ir.zoomjo.najoom.reminders.ReminderScheduler
import ir.zoomjo.najoom.widgets.WidgetUpdater
import java.util.UUID

private val Cream = Color(0xFFF5EBDD)
private val Background = Color(0xFFFAF7F1)
private val Paper = Color(0xFFFFFEFB)
private val Orange = Color(0xFFD97932)
private val OrangeContainer = Color(0xFFF8E5D2)
private val Ink = Color(0xFF342D27)
private val Muted = Color(0xFF81766D)
private val DividerTone = Color(0xFFECE4DA)

private val Vazirmatn = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_bold, FontWeight.Bold)
)

private data class Destination(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)
private val destinations = listOf(
    Destination("تقویم", Icons.Rounded.CalendarMonth),
    Destination("برنامه‌ها", Icons.Rounded.EventNote),
    Destination("یادآورها", Icons.Rounded.NotificationsActive),
    Destination("تنظیمات", Icons.Rounded.Settings)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NajoomApp() {
    val context = LocalContext.current
    val activity = context as? Activity
    val store = remember { EventStore(context) }
    val events = remember { mutableStateListOf<CalendarEvent>().apply { addAll(store.load()) } }
    var selectedTab by remember { mutableIntStateOf(0) }
    var monthOffset by remember { mutableIntStateOf(0) }
    var selectedDate by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var darkMode by remember { mutableStateOf(store.getDarkMode()) }
    var textScale by remember { mutableFloatStateOf(store.getTextScale()) }
    var editorVisible by remember { mutableStateOf(false) }
    var editorTarget by remember { mutableStateOf<CalendarEvent?>(null) }
    var notificationEnabled by remember { mutableStateOf(notificationsEnabled(context)) }

    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationEnabled = notificationsEnabled(context)
        if (granted || notificationEnabled) {
            events.filter { it.reminderEnabled }.forEach { ReminderScheduler.schedule(context, it) }
            Toast.makeText(context, "یادآورها فعال شدند.", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "برای نمایش یادآورها، اجازه اعلان را از تنظیمات فعال کن.", Toast.LENGTH_LONG).show()
        }
        WidgetUpdater.updateAll(context)
    }

    val lifecycleHost = context as? ComponentActivity
    DisposableEffect(lifecycleHost) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationEnabled = notificationsEnabled(context)
                if (notificationEnabled) {
                    events.filter { it.reminderEnabled }.forEach { ReminderScheduler.schedule(context, it) }
                }
                WidgetUpdater.updateAll(context)
            }
        }
        lifecycleHost?.lifecycle?.addObserver(observer)
        onDispose { lifecycleHost?.lifecycle?.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        events.filter { it.reminderEnabled }.forEach { ReminderScheduler.schedule(context, it) }
        WidgetUpdater.updateAll(context)
    }

    val darkBackground = Color(0xFF1E1C1A)
    val darkPaper = Color(0xFF2A2723)
    val darkInk = Color(0xFFF4EEE7)
    val darkMuted = Color(0xFFB8AA9C)
    val colorScheme = if (darkMode) {
        darkColorScheme(
            primary = Color(0xFFF0A15C),
            onPrimary = Color(0xFF281A10),
            primaryContainer = Color(0xFF553820),
            onPrimaryContainer = Color(0xFFFFE1C5),
            background = darkBackground,
            surface = darkPaper,
            onSurface = darkInk,
            secondary = Color(0xFFF0A15C),
            outline = Color(0xFF51483F)
        )
    } else {
        lightColorScheme(
            primary = Orange,
            onPrimary = Color.White,
            primaryContainer = OrangeContainer,
            onPrimaryContainer = Color(0xFF542B10),
            background = Background,
            surface = Paper,
            onSurface = Ink,
            secondary = Orange,
            outline = DividerTone
        )
    }
    val appBackground = if (darkMode) darkBackground else Background
    val cardColor = if (darkMode) darkPaper else Paper
    val textColor = if (darkMode) darkInk else Ink
    val mutedColor = if (darkMode) darkMuted else Muted

    SideEffect {
        activity?.window?.let { window ->
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            window.navigationBarColor = android.graphics.Color.TRANSPARENT
            WindowCompat.getInsetsController(window, window.decorView).apply {
                isAppearanceLightStatusBars = !darkMode
                isAppearanceLightNavigationBars = !darkMode
            }
        }
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalDensity provides Density(LocalDensity.current.density, LocalDensity.current.fontScale * textScale)
    ) {
        MaterialTheme(colorScheme = colorScheme, typography = appTypography()) {
            Scaffold(
                containerColor = appBackground,
                floatingActionButton = {
                    if (selectedTab != 3) {
                        ExtendedFloatingActionButton(
                            onClick = { editorTarget = null; editorVisible = true },
                            containerColor = Orange,
                            contentColor = Color.White,
                            shape = RoundedCornerShape(19.dp),
                            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 3.dp, pressedElevation = 1.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(Modifier.width(7.dp))
                            Text("رویداد تازه", fontWeight = FontWeight.Bold)
                        }
                    }
                },
                bottomBar = {
                    FloatingBottomBar(
                        selected = selectedTab,
                        onSelect = { selectedTab = it },
                        cardColor = cardColor,
                        activeColor = Orange,
                        inactiveColor = mutedColor
                    )
                }
            ) { padding ->
                when (selectedTab) {
                    0 -> CalendarHome(
                        modifier = Modifier.padding(padding),
                        monthOffset = monthOffset,
                        selectedDate = selectedDate,
                        events = events,
                        background = appBackground,
                        cardColor = cardColor,
                        textColor = textColor,
                        mutedColor = mutedColor,
                        isDark = darkMode,
                        onPreviousMonth = { monthOffset--; selectedDate = PersianCalendarUtils.timestampForDay(monthOffset, 1) },
                        onNextMonth = { monthOffset++; selectedDate = PersianCalendarUtils.timestampForDay(monthOffset, 1) },
                        onToday = { monthOffset = 0; selectedDate = System.currentTimeMillis() },
                        onSelectDate = {
                            val monthDelta = PersianCalendarUtils.monthDeltaFromVisibleMonth(monthOffset, it)
                            if (monthDelta != 0) monthOffset += monthDelta
                            selectedDate = it
                        },
                        onEventClick = { editorTarget = it; editorVisible = true }
                    )
                    1 -> AgendaScreen(
                        modifier = Modifier.padding(padding),
                        events = events,
                        cardColor = cardColor,
                        textColor = textColor,
                        mutedColor = mutedColor,
                        onEventClick = { editorTarget = it; editorVisible = true }
                    )
                    2 -> RemindersScreen(
                        modifier = Modifier.padding(padding),
                        events = events,
                        cardColor = cardColor,
                        textColor = textColor,
                        mutedColor = mutedColor,
                        onEventClick = { editorTarget = it; editorVisible = true }
                    )
                    else -> SettingsScreen(
                        modifier = Modifier.padding(padding),
                        darkMode = darkMode,
                        textScale = textScale,
                        notificationEnabled = notificationEnabled,
                        cardColor = cardColor,
                        textColor = textColor,
                        mutedColor = mutedColor,
                        onDarkModeChange = { darkMode = it; store.saveDarkMode(it) },
                        onTextScaleChange = { textScale = it; store.saveTextScale(it) },
                        onNotificationSettings = {
                            notificationEnabled = notificationsEnabled(context)
                            if (notificationEnabled) {
                                events.filter { it.reminderEnabled }.forEach { ReminderScheduler.schedule(context, it) }
                                Toast.makeText(context, "یادآورها به‌روزرسانی شدند.", Toast.LENGTH_SHORT).show()
                            } else if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                runCatching {
                                    context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
                                }
                            }
                        }
                    )
                }
            }

            if (editorVisible) {
                EventEditorDialog(
                    initial = editorTarget,
                    selectedDate = selectedDate,
                    onDismiss = { editorVisible = false; editorTarget = null },
                    onDelete = { event ->
                        ReminderScheduler.cancel(context, event.id)
                        events.removeAll { it.id == event.id }
                        store.save(events.toList())
                        WidgetUpdater.updateAll(context)
                        editorVisible = false
                        editorTarget = null
                    },
                    onSave = { event ->
                        val existingIndex = events.indexOfFirst { it.id == event.id }
                        if (existingIndex >= 0) events[existingIndex] = event else events.add(event)
                        store.save(events.toList())
                        if (event.reminderEnabled) {
                            ReminderScheduler.schedule(context, event)
                            notificationEnabled = notificationsEnabled(context)
                            if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else if (!notificationEnabled) {
                                runCatching {
                                    context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
                                }
                            }
                        } else {
                            ReminderScheduler.cancel(context, event.id)
                        }
                        WidgetUpdater.updateAll(context)
                        editorVisible = false
                        editorTarget = null
                    }
                )
            }
        }
    }
}

private fun appTypography(): Typography {
    val base = Typography()
    return Typography(
        displayLarge = base.displayLarge.copy(fontFamily = Vazirmatn),
        displayMedium = base.displayMedium.copy(fontFamily = Vazirmatn),
        displaySmall = base.displaySmall.copy(fontFamily = Vazirmatn),
        headlineLarge = base.headlineLarge.copy(fontFamily = Vazirmatn),
        headlineMedium = base.headlineMedium.copy(fontFamily = Vazirmatn),
        headlineSmall = base.headlineSmall.copy(fontFamily = Vazirmatn),
        titleLarge = base.titleLarge.copy(fontFamily = Vazirmatn),
        titleMedium = base.titleMedium.copy(fontFamily = Vazirmatn),
        titleSmall = base.titleSmall.copy(fontFamily = Vazirmatn),
        bodyLarge = base.bodyLarge.copy(fontFamily = Vazirmatn),
        bodyMedium = base.bodyMedium.copy(fontFamily = Vazirmatn),
        bodySmall = base.bodySmall.copy(fontFamily = Vazirmatn),
        labelLarge = base.labelLarge.copy(fontFamily = Vazirmatn),
        labelMedium = base.labelMedium.copy(fontFamily = Vazirmatn),
        labelSmall = base.labelSmall.copy(fontFamily = Vazirmatn)
    )
}

private fun notificationsEnabled(context: android.content.Context): Boolean =
    NotificationManagerCompat.from(context).areNotificationsEnabled() &&
        (Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)

@Composable
private fun FloatingBottomBar(
    selected: Int,
    onSelect: (Int) -> Unit,
    cardColor: Color,
    activeColor: Color,
    inactiveColor: Color
) {
    Surface(
        modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 15.dp, vertical = 9.dp),
        color = cardColor,
        shape = RoundedCornerShape(28.dp),
        shadowElevation = 5.dp,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            destinations.forEachIndexed { index, destination ->
                val isSelected = selected == index
                Column(
                    modifier = Modifier.weight(1f).heightIn(min = 54.dp).clip(RoundedCornerShape(18.dp))
                        .clickable { onSelect(index) }
                        .padding(vertical = 3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(18.dp))
                            .background(if (isSelected) activeColor.copy(alpha = 0.14f) else Color.Transparent)
                            .padding(horizontal = 15.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(destination.icon, contentDescription = destination.label, tint = if (isSelected) activeColor else inactiveColor, modifier = Modifier.size(22.dp))
                    }
                    Text(destination.label, color = if (isSelected) activeColor else inactiveColor, fontSize = 10.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun CalendarHome(
    modifier: Modifier,
    monthOffset: Int,
    selectedDate: Long,
    events: List<CalendarEvent>,
    background: Color,
    cardColor: Color,
    textColor: Color,
    mutedColor: Color,
    isDark: Boolean,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onToday: () -> Unit,
    onSelectDate: (Long) -> Unit,
    onEventClick: (CalendarEvent) -> Unit
) {
    val grid = remember(monthOffset) { PersianCalendarUtils.monthGrid(monthOffset) }
    val eventSnapshot = events.toList()
    val todayKey = remember { PersianCalendarUtils.dateKey(System.currentTimeMillis()) }
    val selectedKey = remember(selectedDate) { PersianCalendarUtils.dateKey(selectedDate) }
    val eventKeys = remember(eventSnapshot) { eventSnapshot.map { PersianCalendarUtils.dateKey(it.timestamp) }.toSet() }
    val selectedEvents = remember(eventSnapshot, selectedKey) {
        EventRules.ordered(eventSnapshot.filter { PersianCalendarUtils.dateKey(it.timestamp) == selectedKey })
    }

    Column(
        modifier = modifier.fillMaxSize().background(background).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("نجوم", color = textColor, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("${PersianCalendarUtils.weekDayName(System.currentTimeMillis())}، ${PersianCalendarUtils.dateLabel(System.currentTimeMillis())}", color = mutedColor, fontSize = 11.sp)
            }
            Surface(shape = CircleShape, color = if (isDark) Color(0xFF473326) else OrangeContainer) {
                IconButton(onClick = onToday) { Icon(Icons.Rounded.Today, contentDescription = "رفتن به امروز", tint = Orange) }
            }
        }

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(PersianCalendarUtils.monthTitle(monthOffset), color = textColor, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("برنامه‌ریزی آرام، روزهای مرتب", color = mutedColor, fontSize = 11.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onPreviousMonth) { Icon(Icons.Rounded.ChevronRight, contentDescription = "ماه قبل", tint = mutedColor) }
                IconButton(onClick = onNextMonth) { Icon(Icons.Rounded.ChevronLeft, contentDescription = "ماه بعد", tint = mutedColor) }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(25.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(Modifier.padding(horizontal = 10.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                val weekdays = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
                Row(Modifier.fillMaxWidth()) {
                    weekdays.forEachIndexed { index, label ->
                        Text(label, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, color = if (index == 6) Orange else mutedColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                grid.chunked(7).forEach { week ->
                    Row(Modifier.fillMaxWidth()) {
                        week.forEach { day ->
                            val key = PersianCalendarUtils.dateKey(day.timestamp)
                            CalendarDayCell(
                                modifier = Modifier.weight(1f),
                                day = day,
                                selected = key == selectedKey,
                                today = key == todayKey,
                                hasEvent = key in eventKeys,
                                textColor = textColor,
                                mutedColor = mutedColor,
                                onClick = { onSelectDate(day.timestamp) }
                            )
                        }
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("برنامه‌های این روز", color = textColor, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(PersianCalendarUtils.dateLabel(selectedDate), color = mutedColor, fontSize = 11.sp)
            }
            Surface(color = OrangeContainer, shape = RoundedCornerShape(50)) {
                Text("${selectedEvents.size.toString().toPersianDigits()} مورد", modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp), color = Orange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        if (selectedEvents.isEmpty()) {
            EmptyState("روز خلوتی است", "برای این روز برنامه‌ای ثبت نشده. می‌توانی یک رویداد تازه اضافه کنی.", Icons.Rounded.EventAvailable, cardColor, mutedColor)
        } else {
            selectedEvents.forEach { event -> EventCard(event, cardColor, textColor, mutedColor, onClick = { onEventClick(event) }) }
        }
        Spacer(Modifier.height(86.dp))
    }
}

@Composable
private fun CalendarDayCell(
    modifier: Modifier,
    day: CalendarDay,
    selected: Boolean,
    today: Boolean,
    hasEvent: Boolean,
    textColor: Color,
    mutedColor: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.aspectRatio(0.88f).padding(2.dp).clip(RoundedCornerShape(14.dp))
            .background(if (selected) Orange else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            day.dayNumber.toString().toPersianDigits(),
            color = when {
                selected -> Color.White
                !day.belongsToVisibleMonth -> mutedColor.copy(alpha = 0.42f)
                else -> textColor
            },
            fontSize = 13.sp,
            fontWeight = if (selected || today) FontWeight.Bold else FontWeight.Medium
        )
        Spacer(Modifier.height(3.dp))
        Box(Modifier.size(4.dp).clip(CircleShape).background(when {
            selected && hasEvent -> Color.White
            hasEvent -> Orange
            today -> if (selected) Color.White else Muted
            else -> Color.Transparent
        }))
    }
}

@Composable
private fun AgendaScreen(
    modifier: Modifier,
    events: List<CalendarEvent>,
    cardColor: Color,
    textColor: Color,
    mutedColor: Color,
    onEventClick: (CalendarEvent) -> Unit
) {
    val ordered = remember(events.toList()) { EventRules.ordered(events) }
    Column(modifier.fillMaxSize().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Spacer(Modifier.height(12.dp))
        Text("برنامه‌ها", color = textColor, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("همه قرارها و کارها در یک نگاه", color = mutedColor, fontSize = 12.sp)
        if (ordered.isEmpty()) {
            EmptyState("هنوز برنامه‌ای نداری", "با دکمه افزودن، اولین رویدادت را ثبت کن.", Icons.Rounded.EventNote, cardColor, mutedColor)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 100.dp)) {
                items(ordered, key = { it.id }) { event -> EventCard(event, cardColor, textColor, mutedColor) { onEventClick(event) } }
            }
        }
    }
}

@Composable
private fun RemindersScreen(
    modifier: Modifier,
    events: List<CalendarEvent>,
    cardColor: Color,
    textColor: Color,
    mutedColor: Color,
    onEventClick: (CalendarEvent) -> Unit
) {
    val reminders = remember(events.toList()) { EventRules.ordered(events.filter { it.reminderEnabled }) }
    Column(modifier.fillMaxSize().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Spacer(Modifier.height(12.dp))
        Text("یادآورها", color = textColor, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("رویدادهایی که برایشان اعلان روشن کرده‌ای", color = mutedColor, fontSize = 12.sp)
        if (reminders.isEmpty()) {
            EmptyState("یادآوری فعالی نیست", "هنگام افزودن یا ویرایش رویداد، یادآوری را روشن کن.", Icons.Rounded.NotificationsNone, cardColor, mutedColor)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 100.dp)) {
                items(reminders, key = { it.id }) { event -> EventCard(event, cardColor, textColor, mutedColor) { onEventClick(event) } }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    modifier: Modifier,
    darkMode: Boolean,
    textScale: Float,
    notificationEnabled: Boolean,
    cardColor: Color,
    textColor: Color,
    mutedColor: Color,
    onDarkModeChange: (Boolean) -> Unit,
    onTextScaleChange: (Float) -> Unit,
    onNotificationSettings: () -> Unit
) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Spacer(Modifier.height(12.dp))
        Text("تنظیمات", color = textColor, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("نجوم را با سلیقه خودت هماهنگ کن", color = mutedColor, fontSize = 12.sp)

        SettingsCard(cardColor) {
            SettingSwitch("حالت تاریک", "برای استفاده در محیط کم‌نور", Icons.Rounded.DarkMode, darkMode, onDarkModeChange, textColor, mutedColor)
            HorizontalDivider(color = DividerTone.copy(alpha = 0.6f))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.TextFields, contentDescription = null, tint = Orange)
                    Column(Modifier.weight(1f)) {
                        Text("اندازه نوشته", color = textColor, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("${(textScale * 100).toInt().toString().toPersianDigits()}٪", color = mutedColor, fontSize = 11.sp)
                    }
                }
                Slider(value = textScale, onValueChange = onTextScaleChange, valueRange = 0.9f..1.4f, steps = 4, colors = SliderDefaults.colors(thumbColor = Orange, activeTrackColor = Orange))
            }
        }

        SettingsCard(cardColor) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = Orange)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("اعلان‌ها و یادآورها", color = textColor, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text(if (notificationEnabled) "اجازه نمایش اعلان فعال است" else "برای دریافت یادآورها، اجازه اعلان را فعال کن", color = mutedColor, fontSize = 11.sp)
                }
                Icon(if (notificationEnabled) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline, contentDescription = null, tint = if (notificationEnabled) Color(0xFF39865A) else Orange)
            }
            Button(onClick = onNotificationSettings, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Orange)) {
                Text(if (notificationEnabled) "بررسی و به‌روزرسانی یادآورها" else "فعال‌سازی اعلان‌ها", fontWeight = FontWeight.Bold)
            }
        }

        SettingsCard(cardColor) {
            SettingLine("تقویم اصلی", "هجری شمسی", Icons.Rounded.CalendarMonth, textColor, mutedColor)
            HorizontalDivider(color = DividerTone.copy(alpha = 0.6f))
            SettingLine("تقویم کمکی", "میلادی", Icons.Rounded.Language, textColor, mutedColor)
            HorizontalDivider(color = DividerTone.copy(alpha = 0.6f))
            SettingLine("فونت", "Vazirmatn", Icons.Rounded.FontDownload, textColor, mutedColor)
            HorizontalDivider(color = DividerTone.copy(alpha = 0.6f))
            SettingLine("نسخه", "1.2.0", Icons.Rounded.Info, textColor, mutedColor)
        }
        Text("نجوم؛ روزهایت را ساده‌تر ببین.", color = mutedColor, fontSize = 11.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Spacer(Modifier.height(84.dp))
    }
}

@Composable
private fun SettingsCard(cardColor: Color, content: @Composable ColumnScope.() -> Unit) {
    Surface(color = cardColor, shape = RoundedCornerShape(22.dp), tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(13.dp), content = content)
    }
}

@Composable
private fun SettingSwitch(label: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector, checked: Boolean, onCheckedChange: (Boolean) -> Unit, textColor: Color, mutedColor: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, contentDescription = null, tint = Orange)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, color = textColor, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(description, color = mutedColor, fontSize = 11.sp)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Orange))
    }
}

@Composable
private fun SettingLine(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, textColor: Color, mutedColor: Color) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, contentDescription = null, tint = Orange)
        Text(label, color = textColor, fontWeight = FontWeight.Medium, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text(value, color = mutedColor, fontSize = 11.sp)
    }
}

@Composable
private fun EventCard(event: CalendarEvent, cardColor: Color, textColor: Color, mutedColor: Color, onClick: () -> Unit) {
    Surface(color = cardColor, shape = RoundedCornerShape(18.dp), tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            Box(Modifier.width(4.dp).height(42.dp).clip(CircleShape).background(Orange))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(event.title, color = textColor, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1)
                Text("${PersianCalendarUtils.dateLabel(event.timestamp)} · ${PersianCalendarUtils.timeLabel(event.timestamp)}", color = mutedColor, fontSize = 10.sp)
                if (event.notes.isNotBlank()) Text(event.notes, color = mutedColor, fontSize = 10.sp, maxLines = 2)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Icon(if (event.reminderEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.EventNote, contentDescription = if (event.reminderEnabled) "یادآور روشن" else "رویداد", tint = if (event.reminderEnabled) Orange else mutedColor, modifier = Modifier.size(19.dp))
                Text(event.category, color = mutedColor, fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun EmptyState(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, cardColor: Color, mutedColor: Color) {
    Surface(color = cardColor, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(50.dp).clip(CircleShape).background(OrangeContainer), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = Orange, modifier = Modifier.size(24.dp))
            }
            Text(title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(subtitle, color = mutedColor, fontSize = 11.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun EventEditorDialog(
    initial: CalendarEvent?,
    selectedDate: Long,
    onDismiss: () -> Unit,
    onDelete: (CalendarEvent) -> Unit,
    onSave: (CalendarEvent) -> Unit
) {
    val context = LocalContext.current
    var title by remember(initial?.id) { mutableStateOf(initial?.title.orEmpty()) }
    var notes by remember(initial?.id) { mutableStateOf(initial?.notes.orEmpty()) }
    var time by remember(initial?.id) { mutableStateOf(initial?.let { PersianCalendarUtils.timeLabel(it.timestamp) } ?: "۰۹:۰۰") }
    var reminder by remember(initial?.id) { mutableStateOf(initial?.reminderEnabled ?: false) }
    var category by remember(initial?.id) { mutableStateOf(initial?.category ?: "شخصی") }
    var showValidation by remember { mutableStateOf(false) }
    val parsedTime = EventRules.parseTime(time.toLatinDigits())

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(26.dp),
        title = { Text(if (initial == null) "رویداد تازه" else "ویرایش رویداد", fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 510.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(PersianCalendarUtils.dateLabel(initial?.timestamp ?: selectedDate), color = Muted, fontSize = 12.sp)
                OutlinedTextField(value = title, onValueChange = { title = it; showValidation = false }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("عنوان رویداد") }, isError = showValidation && title.isBlank())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 3, label = { Text("توضیحات (اختیاری)") })
                OutlinedButton(
                    onClick = {
                        val safeTime = parsedTime ?: (9 to 0)
                        TimePickerDialog(context, { _, hour, minute -> time = "%02d:%02d".format(hour, minute).toPersianDigits() }, safeTime.first, safeTime.second, true).show()
                    },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("ساعت: $time")
                }
                Text("دسته‌بندی", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("شخصی", "کار", "خانواده").forEach { option ->
                        FilterChip(selected = category == option, onClick = { category = option }, label = { Text(option, fontSize = 11.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = OrangeContainer, selectedLabelColor = Orange))
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("یادآوری ۱۰ دقیقه قبل", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Text("اعلان روی همین دستگاه", color = Muted, fontSize = 10.sp)
                    }
                    Switch(checked = reminder, onCheckedChange = { reminder = it })
                }
                if (showValidation) Text(if (title.isBlank()) "عنوان رویداد را وارد کن." else "ساعت واردشده معتبر نیست.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isBlank() || parsedTime == null) {
                    showValidation = true
                } else {
                    val base = initial?.timestamp ?: selectedDate
                    val timestamp = PersianCalendarUtils.withTime(base, parsedTime.first, parsedTime.second)
                    onSave(CalendarEvent(initial?.id ?: UUID.randomUUID().toString(), title.trim(), notes.trim(), timestamp, reminder, category))
                }
            }) { Text("ذخیره", color = Orange, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (initial != null) TextButton(onClick = { onDelete(initial) }) { Text("حذف", color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = onDismiss) { Text("انصراف", color = Muted) }
            }
        }
    )
}

private fun String.toPersianDigits(): String = map { char ->
    if (char in '0'..'9') ('۰'.code + (char - '0')).toChar() else char
}.joinToString("")

private fun String.toLatinDigits(): String = map { char ->
    when (char) {
        in '۰'..'۹' -> ('0'.code + (char - '۰')).toChar()
        in '٠'..'٩' -> ('0'.code + (char - '٠')).toChar()
        else -> char
    }
}.joinToString("")
