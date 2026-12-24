package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.AttendanceSubmission
import com.example.data.ContactInquiry
import com.example.data.SampleStudentResult
import com.example.data.SchoolSettings
import com.example.data.SubjectMark
import com.example.ui.components.launchDialer
import com.example.ui.theme.GurukulCrimson
import com.example.ui.theme.GurukulEmerald
import com.example.ui.theme.GurukulEmeraldSoft
import com.example.ui.theme.GurukulGoldSoft
import com.example.ui.theme.GurukulNavy

@Composable
fun EmptyAdminState(icon: ImageVector, title: String, subtitle: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(46.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun AdminAttendanceTab(
    items: List<AttendanceSubmission>,
    onToggleVerified: (String) -> Unit,
    onDelete: (String) -> Unit,
) {
    if (items.isEmpty()) {
        EmptyAdminState(Icons.Rounded.CameraAlt, "No attendance uploads yet", "Teacher photo check-ins will appear here for verification.")
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(items, key = { it.id }) { entry ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = entry.photoUri,
                        contentDescription = entry.teacherName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.LightGray),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${entry.teacherName} (${entry.staffId})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${entry.classOrShift} • ${entry.remarks}", style = MaterialTheme.typography.bodySmall)
                        Text(entry.timestamp, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(
                                onClick = { onToggleVerified(entry.id) },
                                border = BorderStroke(1.dp, if (entry.isVerified) GurukulEmerald else GurukulNavy),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                if (entry.isVerified) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = GurukulEmerald, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(if (entry.isVerified) "Verified" else "Verify", color = if (entry.isVerified) GurukulEmerald else GurukulNavy)
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            IconButton(onClick = { onDelete(entry.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete attendance", tint = GurukulCrimson)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminResultsTab(
    results: List<SampleStudentResult>,
    onDelete: (String) -> Unit,
) {
    if (results.isEmpty()) {
        EmptyAdminState(Icons.Rounded.EmojiEvents, "No exam results yet", "Tap + to publish a student marksheet.")
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(results, key = { it.rollNumber }) { res ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${res.studentName} • Roll ${res.rollNumber}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${res.className} • ${res.totalObtained}/${res.totalMax} (${String.format("%.1f%%", res.percentage)}) • Grade ${res.overallGrade}", style = MaterialTheme.typography.bodySmall, color = GurukulNavy)
                        Text("Attendance: ${res.attendancePercent}% • ${res.session}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onDelete(res.rollNumber) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete result", tint = GurukulCrimson)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminMessagesTab(
    inquiries: List<ContactInquiry>,
    onToggleResolved: (String) -> Unit,
    onDelete: (String) -> Unit,
    onMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    if (inquiries.isEmpty()) {
        EmptyAdminState(Icons.Rounded.Email, "No messages yet", "Quick messages sent from Contact Us will show up here.")
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(inquiries, key = { it.id }) { msg ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(msg.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.weight(1f))
                        Surface(
                            color = if (msg.isResolved) GurukulEmeraldSoft else GurukulGoldSoft,
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = if (msg.isResolved) "Resolved" else "Open",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (msg.isResolved) GurukulEmerald else Color(0xFF92400E),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                    Text(msg.message, style = MaterialTheme.typography.bodyMedium)
                    Text("${msg.phone} • ${msg.timestamp}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(onClick = { context.launchDialer(msg.phone, onMessage) }) {
                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Call")
                        }
                        OutlinedButton(onClick = { onToggleResolved(msg.id) }) {
                            Text(if (msg.isResolved) "Reopen" else "Mark Resolved")
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = { onDelete(msg.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete message", tint = GurukulCrimson)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminSettingsTab(
    settings: SchoolSettings,
    adminName: String,
    adminUsername: String,
    onSaveSettings: (SchoolSettings) -> Unit,
    onUpdateAdminProfile: (String, String) -> Result<*>,
    onChangePassword: (String, String) -> Result<Unit>,
) {
    var schoolName by remember(settings) { mutableStateOf(settings.schoolName) }
    var affiliation by remember(settings) { mutableStateOf(settings.affiliation) }
    var trustName by remember(settings) { mutableStateOf(settings.trustName) }
    var hindiMotto by remember(settings) { mutableStateOf(settings.hindiMotto) }
    var englishTagline by remember(settings) { mutableStateOf(settings.englishTagline) }
    var email by remember(settings) { mutableStateOf(settings.email) }
    var phone1 by remember(settings) { mutableStateOf(settings.phonePrimary) }
    var phone2 by remember(settings) { mutableStateOf(settings.phoneSecondary) }
    var addressFull by remember(settings) { mutableStateOf(settings.addressFull) }
    var officeHours by remember(settings) { mutableStateOf(settings.officeHours) }
    var activeSession by remember(settings) { mutableStateOf(settings.activeSession) }
    var admissionOpen by remember(settings) { mutableStateOf(settings.admissionOpen) }

    var aName by remember(adminName) { mutableStateOf(adminName) }
    var aUser by remember(adminUsername) { mutableStateOf(adminUsername) }
    var curPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var secStatus by remember { mutableStateOf<String?>(null) }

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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("School Branding & Contact Info", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = GurukulNavy)
                    OutlinedTextField(value = schoolName, onValueChange = { schoolName = it }, label = { Text("School Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = affiliation, onValueChange = { affiliation = it }, label = { Text("Affiliation Pill") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = trustName, onValueChange = { trustName = it }, label = { Text("Trust Subtitle") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = hindiMotto, onValueChange = { hindiMotto = it }, label = { Text("Hindi Motto") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = englishTagline, onValueChange = { englishTagline = it }, label = { Text("Footer Tagline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = activeSession, onValueChange = { activeSession = it }, label = { Text("Active Session") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Admission Open Banner", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Switch(checked = admissionOpen, onCheckedChange = { admissionOpen = it }, modifier = Modifier.testTag("admin_admission_toggle"))
                    }
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Official Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = phone1, onValueChange = { phone1 = it }, label = { Text("Phone 1") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = phone2, onValueChange = { phone2 = it }, label = { Text("Phone 2") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = addressFull, onValueChange = { addressFull = it }, label = { Text("Full Address") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = officeHours, onValueChange = { officeHours = it }, label = { Text("Office Hours") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                    Button(
                        onClick = {
                            onSaveSettings(
                                settings.copy(
                                    schoolName = schoolName.trim().ifBlank { settings.schoolName },
                                    affiliation = affiliation.trim().ifBlank { settings.affiliation },
                                    trustName = trustName.trim().ifBlank { settings.trustName },
                                    hindiMotto = hindiMotto.trim().ifBlank { settings.hindiMotto },
                                    englishTagline = englishTagline.trim().ifBlank { settings.englishTagline },
                                    email = email.trim().ifBlank { settings.email },
                                    phonePrimary = phone1.trim().ifBlank { settings.phonePrimary },
                                    phoneSecondary = phone2.trim().ifBlank { settings.phoneSecondary },
                                    addressFull = addressFull.trim().ifBlank { settings.addressFull },
                                    addressShort = addressFull.trim().ifBlank { settings.addressShort },
                                    officeHours = officeHours.trim().ifBlank { settings.officeHours },
                                    activeSession = activeSession.trim().ifBlank { settings.activeSession },
                                    admissionOpen = admissionOpen,
                                ),
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GurukulNavy),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_save_settings_button"),
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save School Settings")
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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = GurukulCrimson)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Admin Account & Password", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = GurukulCrimson)
                    }
                    OutlinedTextField(value = aName, onValueChange = { aName = it }, label = { Text("Admin Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = aUser, onValueChange = { aUser = it }, label = { Text("Username / Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedButton(
                        onClick = {
                            val r = onUpdateAdminProfile(aName, aUser)
                            secStatus = r.exceptionOrNull()?.message ?: "Profile saved."
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Update Admin Profile") }

                    OutlinedTextField(value = curPass, onValueChange = { curPass = it }, label = { Text("Current Password") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newPass, onValueChange = { newPass = it }, label = { Text("New Password (min 6 chars)") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                    if (secStatus != null) {
                        Text(secStatus!!, style = MaterialTheme.typography.bodySmall, color = GurukulNavy, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = {
                            val res = onChangePassword(curPass, newPass)
                            secStatus = res.exceptionOrNull()?.message ?: "Password updated securely."
                            if (res.isSuccess) {
                                curPass = ""
                                newPass = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GurukulCrimson),
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Change Password") }
                }
            }
        }
    }
}

@Composable
fun ResultEditorDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Int, List<SubjectMark>) -> Unit,
) {
    var roll by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var cls by remember { mutableStateOf("Class X") }
    var father by remember { mutableStateOf("") }
    var attendance by remember { mutableStateOf("92") }
    var eng by remember { mutableStateOf("85") }
    var hin by remember { mutableStateOf("88") }
    var math by remember { mutableStateOf("90") }
    var sci by remember { mutableStateOf("86") }
    var sst by remember { mutableStateOf("84") }

    fun gradeFor(score: Int) = when {
        score >= 90 -> "A+"
        score >= 80 -> "A"
        score >= 70 -> "B+"
        score >= 60 -> "B"
        score >= 50 -> "C"
        else -> "D"
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Publish Student Result", style = MaterialTheme.typography.titleLarge, color = GurukulNavy)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = roll, onValueChange = { roll = it }, label = { Text("Roll *") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = cls, onValueChange = { cls = it }, label = { Text("Class") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Student Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = father, onValueChange = { father = it }, label = { Text("Father Name") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = attendance, onValueChange = { attendance = it.filter { c -> c.isDigit() } }, label = { Text("Attend %") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(0.7f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = eng, onValueChange = { eng = it.filter { c -> c.isDigit() } }, label = { Text("Eng") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = hin, onValueChange = { hin = it.filter { c -> c.isDigit() } }, label = { Text("Hin") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = math, onValueChange = { math = it.filter { c -> c.isDigit() } }, label = { Text("Math") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = sci, onValueChange = { sci = it.filter { c -> c.isDigit() } }, label = { Text("Sci") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = sst, onValueChange = { sst = it.filter { c -> c.isDigit() } }, label = { Text("SST") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = {
                            if (roll.isNotBlank() && name.isNotBlank()) {
                                val marks = listOf(
                                    "English" to (eng.toIntOrNull() ?: 0).coerceIn(0, 100),
                                    "Hindi" to (hin.toIntOrNull() ?: 0).coerceIn(0, 100),
                                    "Mathematics" to (math.toIntOrNull() ?: 0).coerceIn(0, 100),
                                    "Science" to (sci.toIntOrNull() ?: 0).coerceIn(0, 100),
                                    "Social Studies" to (sst.toIntOrNull() ?: 0).coerceIn(0, 100),
                                ).map { (sub, s) -> SubjectMark(sub, 100, s, gradeFor(s)) }
                                onSave(roll, name, cls, father, attendance.toIntOrNull() ?: 90, marks)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GurukulCrimson),
                    ) { Text("Publish") }
                }
            }
        }
    }
}
