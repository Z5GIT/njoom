package ir.zoomjo.najoom.ui

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.app.Activity
import android.os.Build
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import ir.zoomjo.najoom.calendar.CalendarDay
import ir.zoomjo.najoom.calendar.PersianCalendarUtils
import ir.zoomjo.najoom.data.CalendarEvent
import ir.zoomjo.najoom.data.EventRules
import ir.zoomjo.najoom.data.EventStore
import ir.zoomjo.najoom.reminders.ReminderScheduler
import java.util.UUID

private val Cream = Color(0xFFF5EBDD)
private val Background = Color(0xFFF8F5EF)
private val Paper = Color(0xFFFFFEFA)
private val Orange = Color(0xFFD97932)
private val OrangeLight = Color(0xFFF8E8D8)
private val Ink = Color(0xFF3D342D)
private val Muted = Color(0xFF897D72)
private val DividerTone = Color(0xFFECE4D9)

private data class Destination(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)
private val destinations = listOf(
    Destination("تقویم", Icons.Rounded.CalendarMonth),
    Destination("برنامه‌ها", Icons.Rounded.EventNote),
    Destination("یادآورها", Icons.Rounded.NotificationsNone),
    Destination("تنظیمات", Icons.Rounded.Settings)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NajoomApp() {
    val context = LocalContext.current
    val window = (context as? Activity)?.window
    val store = remember { EventStore(context) }
    val events = remember { mutableStateListOf<CalendarEvent>().apply { addAll(store.load()) } }
    var selectedTab by remember { mutableIntStateOf(0) }
    var monthOffset by remember { mutableIntStateOf(0) }
    var selectedDate by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var darkMode by remember { mutableStateOf(store.getDarkMode()) }
    var textScale by remember { mutableFloatStateOf(store.getTextScale()) }
    var editorVisible by remember { mutableStateOf(false) }
    var editorTarget by remember { mutableStateOf<CalendarEvent?>(null) }

    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    val darkBackground = Color(0xFF201E1B)
    val darkPaper = Color(0xFF2C2925)
    val darkInk = Color(0xFFF5EFE7)
    val darkMuted = Color(0xFFB8AA9C)
    val colors = if (darkMode) {
        darkColorScheme(
            primary = Color(0xFFF0A15C),
            onPrimary = Color(0xFF291B10),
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
            background = Background,
            surface = Paper,
            onSurface = Ink,
            secondary = Orange,
            outline = DividerTone
        )
    }
    val appBackground = if (darkMode) darkBackground else Background
    SideEffect {
        window?.let { activeWindow ->
            activeWindow.statusBarColor = android.graphics.Color.TRANSPARENT
            activeWindow.navigationBarColor = android.graphics.Color.TRANSPARENT
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) activeWindow.isNavigationBarContrastEnforced = false
            WindowCompat.getInsetsController(activeWindow, activeWindow.decorView).apply {
                isAppearanceLightStatusBars = !darkMode
                isAppearanceLightNavigationBars = !darkMode
            }
        }
    }
    val cardColor = if (darkMode) darkPaper else Paper
    val textColor = if (darkMode) darkInk else Ink
    val mutedColor = if (darkMode) darkMuted else Muted

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalDensity provides Density(LocalDensity.current.density, textScale)
    ) {
        MaterialTheme(colorScheme = colors) {
            Scaffold(
                containerColor = appBackground,
                floatingActionButton = {
                    if (selectedTab != 3) {
                        ExtendedFloatingActionButton(
                            onClick = {
                                editorTarget = null
                                editorVisible = true
                            },
                            containerColor = Orange,
                            contentColor = Color.White,
                            shape = RoundedCornerShape(18.dp),
                            elevation = FloatingActionButtonDefaults.elevation(3.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("رویداد", fontWeight = FontWeight.Bold)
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
                        onPreviousMonth = {
                            monthOffset -= 1
                            selectedDate = PersianCalendarUtils.timestampForDay(monthOffset, 1)
                        },
                        onNextMonth = {
                            monthOffset += 1
                            selectedDate = PersianCalendarUtils.timestampForDay(monthOffset, 1)
                        },
                        onToday = {
                            monthOffset = 0
                            selectedDate = System.currentTimeMillis()
                        },
                        onSelectDate = { selectedDate = it },
                        onEventClick = { editorTarget = it; editorVisible = true }
                    )
                    1 -> AgendaScreen(
                        modifier = Modifier.padding(padding),
                        events = events,
                        background = appBackground,
                        cardColor = cardColor,
                        textColor = textColor,
                        mutedColor = mutedColor,
                        onEventClick = { editorTarget = it; editorVisible = true }
                    )
                    2 -> RemindersScreen(
                        modifier = Modifier.padding(padding),
                        events = events,
                        background = appBackground,
                        cardColor = cardColor,
                        textColor = textColor,
                        mutedColor = mutedColor,
                        onEventClick = { editorTarget = it; editorVisible = true }
                    )
                    else -> SettingsScreen(
                        modifier = Modifier.padding(padding),
                        darkMode = darkMode,
                        textScale = textScale,
                        background = appBackground,
                        cardColor = cardColor,
                        textColor = textColor,
                        mutedColor = mutedColor,
                        onDarkModeChange = {
                            darkMode = it
                            store.saveDarkMode(it)
                        },
                        onTextScaleChange = {
                            textScale = it
                            store.saveTextScale(it)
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
                        editorVisible = false
                        editorTarget = null
                    },
                    onSave = { event ->
                        val existingIndex = events.indexOfFirst { it.id == event.id }
                        if (existingIndex >= 0) events[existingIndex] = event else events.add(event)
                        store.save(events.toList())
                        if (event.reminderEnabled) {
                            if (Build.VERSION.SDK_INT >= 33 &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            ReminderScheduler.schedule(context, event)
                        } else {
                            ReminderScheduler.cancel(context, event.id)
                        }
                        editorVisible = false
                        editorTarget = null
                    }
                )
            }
        }
    }
}

@Composable
private fun FloatingBottomBar(
    selected: Int,
    onSelect: (Int) -> Unit,
    cardColor: Color,
    activeColor: Color,
    inactiveColor: Color
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 14.dp, end = 14.dp, bottom = 10.dp),
        color = cardColor,
        shape = RoundedCornerShape(28.dp),
        shadowElevation = 5.dp,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            destinations.forEachIndexed { index, destination ->
                val isSelected = selected == index
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 54.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onSelect(index) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) activeColor.copy(alpha = 0.13f) else Color.Transparent)
                            .padding(horizontal = 13.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(destination.icon, contentDescription = destination.label, tint = if (isSelected) activeColor else inactiveColor)
                    }
                    Text(
                        destination.label,
                        color = if (isSelected) activeColor else inactiveColor,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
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
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(if (isDark) Color(0xFF473326) else OrangeLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = Orange, modifier = Modifier.size(23.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text("نجوم", color = textColor, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text("تقویم روزهای تو", color = mutedColor, fontSize = 11.sp)
                }
            }
            TextButton(onClick = onToday, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                Text("امروز", color = Orange, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(PersianCalendarUtils.monthTitle(monthOffset), color = textColor, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("برای روزهایت جا باز کن", color = mutedColor, fontSize = 11.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onPreviousMonth) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "ماه قبل", tint = mutedColor)
                }
                IconButton(onClick = onNextMonth) {
                    Icon(Icons.Rounded.ChevronRight, contentDescription = "ماه بعد", tint = mutedColor)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(25.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(Modifier.padding(horizontal = 11.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val weekdays = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
                Row(Modifier.fillMaxWidth()) {
                    weekdays.forEachIndexed { index, label ->
                        Text(
                            label,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            color = if (index == 6) Orange.copy(alpha = 0.85f) else mutedColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                grid.chunked(7).forEach { week ->
                    Row(Modifier.fillMaxWidth()) {
                        week.forEach { day ->
                            val key = PersianCalendarUtils.dateKey(day.timestamp)
                            val isSelected = key == selectedKey
                            val isToday = key == todayKey
                            val hasEvent = key in eventKeys
                            CalendarDayCell(
                                day = day,
                                selected = isSelected,
                                today = isToday,
                                hasEvent = hasEvent,
                                textColor = textColor,
                                mutedColor = mutedColor,
                                modifier = Modifier.weight(1f),
                                onClick = { onSelectDate(day.timestamp) }
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(Orange))
                    Text("دارای رویداد", color = mutedColor, fontSize = 10.sp)
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.size(6.dp).clip(CircleShape).background(if (isDark) Color(0xFFF0A15C) else Ink))
                    Text("امروز", color = mutedColor, fontSize = 10.sp)
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("برنامه‌های این روز", color = textColor, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(PersianCalendarUtils.dateLabel(selectedDate), color = mutedColor, fontSize = 11.sp)
            }
            Text("${selectedEvents.size.toString().toPersianDigits()} مورد", color = Orange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        if (selectedEvents.isEmpty()) {
            EmptyState(
                title = "این روز هنوز خالی است",
                subtitle = "برای قرارها و کارهای مهمت یک رویداد اضافه کن.",
                icon = Icons.Rounded.WbSunny,
                cardColor = cardColor,
                mutedColor = mutedColor
            )
        } else {
            selectedEvents.forEach { event ->
                EventCard(event, cardColor, textColor, mutedColor, onClick = { onEventClick(event) })
            }
        }
        Spacer(Modifier.height(84.dp))
    }
}

@Composable
private fun CalendarDayCell(
    day: CalendarDay,
    selected: Boolean,
    today: Boolean,
    hasEvent: Boolean,
    textColor: Color,
    mutedColor: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.padding(2.dp).height(48.dp).clip(RoundedCornerShape(13.dp))
            .background(if (selected) Orange else Color.Transparent)
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) {
                contentDescription = PersianCalendarUtils.dateLabel(day.timestamp) +
                    if (hasEvent) "، دارای رویداد" else ""
                this.selected = selected
            }
            .padding(vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            day.dayNumber.toString().toPersianDigits(),
            color = when {
                selected -> Color.White
                !day.belongsToVisibleMonth -> mutedColor.copy(alpha = 0.38f)
                today -> Orange
                else -> textColor
            },
            fontSize = 12.sp,
            fontWeight = if (selected || today) FontWeight.Bold else FontWeight.Medium
        )
        Box(
            Modifier.size(4.dp).clip(CircleShape)
                .background(if (hasEvent && day.belongsToVisibleMonth) if (selected) Color.White else Orange else Color.Transparent)
        )
    }
}

@Composable
private fun AgendaScreen(
    modifier: Modifier,
    events: List<CalendarEvent>,
    background: Color,
    cardColor: Color,
    textColor: Color,
    mutedColor: Color,
    onEventClick: (CalendarEvent) -> Unit
) {
    val eventSnapshot = events.toList()
    val upcoming = remember(eventSnapshot) { EventRules.ordered(eventSnapshot.filter { it.timestamp >= startOfToday() }) }
    Column(modifier.fillMaxSize().background(background).padding(horizontal = 18.dp)) {
        Spacer(Modifier.height(16.dp))
        Text("برنامه‌ها", color = textColor, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("همه قرارها و برنامه‌های پیش رو", color = mutedColor, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 18.dp))
        if (upcoming.isEmpty()) {
            EmptyState(
                title = "برنامه‌ای ثبت نشده",
                subtitle = "با دکمه افزودن، اولین برنامه‌ات را بساز.",
                icon = Icons.Rounded.EventNote,
                cardColor = cardColor,
                mutedColor = mutedColor
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 100.dp)) {
                items(upcoming, key = { it.id }) { event ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(PersianCalendarUtils.dateLabel(event.timestamp), color = mutedColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        EventCard(event, cardColor, textColor, mutedColor, onClick = { onEventClick(event) })
                    }
                }
            }
        }
    }
}

@Composable
private fun RemindersScreen(
    modifier: Modifier,
    events: List<CalendarEvent>,
    background: Color,
    cardColor: Color,
    textColor: Color,
    mutedColor: Color,
    onEventClick: (CalendarEvent) -> Unit
) {
    val eventSnapshot = events.toList()
    val reminders = remember(eventSnapshot) {
        EventRules.ordered(eventSnapshot.filter { it.reminderEnabled && it.timestamp >= System.currentTimeMillis() })
    }
    Column(modifier.fillMaxSize().background(background).padding(horizontal = 18.dp)) {
        Spacer(Modifier.height(16.dp))
        Text("یادآورها", color = textColor, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("رویدادهایی که برایشان اعلان فعال کرده‌ای", color = mutedColor, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 18.dp))
        if (reminders.isEmpty()) {
            EmptyState(
                title = "یادآوری فعالی نداری",
                subtitle = "هنگام ساخت رویداد، یادآوری را روشن کن.",
                icon = Icons.Rounded.NotificationsNone,
                cardColor = cardColor,
                mutedColor = mutedColor
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 100.dp)) {
                items(reminders, key = { it.id }) { event ->
                    EventCard(event, cardColor, textColor, mutedColor, onClick = { onEventClick(event) })
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    modifier: Modifier,
    darkMode: Boolean,
    textScale: Float,
    background: Color,
    cardColor: Color,
    textColor: Color,
    mutedColor: Color,
    onDarkModeChange: (Boolean) -> Unit,
    onTextScaleChange: (Float) -> Unit
) {
    Column(modifier.fillMaxSize().background(background).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        Spacer(Modifier.height(16.dp))
        Text("تنظیمات", color = textColor, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("نجوم را با سلیقه خودت هماهنگ کن", color = mutedColor, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 18.dp))
        Surface(color = cardColor, shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = Orange)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("حالت تاریک", color = textColor, fontWeight = FontWeight.SemiBold)
                        Text("برای محیط‌های کم‌نور", color = mutedColor, fontSize = 11.sp)
                    }
                    Switch(checked = darkMode, onCheckedChange = onDarkModeChange)
                }
                HorizontalDivider(color = if (darkMode) Color(0xFF51483F) else DividerTone)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("اندازه نوشته‌ها", color = textColor, fontWeight = FontWeight.SemiBold)
                        Text("${(textScale * 100).toInt().toString().toPersianDigits()}٪", color = Orange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = textScale,
                        onValueChange = onTextScaleChange,
                        valueRange = 0.9f..1.5f,
                        steps = 6,
                        colors = SliderDefaults.colors(thumbColor = Orange, activeTrackColor = Orange)
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("کوچک‌تر", color = mutedColor, fontSize = 10.sp)
                        Text("بزرگ‌تر", color = mutedColor, fontSize = 10.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Surface(color = cardColor, shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Text("درباره نجوم", color = textColor, fontWeight = FontWeight.Bold)
                SettingLine("تقویم اصلی", "هجری شمسی", textColor, mutedColor)
                SettingLine("زبان", "فارسی", textColor, mutedColor)
                SettingLine("نسخه", "۱.۱.۰", textColor, mutedColor)
            }
        }
        Text("نجوم؛ هر روز، مرتب‌تر.", color = mutedColor, fontSize = 11.sp, modifier = Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 100.dp), textAlign = TextAlign.Center)
    }
}

@Composable
private fun SettingLine(label: String, value: String, textColor: Color, mutedColor: Color) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = mutedColor, fontSize = 12.sp)
        Text(value, color = textColor, fontWeight = FontWeight.Medium, fontSize = 12.sp)
    }
}

@Composable
private fun EventCard(
    event: CalendarEvent,
    cardColor: Color,
    textColor: Color,
    mutedColor: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick),
        color = cardColor,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 1.dp
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(4.dp).height(42.dp).clip(CircleShape).background(Orange))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(event.title, color = textColor, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(PersianCalendarUtils.timeLabel(event.timestamp), color = mutedColor, fontSize = 11.sp)
                    Text("•", color = mutedColor, fontSize = 10.sp)
                    Text(event.category, color = mutedColor, fontSize = 11.sp)
                }
                if (event.notes.isNotBlank()) {
                    Text(event.notes, color = mutedColor, fontSize = 11.sp, maxLines = 2)
                }
            }
            if (event.reminderEnabled) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = "یادآور روشن است", tint = Orange, modifier = Modifier.size(19.dp))
            }
        }
    }
}

@Composable
private fun EmptyState(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    cardColor: Color,
    mutedColor: Color
) {
    Surface(color = cardColor, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(48.dp).clip(CircleShape).background(OrangeLight), contentAlignment = Alignment.Center) {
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
        title = {
            Text(if (initial == null) "رویداد تازه" else "ویرایش رویداد", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(PersianCalendarUtils.dateLabel(initial?.timestamp ?: selectedDate), color = Muted, fontSize = 12.sp)
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; showValidation = false },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("عنوان رویداد") },
                    isError = showValidation && title.isBlank()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 3,
                    label = { Text("توضیحات (اختیاری)") }
                )
                OutlinedButton(
                    onClick = {
                        val safeTime = parsedTime ?: (9 to 0)
                        TimePickerDialog(
                            context,
                            { _, hour, minute -> time = "%02d:%02d".format(hour, minute).toPersianDigits() },
                            safeTime.first,
                            safeTime.second,
                            true
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("ساعت: $time")
                }
                Text("دسته‌بندی", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("شخصی", "کار", "خانواده").forEach { option ->
                        FilterChip(
                            selected = category == option,
                            onClick = { category = option },
                            label = { Text(option, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = OrangeLight, selectedLabelColor = Orange)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("یادآوری ۱۰ دقیقه قبل", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Text("اعلان روی همین دستگاه", color = Muted, fontSize = 10.sp)
                    }
                    Switch(checked = reminder, onCheckedChange = { reminder = it })
                }
                if (showValidation) {
                    Text(
                        if (title.isBlank()) "عنوان رویداد را وارد کن." else "ساعت واردشده معتبر نیست.",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 11.sp
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isBlank() || parsedTime == null) {
                    showValidation = true
                } else {
                    val base = initial?.timestamp ?: selectedDate
                    val timestamp = PersianCalendarUtils.withTime(base, parsedTime.first, parsedTime.second)
                    onSave(
                        CalendarEvent(
                            id = initial?.id ?: UUID.randomUUID().toString(),
                            title = title.trim(),
                            notes = notes.trim(),
                            timestamp = timestamp,
                            reminderEnabled = reminder,
                            category = category
                        )
                    )
                }
            }) { Text("ذخیره", color = Orange, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (initial != null) {
                    TextButton(onClick = { onDelete(initial) }) { Text("حذف", color = MaterialTheme.colorScheme.error) }
                }
                TextButton(onClick = onDismiss) { Text("انصراف", color = Muted) }
            }
        }
    )
}

private fun startOfToday(): Long {
    val now = java.util.Calendar.getInstance()
    now.set(java.util.Calendar.HOUR_OF_DAY, 0)
    now.set(java.util.Calendar.MINUTE, 0)
    now.set(java.util.Calendar.SECOND, 0)
    now.set(java.util.Calendar.MILLISECOND, 0)
    return now.timeInMillis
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
