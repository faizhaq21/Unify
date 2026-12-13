package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CourseEntity
import com.example.data.model.Exam
import com.example.ui.theme.UnifeyAmber
import com.example.ui.theme.UnifeyPrimary
import com.example.ui.theme.UnifeySecondary
import com.example.ui.theme.UnifeySuccess

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcademicScreen(
    courses: List<CourseEntity>,
    exams: List<Exam>,
    selectedDay: Int,
    onSelectDay: (Int) -> Unit,
    showAddDialog: Boolean,
    onToggleAddDialog: (Boolean) -> Unit,
    onAddCourse: (String, String, String, Int, String, String, String, Int) -> Unit,
    onDeleteCourse: (CourseEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val days = listOf(
        1 to "Pzt",
        2 to "Sal",
        3 to "Çar",
        4 to "Per",
        5 to "Cum"
    )

    var currentViewSection by remember { mutableIntStateOf(0) } // 0: Ders Programı, 1: Sınavlar, 2: GNO Simülatörü

    Scaffold(
        modifier = modifier.testTag("academic_screen"),
        floatingActionButton = {
            if (currentViewSection == 0) {
                FloatingActionButton(
                    onClick = { onToggleAddDialog(true) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("add_course_fab")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Ders Ekle")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Sub-Section Tabs
            PrimaryTabRow(
                selectedTabIndex = currentViewSection,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Tab(
                    selected = currentViewSection == 0,
                    onClick = { currentViewSection = 0 },
                    text = { Text("Ders Programı", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = currentViewSection == 1,
                    onClick = { currentViewSection = 1 },
                    text = { Text("Sınav & Ödev", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.AutoMirrored.Filled.EventNote, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = currentViewSection == 2,
                    onClick = { currentViewSection = 2 },
                    text = { Text("GNO Hesapla", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.Calculate, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
            }

            when (currentViewSection) {
                0 -> {
                    // Weekly Day Selector
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        days.forEach { (dayIndex, dayLabel) ->
                            val isSelected = selectedDay == dayIndex
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectDay(dayIndex) }
                                    .testTag("day_tab_$dayIndex"),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = dayLabel,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    val filteredCourses = courses.filter { it.dayOfWeek == selectedDay }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        contentPadding = PaddingValues(bottom = 80.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            val fullDayName = when (selectedDay) {
                                1 -> "Pazartesi"
                                2 -> "Salı"
                                3 -> "Çarşamba"
                                4 -> "Perşembe"
                                else -> "Cuma"
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$fullDayName Dersleri (${filteredCourses.size})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = "Toplam Kredi: ${filteredCourses.sumOf { it.credits }} AKTS",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (filteredCourses.isEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 20.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(32.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(48.dp)
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = "Bu güne ait ders kaydı yok",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                        Text(
                                            text = "Sağ alttaki '+' butonuna dokunarak ders ekleyebilirsin.",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            items(filteredCourses, key = { it.id }) { course ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("course_item_${course.id}"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color(course.colorHex).copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = course.code.take(4),
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 12.sp,
                                                color = Color(course.colorHex)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = course.code,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Surface(
                                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                                    shape = RoundedCornerShape(4.dp)
                                                ) {
                                                    Text(
                                                        text = "${course.credits} Kredi",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = course.name,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "${course.instructor} • ${course.classroom}",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Column(
                                            horizontalAlignment = Alignment.End
                                        ) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = "${course.startTime} - ${course.endTime}",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = { onDeleteCourse(course) },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Dersi Sil",
                                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Exams & Deadlines List
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Text(
                                text = "Güz Dönemi Sınav & Proje Takvimi",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tüm sınav ve ödev teslimlerinizi geri sayım sayacı ile takip edin.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        items(exams) { exam ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = if (exam.daysLeft <= 14) Color(0xFFFEE2E2) else UnifeyAmber.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = "${exam.daysLeft}",
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (exam.daysLeft <= 14) Color(0xFFDC2626) else UnifeyAmber
                                            )
                                            Text(
                                                text = "GÜN",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (exam.daysLeft <= 14) Color(0xFFDC2626) else UnifeyAmber
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = exam.examType,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "${exam.courseCode} - ${exam.courseName}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = "${exam.date} • Saat ${exam.time}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Yer: ${exam.classroom}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // GPA Calculator & Simulator
                    GpaCalculatorView()
                }
            }
        }
    }

    if (showAddDialog) {
        AddCourseDialog(
            onDismiss = { onToggleAddDialog(false) },
            onConfirm = { code, name, teacher, day, start, end, room, credits ->
                onAddCourse(code, name, teacher, day, start, end, room, credits)
            }
        )
    }
}

@Composable
fun GpaCalculatorView() {
    var courseGrade1 by remember { mutableStateOf("AA (4.0)") }
    var courseCredits1 by remember { mutableStateOf("4") }
    var courseGrade2 by remember { mutableStateOf("BA (3.5)") }
    var courseCredits2 by remember { mutableStateOf("3") }
    var courseGrade3 by remember { mutableStateOf("BB (3.0)") }
    var courseCredits3 by remember { mutableStateOf("3") }
    var courseGrade4 by remember { mutableStateOf("AA (4.0)") }
    var courseCredits4 by remember { mutableStateOf("4") }

    val gradeValues = mapOf(
        "AA (4.0)" to 4.0,
        "BA (3.5)" to 3.5,
        "BB (3.0)" to 3.0,
        "CB (2.5)" to 2.5,
        "CC (2.0)" to 2.0,
        "DC (1.5)" to 1.5,
        "DD (1.0)" to 1.0,
        "FF (0.0)" to 0.0
    )

    val c1 = courseCredits1.toDoubleOrNull() ?: 0.0
    val c2 = courseCredits2.toDoubleOrNull() ?: 0.0
    val c3 = courseCredits3.toDoubleOrNull() ?: 0.0
    val c4 = courseCredits4.toDoubleOrNull() ?: 0.0

    val totalCredits = c1 + c2 + c3 + c4
    val totalPoints = (c1 * (gradeValues[courseGrade1] ?: 0.0)) +
            (c2 * (gradeValues[courseGrade2] ?: 0.0)) +
            (c3 * (gradeValues[courseGrade3] ?: 0.0)) +
            (c4 * (gradeValues[courseGrade4] ?: 0.0))

    val calculatedGpa = if (totalCredits > 0) totalPoints / totalCredits else 0.0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Tahmini Dönemlik Not Ortalaması (GNO)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "%.2f".format(calculatedGpa),
                        fontSize = 38.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (calculatedGpa >= 3.50) "🏆 Yüksek Onur Derecesi (Burs ve ÇAP için mükemmel!)" else if (calculatedGpa >= 3.00) "🌟 Onur Derecesi (Burs başvurularına uygun)" else "👍 Geçer Seviye",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        item {
            Text(
                text = "Ders Notu Simülasyonu",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        item {
            GradeRowItem("Yazılım Mühendisliği (4 Kredi)", courseGrade1) { courseGrade1 = it }
        }
        item {
            GradeRowItem("Veritabanı Sistemleri (3 Kredi)", courseGrade2) { courseGrade2 = it }
        }
        item {
            GradeRowItem("Olasılık & İstatistik (3 Kredi)", courseGrade3) { courseGrade3 = it }
        }
        item {
            GradeRowItem("Mobil Uygulama (4 Kredi)", courseGrade4) { courseGrade4 = it }
        }
    }
}

@Composable
fun GradeRowItem(
    title: String,
    currentGrade: String,
    onGradeChange: (String) -> Unit
) {
    val options = listOf("AA (4.0)", "BA (3.5)", "BB (3.0)", "CB (2.5)", "CC (2.0)", "FF (0.0)")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("AA", "BA", "BB", "CB").forEach { gradeKey ->
                    val full = options.firstOrNull { it.startsWith(gradeKey) } ?: "AA (4.0)"
                    val isSelected = currentGrade.startsWith(gradeKey)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) UnifeyPrimary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .clickable { onGradeChange(full) }
                    ) {
                        Text(
                            text = gradeKey,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCourseDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Int, String, String, String, Int) -> Unit
) {
    var code by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var teacher by remember { mutableStateOf("") }
    var day by remember { mutableIntStateOf(1) }
    var start by remember { mutableStateOf("09:30") }
    var end by remember { mutableStateOf("11:20") }
    var room by remember { mutableStateOf("Amfi 1") }
    var credits by remember { mutableStateOf("3") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Yeni Ders Ekle", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Ders Kodu (Örn: CENG 302)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_course_code")
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Ders Adı (Örn: Algoritmalar)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_course_name")
                )
                OutlinedTextField(
                    value = teacher,
                    onValueChange = { teacher = it },
                    label = { Text("Öğretim Üyesi / Hoca") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_course_teacher")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = start,
                        onValueChange = { start = it },
                        label = { Text("Başlangıç") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = end,
                        onValueChange = { end = it },
                        label = { Text("Bitiş") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = room,
                        onValueChange = { room = it },
                        label = { Text("Derslik / Sınıf") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = credits,
                        onValueChange = { credits = it },
                        label = { Text("Kredi (AKTS)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (code.isNotBlank() && name.isNotBlank()) {
                        onConfirm(
                            code,
                            name,
                            teacher.ifBlank { "Bölüm Öğretim Üyesi" },
                            day,
                            start.ifBlank { "09:30" },
                            end.ifBlank { "11:20" },
                            room.ifBlank { "Derslik 1" },
                            credits.toIntOrNull() ?: 3
                        )
                    }
                },
                modifier = Modifier.testTag("btn_save_course")
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}
