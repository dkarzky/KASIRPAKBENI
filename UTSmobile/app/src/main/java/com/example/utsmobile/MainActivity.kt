package com.example.utsmobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Notifications

import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.utsmobile.ui.theme.UTSmobileTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Checkbox
import androidx.compose.ui.unit.dp
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UTSmobileTheme {
                MainScreen()
            }
        }
    }
}

data class BottomNavItem(val title: String, val icon: Any, val route: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val topAppBarColor = Color(0xFF00BCD4) // Hex color for Cyan
    val bottomAppBarColor = Color(0xFF00BCD4)
    val items = listOf(
        BottomNavItem("Home", R.drawable.home_24px, "home"),
        BottomNavItem("Learning", R.drawable.menu_book_24px, "learning"),
        BottomNavItem("Quiz", R.drawable.quiz_24px, "quiz"),
        BottomNavItem("Progress", R.drawable.school_24px, "progress"),
        BottomNavItem("Profile", R.drawable.account_circle_24px, "profile")
    )
    var selectedItemIndex by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("My App") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = topAppBarColor)
            )
        },
        bottomBar = {
            BottomAppBar(containerColor = bottomAppBarColor) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEachIndexed { index, item ->
                        IconButton(onClick = { selectedItemIndex = index }) {
                            when (item.icon) {
                                is Int -> Icon(painterResource(id = item.icon), contentDescription = item.title)
                                is ImageVector -> Icon(item.icon, contentDescription = item.title)
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        when (selectedItemIndex) {
            0 -> HomeScreen(Modifier.padding(innerPadding), snackbarHostState)
            1 -> LearningScreen(Modifier.padding(innerPadding))
            2 -> QuizScreen(Modifier.padding(innerPadding))
            3 -> ProgressScreen(Modifier.padding(innerPadding))
            4 -> ProfileScreen(Modifier.padding(innerPadding))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(modifier: Modifier = Modifier, snackbarHostState: SnackbarHostState) {
    val coroutineScope = rememberCoroutineScope()

    // State for reminder
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    // Initialize with current date/time
    val calendar = Calendar.getInstance()

    // State for selected date and time
    var selectedDate by remember { mutableStateOf(calendar.timeInMillis) }
    var selectedHour by remember { mutableStateOf(calendar.get(Calendar.HOUR_OF_DAY)) }
    var selectedMinute by remember { mutableStateOf(calendar.get(Calendar.MINUTE)) }

    // Formatted date and time for display
    val dateFormatter = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
    val timeFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())

    // State for whether a reminder has been set
    var reminderSet by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        GreetingCard(name = "Dinda")

        Spacer(modifier = Modifier.height(24.dp))

        // Study Reminder Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFE0F7FA) // Light Cyan
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Icon(
                        Icons.Default.Notifications,
                        contentDescription = "Reminder Icon",
                        tint = Color(0xFF00BCD4),
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = "Pengingat Belajar",
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00BCD4)
                        )
                    )
                }

                if (reminderSet) {
                    Text(
                        text = "Jadwal belajar diatur pada:",
                        style = TextStyle(fontSize = 16.sp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Text(
                        text = dateFormatter.format(Date(selectedDate)),
                        style = TextStyle(fontWeight = FontWeight.Medium, fontSize = 16.sp),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )

                    Text(
                        text = "Pukul ${timeFormatter.format(Calendar.getInstance().apply {
                            set(Calendar.HOUR_OF_DAY, selectedHour)
                            set(Calendar.MINUTE, selectedMinute)
                        }.time)}",
                        style = TextStyle(fontWeight = FontWeight.Medium, fontSize = 16.sp),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                } else {
                    Text(
                        text = "Belum ada jadwal pengingat belajar",
                        style = TextStyle(fontSize = 16.sp),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Date Picker Button
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF00BCD4)
                        )
                    ) {
                        Icon(
                            Icons.Default.DateRange,
                            contentDescription = "Select Date",
                            modifier = Modifier.padding(end = 4.dp)
                        )
                        Text("Pilih Tanggal")
                    }

                    // Time Picker Button
                    OutlinedButton(
                        onClick = { showTimePicker = true },
                        modifier = Modifier.weight(1f).padding(start = 8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF00BCD4)
                        )
                    ) {
                        Icon(
                            painterResource(id = R.drawable.timer_24px),
                            contentDescription = "Select Time",
                            modifier = Modifier.padding(end = 4.dp)
                        )
                        Text("Pilih Waktu")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Set Reminder Button
                Button(
                    onClick = {
                        reminderSet = true
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Pengingat belajar telah diatur!")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00BCD4)
                    )
                ) {
                    Text("Atur Pengingat Belajar")
                }
            }
        }

        // DatePicker Dialog
        if (showDatePicker) {
            val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDate)

            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let {
                            selectedDate = it
                        }
                        showDatePicker = false
                    }) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text("Batal")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }

        // TimePicker Dialog
        if (showTimePicker) {
            val timePickerState = rememberTimePickerState(
                initialHour = selectedHour,
                initialMinute = selectedMinute
            )

            TimePickerDialog(
                onDismissRequest = { showTimePicker = false },
                onConfirm = {
                    selectedHour = timePickerState.hour
                    selectedMinute = timePickerState.minute
                    showTimePicker = false
                }
            ) {
                TimePicker(
                    state = timePickerState,
                    colors = TimePickerDefaults.colors(
                        timeSelectorSelectedContainerColor = Color(0xFF00BCD4),
                        timeSelectorSelectedContentColor = Color.White
                    )
                )
            }
        }
    }
}

@Composable
fun TimePickerDialog(
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Pilih Waktu",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                )

                content()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismissRequest) {
                        Text("Batal")
                    }
                    TextButton(onClick = {
                        onConfirm()
                    }) {
                        Text("OK")
                    }
                }
            }
        }
    }
}

@Composable
fun GreetingCard(name: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE0F7FA) // Light Cyan
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Halo, $name!",
                style = TextStyle(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00BCD4) // Cyan
                )
            )
            Text(
                text = "Yuk lanjutkan belajar hari ini!",
                style = TextStyle(
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
fun LearningScreen(modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    var selectedSubject by remember { mutableStateOf("Matematika") }
    val subjects = listOf("Matematika", "IPA", "Bahasa Indonesia")

    // State for checkboxes
    var kelas1Selected by remember { mutableStateOf(true) }
    var kelas2Selected by remember { mutableStateOf(true) }
    var kelas3Selected by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "Materi Pembelajaran",
            style = TextStyle(
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00BCD4)
            ),
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Subject Selection Dropdown
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFE0F7FA)
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 4.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Pilih Mata Pelajaran:",
                    style = TextStyle(
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp
                    ),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Box {
                    // The spinner trigger
                    Button(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00BCD4)
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(selectedSubject)
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Dropdown Arrow"
                            )
                        }
                    }

                    // Dropdown menu
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                    ) {
                        subjects.forEach { subject ->
                            DropdownMenuItem(
                                text = { Text(subject) },
                                onClick = {
                                    selectedSubject = subject
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                // Checkboxes for grade selection
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Filter Kelas:",
                    style = TextStyle(
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp
                    ),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = kelas1Selected,
                            onCheckedChange = { kelas1Selected = it }
                        )
                        Text("Kelas 1")
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = kelas2Selected,
                            onCheckedChange = { kelas2Selected = it }
                        )
                        Text("Kelas 2")
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = kelas3Selected,
                            onCheckedChange = { kelas3Selected = it }
                        )
                        Text("Kelas 3")
                    }
                }
            }
        }

        // Content based on selected subject
        Spacer(modifier = Modifier.height(16.dp))

        when(selectedSubject) {
            "Matematika" -> MathContent(kelas1Selected, kelas2Selected, kelas3Selected)
            "IPA" -> ScienceContent(kelas1Selected, kelas2Selected, kelas3Selected)
            "Bahasa Indonesia" -> IndonesianContent(kelas1Selected, kelas2Selected, kelas3Selected)
        }

        Spacer(modifier = Modifier.weight(1f))

        // Button at the bottom
        Button(
            onClick = { /* Action for the button */ },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00BCD4)
            )
        ) {
            Text(
                text = "Mulai Belajar",
                style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}

@Composable
fun MathContent(showKelas1: Boolean, showKelas2: Boolean, showKelas3: Boolean) {
    // Need to import these for LazyColumn
    // import androidx.compose.foundation.lazy.LazyColumn
    // import androidx.compose.foundation.lazy.items

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Matematika",
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00BCD4)
                ),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            LazyColumn {
                if (showKelas1) {
                    item {
                        SubjectSectionHeader(title = "Kelas 1")
                        SubjectListItem(title = "Bilangan 1-20")
                        SubjectListItem(title = "Tambah Kurang")
                        SubjectListItem(title = "Bangun Datar")
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                if (showKelas2) {
                    item {
                        SubjectSectionHeader(title = "Kelas 2")
                        SubjectListItem(title = "Bilangan s.d. 500")
                        SubjectListItem(title = "Kali Bagi")
                        SubjectListItem(title = "Ukur Panjang Berat")
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                if (showKelas3) {
                    item {
                        SubjectSectionHeader(title = "Kelas 3")
                        SubjectListItem(title = "Bilangan s.d. 10 Ribu")
                        SubjectListItem(title = "Pecahan")
                        SubjectListItem(title = "Ukur Waktu")
                    }
                }
            }
        }
    }
}

@Composable
fun ScienceContent(showKelas1: Boolean, showKelas2: Boolean, showKelas3: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "IPA",
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00BCD4)
                ),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            LazyColumn {
                if (showKelas1) {
                    item {
                        SubjectSectionHeader(title = "Kelas 1")
                        SubjectListItem(title = "Tubuhku")
                        SubjectListItem(title = "Hewan Tumbuhan")
                        SubjectListItem(title = "Benda di Sekitar")
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                if (showKelas2) {
                    item {
                        SubjectSectionHeader(title = "Kelas 2")
                        SubjectListItem(title = "Ciri Makhluk Hidup")
                        SubjectListItem(title = "Kenampakan Alam")
                        SubjectListItem(title = "Sumber Energi")
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                if (showKelas3) {
                    item {
                        SubjectSectionHeader(title = "Kelas 3")
                        SubjectListItem(title = "Daur Hidup")
                        SubjectListItem(title = "Lingkungan")
                        SubjectListItem(title = "Gaya Gerak")
                    }
                }
            }
        }
    }
}

@Composable
fun IndonesianContent(showKelas1: Boolean, showKelas2: Boolean, showKelas3: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Bahasa Indonesia",
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00BCD4)
                ),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            LazyColumn {
                if (showKelas1) {
                    item {
                        SubjectSectionHeader(title = "Kelas 1")
                        SubjectListItem(title = "Mengenal Huruf")
                        SubjectListItem(title = "Menulis Sederhana")
                        SubjectListItem(title = "Dengar Cerita")
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                if (showKelas2) {
                    item {
                        SubjectSectionHeader(title = "Kelas 2")
                        SubjectListItem(title = "Membaca Lancar")
                        SubjectListItem(title = "Menulis Kalimat")
                        SubjectListItem(title = "Bercerita")
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                if (showKelas3) {
                    item {
                        SubjectSectionHeader(title = "Kelas 3")
                        SubjectListItem(title = "Baca Beragam Teks")
                        SubjectListItem(title = "Menulis Paragraf")
                        SubjectListItem(title = "Berdiskusi")
                    }
                }
            }
        }
    }
}

@Composable
fun SubjectSectionHeader(title: String) {
    Text(
        text = title,
        style = TextStyle(
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF00ACC1)
        ),
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
fun SubjectListItem(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = R.drawable.menu_book_24px),
            contentDescription = null,
            tint = Color(0xFF00BCD4),
            modifier = Modifier
                .padding(end = 8.dp)
                .size(16.dp)
        )
        Text(
            text = title,
            style = TextStyle(fontSize = 14.sp)
        )
    }
}

// Add necessary imports at the top of the file
// import androidx.compose.foundation.lazy.LazyColumn
// import androidx.compose.foundation.lazy.items
// import androidx.compose.material3.Checkbox
// import androidx.compose.ui.Alignment
// import androidx.compose.ui.unit.dp


@Composable
fun QuizScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // State for selected answer
    var selectedOption by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "Quiz Matematika",
            style = TextStyle(
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00BCD4)
            ),
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Quiz card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFE0F7FA)
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 4.dp
            )
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                // Question
                Text(
                    text = "Pertanyaan:",
                    style = TextStyle(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFF00BCD4)
                    ),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = "Hasil dari 7 × 8 = ... ?",
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Answer options with radio buttons
                Text(
                    text = "Pilih jawaban yang benar:",
                    style = TextStyle(
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp
                    ),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Radio options
                RadioButtonOption(
                    text = "A. 54",
                    selected = selectedOption == 1,
                    onSelect = { selectedOption = 1 }
                )

                RadioButtonOption(
                    text = "B. 56",
                    selected = selectedOption == 2,
                    onSelect = { selectedOption = 2 }
                )

                RadioButtonOption(
                    text = "C. 58",
                    selected = selectedOption == 3,
                    onSelect = { selectedOption = 3 }
                )

                RadioButtonOption(
                    text = "D. 62",
                    selected = selectedOption == 4,
                    onSelect = { selectedOption = 4 }
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // SnackbarHost to show the result
        SnackbarHost(hostState = snackbarHostState)

        // Confirm button
        Button(
            onClick = {
                if (selectedOption == null) {
                    // Show toast if no option selected
                    Toast.makeText(
                        context,
                        "Silakan pilih jawaban terlebih dahulu!",
                        Toast.LENGTH_SHORT
                    ).show()
                } else if (selectedOption == 2) { // 56 is the correct answer (7 × 8 = 56)
                    // Navigate to MainActivity2 if correct
                    val intent = Intent(context, MainActivity2::class.java)
                    context.startActivity(intent)
                } else {
                    // Show snackbar if wrong answer
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(
                            message = "Jawaban salah, coba lagi!",
                            duration = SnackbarDuration.Short
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00BCD4)
            )
        ) {
            Text(
                text = "Konfirmasi Jawaban",
                style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}

@Composable
fun RadioButtonOption(
    text: String,
    selected: Boolean,
    onSelect: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onSelect() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onSelect,
            colors = RadioButtonDefaults.colors(
                selectedColor = Color(0xFF00BCD4)
            )
        )
        Text(
            text = text,
            style = TextStyle(fontSize = 16.sp),
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

@Composable
fun ProgressScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "Progress",
            style = TextStyle(
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00BCD4)
            ),
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Text("Progress tracking content will appear here")
    }
}

@Composable
fun ProfileScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "Profile",
            style = TextStyle(
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00BCD4)
            ),
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Text("User profile information will appear here")
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    UTSmobileTheme {
        MainScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingCardPreview() {
    UTSmobileTheme {
        GreetingCard(name = "Dinda")
    }
}

@Preview(showBackground = true)
@Composable
fun LearningScreenPreview() {
    UTSmobileTheme {
        LearningScreen()
    }
}