package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Whatsapp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AttendanceSubmission
import com.example.data.ContactInquiry
import com.example.data.FeeRow
import com.example.data.SampleStudentResult
import com.example.data.SchoolRepository
import com.example.data.SchoolScreen
import com.example.data.SchoolSettings
import com.example.ui.components.InfoDivider
import com.example.ui.components.SchoolSubScreenTopBar
import com.example.ui.components.launchDialer
import com.example.ui.components.launchEmail
import com.example.ui.components.launchMaps
import com.example.ui.components.launchWhatsApp
import com.example.ui.theme.GurukulCrimson
import com.example.ui.theme.GurukulEmerald
import com.example.ui.theme.GurukulEmeraldSoft
import com.example.ui.theme.GurukulGoldSoft
import com.example.ui.theme.GurukulNavy
import com.example.ui.theme.GurukulSkySurface
import com.example.ui.theme.WhatsappGreen

@Composable
fun FeeDetailsScreen(
    feeStructure: List<FeeRow>,
    selectedFeeClassId: String,
    includeTransport: Boolean,
    onSelectClass: (String) -> Unit,
    onToggleTransport: (Boolean) -> Unit,
    onApplyAdmission: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val activeFee = feeStructure.find { it.id == selectedFeeClassId }
        ?: feeStructure.first()
    val monthlyTotal = activeFee.monthlyTuition + if (includeTransport) activeFee.transportMonthly else 0
    val quarterlyTotal = (monthlyTotal * 3) + activeFee.labOrActivityFee

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SchoolSubScreenTopBar(
            title = "Fee Details",
            subtitle = "Session 2026–27 • Structure & Calculator",
            onBackClick = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    text = "Select Class Group",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    feeStructure.forEach { row ->
                        val selected = row.id == selectedFeeClassId
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectClass(row.id) },
                            label = { Text(row.classGroup) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GurukulNavy,
                                selectedLabelColor = Color.White,
                            ),
                            modifier = Modifier.testTag("fee_chip_${row.id}"),
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "${activeFee.classGroup} Breakdown",
                            style = MaterialTheme.typography.titleLarge,
                            color = GurukulNavy,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FeeLine("One-time Admission Fee", "₹${activeFee.admissionFee}")
                        FeeLine("Annual Development Charges", "₹${activeFee.annualCharges}")
                        FeeLine("Monthly Tuition Fee", "₹${activeFee.monthlyTuition}")
                        FeeLine("Lab / Activity Fee (per quarter)", "₹${activeFee.labOrActivityFee}")
                        InfoDivider(verticalPadding = 8.dp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.DirectionsBus, contentDescription = null, tint = GurukulNavy)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Include Bus Transport", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "₹${activeFee.transportMonthly} / month (optional)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = includeTransport,
                                onCheckedChange = onToggleTransport,
                                modifier = Modifier.testTag("fee_transport_switch"),
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = GurukulNavy),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                    ) {
                        Text(
                            text = "Estimated Quarterly Payable",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "₹$quarterlyTotal",
                            style = MaterialTheme.typography.displayMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "Monthly recurring: ₹$monthlyTotal / month (Tuition${if (includeTransport) " + Transport" else ""})",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onApplyAdmission,
                            colors = ButtonDefaults.buttonColors(containerColor = GurukulCrimson),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Proceed to Admission Form")
                        }
                    }
                }
            }

            item {
                Surface(
                    color = GurukulGoldSoft,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Notice: Fee Payment Last Date has been extended by 10 days without late charges. Sibling concessions are available at the school accounts office.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF78350F),
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun FeeLine(label: String, amount: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = amount,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun TimeTableScreen(
    selectedClass: String,
    selectedDay: String,
    onSelectClass: (String) -> Unit,
    onSelectDay: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val periods = SchoolRepository.getTimeTable(selectedClass, selectedDay)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SchoolSubScreenTopBar(
            title = "Time Table",
            subtitle = "$selectedClass • $selectedDay Schedule",
            onBackClick = onBack,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SchoolRepository.timeTableClasses.forEach { cls ->
                    FilterChip(
                        selected = cls == selectedClass,
                        onClick = { onSelectClass(cls) },
                        label = { Text(cls) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GurukulNavy,
                            selectedLabelColor = Color.White,
                        ),
                        modifier = Modifier.testTag("tt_class_${cls.lowercase().replace(" ", "_")}"),
                    )
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SchoolRepository.weekDays.forEach { day ->
                    FilterChip(
                        selected = day == selectedDay,
                        onClick = { onSelectDay(day) },
                        label = { Text(day) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GurukulCrimson,
                            selectedLabelColor = Color.White,
                        ),
                        modifier = Modifier.testTag("tt_day_${day.lowercase()}"),
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(periods) { period ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (period.isBreak) GurukulSkySurface else MaterialTheme.colorScheme.surface,
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.width(86.dp)) {
                            Text(
                                text = period.periodLabel,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (period.isBreak) GurukulCrimson else GurukulNavy,
                            )
                            Text(
                                text = period.timeRange,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(36.dp)
                                .background(if (period.isBreak) GurukulCrimson else GurukulNavy),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = period.subject,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = period.teacher,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ResultsScreen(
    rollInput: String,
    result: SampleStudentResult?,
    searched: Boolean,
    onRollChange: (String) -> Unit,
    onSearch: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SchoolSubScreenTopBar(
            title = "Exam Results",
            subtitle = "Sample preview • Try Roll 101, 102, or 103",
            onBackClick = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Surface(
                    color = GurukulGoldSoft,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Sample Preview Mode: Official CBSE marksheets are distributed by the school examination cell. Try roll numbers 101, 102, or 103 to preview the digital report card format.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF78350F),
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = rollInput,
                        onValueChange = onRollChange,
                        label = { Text("Roll Number or Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("results_search_input"),
                    )
                    Button(
                        onClick = onSearch,
                        colors = ButtonDefaults.buttonColors(containerColor = GurukulNavy),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("results_search_button"),
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = "Search result")
                    }
                }
            }

            if (result != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(GurukulNavy)
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = Color(0xFFFCD34D),
                                    modifier = Modifier.size(30.dp),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = result.studentName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                    )
                                    Text(
                                        text = "Roll ${result.rollNumber} • ${result.className} • ${result.session}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.85f),
                                    )
                                }
                                Surface(
                                    color = GurukulEmerald,
                                    shape = RoundedCornerShape(50),
                                ) {
                                    Text(
                                        text = "Grade ${result.overallGrade}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                            Column(modifier = Modifier.padding(16.dp)) {
                                result.marks.forEachIndexed { idx, mark ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = mark.subject,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Text(
                                            text = "${mark.obtained} / ${mark.maxMarks}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = GurukulNavy,
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Surface(
                                            color = GurukulSkySurface,
                                            shape = RoundedCornerShape(6.dp),
                                        ) {
                                            Text(
                                                text = mark.grade,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = GurukulNavy,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            )
                                        }
                                    }
                                    if (idx < result.marks.lastIndex) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    }
                                }
                                InfoDivider(verticalPadding = 10.dp)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column {
                                        Text("Total Marks", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            "${result.totalObtained} / ${result.totalMax}",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = GurukulNavy,
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Percentage", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            String.format("%.1f%%", result.percentage),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = GurukulCrimson,
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Attendance", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            "${result.attendancePercent}%",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = GurukulEmerald,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (searched) {
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Text(
                            text = "No sample record found for \"$rollInput\". Try 101, 102, or 103.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TeacherAttendanceScreen(
    submissions: List<AttendanceSubmission>,
    onSubmitAttendance: (
        teacherName: String,
        staffId: String,
        classOrShift: String,
        remarks: String,
        photoUri: Uri,
    ) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var teacherName by remember { mutableStateOf("") }
    var staffId by remember { mutableStateOf("") }
    var selectedShift by remember { mutableStateOf("Morning Assembly") }
    var remarks by remember { mutableStateOf("") }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    // Zero-permission Android Photo Picker (Google Play Policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            selectedPhotoUri = uri
            errorMsg = null
        }
    }

    val shifts = listOf("Morning Assembly", "First Half", "Full Day")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SchoolSubScreenTopBar(
            title = "Teacher Attendance",
            subtitle = "Daily Photo Check-In Portal",
            onBackClick = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Upload Attendance Photo",
                            style = MaterialTheme.typography.titleLarge,
                            color = GurukulNavy,
                        )
                        Text(
                            text = "Select a campus arrival photo using the Android Photo Picker — no broad storage permissions required.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(GurukulSkySurface)
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                    )
                                }
                                .testTag("attendance_photo_picker_box"),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selectedPhotoUri != null) {
                                AsyncImage(
                                    model = selectedPhotoUri,
                                    contentDescription = stringResource(R.string.cd_selected_attendance_photo),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Rounded.AddPhotoAlternate,
                                        contentDescription = null,
                                        tint = GurukulNavy,
                                        modifier = Modifier.size(44.dp),
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Tap to choose photo",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = GurukulNavy,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = teacherName,
                            onValueChange = {
                                teacherName = it
                                errorMsg = null
                            },
                            label = { Text("Teacher Full Name *") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("attendance_teacher_name_input"),
                        )

                        OutlinedTextField(
                            value = staffId,
                            onValueChange = {
                                staffId = it
                                errorMsg = null
                            },
                            label = { Text("Staff ID *") },
                            placeholder = { Text("e.g. GVM-T08") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("attendance_staff_id_input"),
                        )

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            shifts.forEach { shift ->
                                FilterChip(
                                    selected = shift == selectedShift,
                                    onClick = { selectedShift = shift },
                                    label = { Text(shift) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GurukulNavy,
                                        selectedLabelColor = Color.White,
                                    ),
                                )
                            }
                        }

                        OutlinedTextField(
                            value = remarks,
                            onValueChange = { remarks = it },
                            label = { Text("Remarks (Optional)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        if (errorMsg != null) {
                            Text(
                                text = errorMsg!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = GurukulCrimson,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }

                        Button(
                            onClick = {
                                when {
                                    selectedPhotoUri == null -> errorMsg = "Please select an attendance photo first."
                                    teacherName.isBlank() -> errorMsg = "Please enter teacher name."
                                    staffId.isBlank() -> errorMsg = "Please enter staff ID."
                                    else -> {
                                        onSubmitAttendance(
                                            teacherName,
                                            staffId,
                                            selectedShift,
                                            remarks,
                                            selectedPhotoUri!!,
                                        )
                                        teacherName = ""
                                        staffId = ""
                                        remarks = ""
                                        selectedPhotoUri = null
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GurukulCrimson),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("attendance_submit_button"),
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Record Attendance Check-In")
                        }
                    }
                }
            }

            if (submissions.isNotEmpty()) {
                item {
                    Text(
                        text = "Recent Check-Ins (This Session)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                items(submissions, key = { it.id }) { item ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = GurukulEmeraldSoft),
                        border = BorderStroke(1.dp, GurukulEmerald.copy(alpha = 0.35f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AsyncImage(
                                model = item.photoUri,
                                contentDescription = item.teacherName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = GurukulEmerald,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${item.teacherName} (${item.staffId})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Text(
                                    text = "${item.classOrShift} • ${item.remarks}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = item.timestamp,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GurukulEmerald,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OnlineServicesHubScreen(
    isAdminLoggedIn: Boolean = false,
    onNavigate: (SchoolScreen) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val services = listOf(
        Triple(
            if (isAdminLoggedIn) "Admin Control Panel" else "Admin Login",
            "Control notices, admissions, fees & settings",
            Icons.Rounded.AdminPanelSettings to if (isAdminLoggedIn) SchoolScreen.AdminDashboard else SchoolScreen.AdminLogin,
        ),
        Triple("Teacher Attendance", "Upload daily check-in photo", Icons.Rounded.CameraAlt to SchoolScreen.TeacherAttendance),
        Triple("Admission Form", "Session 2026–27 inquiry", Icons.Rounded.Assignment to SchoolScreen.Admission),
        Triple("Fee Details", "Class-wise fee calculator", Icons.Rounded.CurrencyRupee to SchoolScreen.FeeDetails),
        Triple("Time Table", "Daily class schedule", Icons.Rounded.Schedule to SchoolScreen.TimeTable),
        Triple("Exam Results", "Sample report card preview", Icons.Rounded.EmojiEvents to SchoolScreen.Results),
        Triple("Contact Helpdesk", "Call, email, WhatsApp & map", Icons.Rounded.Call to SchoolScreen.ContactUs),
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SchoolSubScreenTopBar(
            title = "Online Services",
            subtitle = "Digital tools for parents, students & faculty",
            onBackClick = onBack,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(services) { (title, subtitle, iconTarget) ->
                val (icon, target) = iconTarget
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onNavigate(target) }
                        .testTag("online_service_${title.lowercase().replace(" ", "_")}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(GurukulSkySurface),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(icon, contentDescription = null, tint = GurukulNavy, modifier = Modifier.size(26.dp))
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = GurukulCrimson,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ContactUsScreen(
    settings: SchoolSettings = SchoolRepository.defaultSettings,
    inquiries: List<ContactInquiry>,
    onSubmitInquiry: (name: String, phone: String, message: String) -> Unit,
    onMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SchoolSubScreenTopBar(
            title = "Contact Us",
            subtitle = "We are happy to assist parents & visitors",
            onBackClick = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = settings.schoolName,
                            style = MaterialTheme.typography.titleLarge,
                            color = GurukulCrimson,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = GurukulNavy)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = settings.addressFull,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = GurukulNavy)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = settings.officeHours,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = { context.launchDialer(settings.phonePrimary, onMessage) },
                                colors = ButtonDefaults.buttonColors(containerColor = GurukulNavy),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("contact_call_primary_button"),
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Call 1", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { context.launchDialer(settings.phoneSecondary, onMessage) },
                                border = BorderStroke(1.dp, GurukulNavy),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("contact_call_secondary_button"),
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Call 2", maxLines = 1)
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = {
                                    context.launchWhatsApp(
                                        settings.phonePrimary,
                                        "Namaste ${settings.schoolName}, I have an inquiry regarding admissions.",
                                        onMessage,
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = WhatsappGreen),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("contact_whatsapp_button"),
                            ) {
                                Icon(Icons.Rounded.Whatsapp, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("WhatsApp", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { context.launchMaps(settings.addressFull, onMessage) },
                                border = BorderStroke(1.dp, GurukulNavy),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("contact_maps_button"),
                            ) {
                                Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Directions", maxLines = 1)
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                context.launchEmail(
                                    settings.email,
                                    "Inquiry - ${settings.schoolName}",
                                    onMessage,
                                )
                            },
                            border = BorderStroke(1.dp, GurukulCrimson),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("contact_email_button"),
                        ) {
                            Icon(Icons.Rounded.Email, contentDescription = null, tint = GurukulCrimson, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(settings.email, color = GurukulCrimson, maxLines = 1)
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "Send a Quick Message",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = GurukulNavy,
                        )
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it; error = null },
                            label = { Text("Your Name *") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it.filter { ch -> ch.isDigit() }.take(10); error = null },
                            label = { Text("Phone Number *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = msg,
                            onValueChange = { msg = it; error = null },
                            label = { Text("Message *") },
                            minLines = 3,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (error != null) {
                            Text(error!!, style = MaterialTheme.typography.bodySmall, color = GurukulCrimson)
                        }
                        Button(
                            onClick = {
                                when {
                                    name.isBlank() -> error = "Please enter your name."
                                    phone.length < 10 -> error = "Please enter a 10-digit phone number."
                                    msg.isBlank() -> error = "Please enter your message."
                                    else -> {
                                        onSubmitInquiry(name, phone, msg)
                                        name = ""
                                        phone = ""
                                        msg = ""
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GurukulCrimson),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("contact_send_message_button"),
                        ) {
                            Text("Send Message")
                        }
                    }
                }
            }

            if (inquiries.isNotEmpty()) {
                item {
                    Text(
                        text = "Sent Messages (This Session)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                items(inquiries, key = { it.id }) { inquiry ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = GurukulEmeraldSoft),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "${inquiry.name} • ${inquiry.phone}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(text = inquiry.message, style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = inquiry.timestamp,
                                style = MaterialTheme.typography.labelSmall,
                                color = GurukulEmerald,
                            )
                        }
                    }
                }
            }
        }
    }
}
