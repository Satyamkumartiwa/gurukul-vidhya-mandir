package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.AdminSection
import com.example.data.AdmissionApplication
import com.example.data.AdmissionStatus
import com.example.data.FeeRow
import com.example.data.NoticeCategory
import com.example.data.SchoolNotice
import com.example.data.SchoolSettings
import com.example.data.SubjectMark
import com.example.ui.SchoolUiState
import com.example.ui.components.NewBadge
import com.example.ui.components.launchDialer
import com.example.ui.theme.GurukulCrimson
import com.example.ui.theme.GurukulEmerald
import com.example.ui.theme.GurukulEmeraldSoft
import com.example.ui.theme.GurukulGoldSoft
import com.example.ui.theme.GurukulNavy
import com.example.ui.theme.GurukulSkySurface

@Composable
fun AdminDashboardScreen(
    state: SchoolUiState,
    onSelectSection: (AdminSection) -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit,
    onSaveSettings: (SchoolSettings) -> Unit,
    onUpsertNotice: (String?, String, String, String, NoticeCategory, Boolean, String) -> Unit,
    onToggleNoticeNew: (String) -> Unit,
    onDeleteNotice: (String) -> Unit,
    onUpdateAdmissionStatus: (String, AdmissionStatus) -> Unit,
    onDeleteAdmission: (String) -> Unit,
    onUpdateFeeRow: (FeeRow) -> Unit,
    onToggleAttendanceVerified: (String) -> Unit,
    onDeleteAttendance: (String) -> Unit,
    onAddResult: (String, String, String, String, Int, List<SubjectMark>) -> Unit,
    onDeleteResult: (String) -> Unit,
    onToggleInquiryResolved: (String) -> Unit,
    onDeleteInquiry: (String) -> Unit,
    onUpdateAdminProfile: (String, String) -> Result<*>,
    onChangePassword: (String, String) -> Result<Unit>,
    onMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var noticeDialogTarget by remember { mutableStateOf<SchoolNotice?>(null) }
    var showNewNoticeDialog by remember { mutableStateOf(false) }
    var showNewResultDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            when (state.adminSection) {
                AdminSection.NOTICES -> FloatingActionButton(
                    onClick = {
                        noticeDialogTarget = null
                        showNewNoticeDialog = true
                    },
                    containerColor = GurukulCrimson,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("admin_add_notice_fab"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add Notice")
                }
                AdminSection.RESULTS -> FloatingActionButton(
                    onClick = { showNewResultDialog = true },
                    containerColor = GurukulCrimson,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("admin_add_result_fab"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add Result")
                }
                else -> Unit
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
        ) {
            // Admin Header Bar
            Surface(color = GurukulNavy, shadowElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(GurukulCrimson),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Admin Control Panel",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Text(
                            text = state.adminAccount?.displayName ?: "School Admin",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.84f),
                        )
                    }
                    IconButton(onClick = onLogout, modifier = Modifier.testTag("admin_logout_button")) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Logout Admin", tint = Color.White)
                    }
                }
            }

            // Section Switcher Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AdminSection.entries.forEach { section ->
                    val selected = section == state.adminSection
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectSection(section) },
                        label = { Text(section.label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GurukulCrimson,
                            selectedLabelColor = Color.White,
                        ),
                        modifier = Modifier.testTag("admin_tab_${section.name.lowercase()}"),
                    )
                }
            }

            when (state.adminSection) {
                AdminSection.OVERVIEW -> AdminOverviewTab(
                    state = state,
                    onJump = onSelectSection,
                    onQuickAddNotice = {
                        onSelectSection(AdminSection.NOTICES)
                        noticeDialogTarget = null
                        showNewNoticeDialog = true
                    },
                )
                AdminSection.NOTICES -> AdminNoticesTab(
                    notices = state.notices,
                    onEdit = {
                        noticeDialogTarget = it
                        showNewNoticeDialog = true
                    },
                    onToggleNew = onToggleNoticeNew,
                    onDelete = onDeleteNotice,
                )
                AdminSection.ADMISSIONS -> AdminAdmissionsTab(
                    admissions = state.admissionSubmissions,
                    onUpdateStatus = onUpdateAdmissionStatus,
                    onDelete = onDeleteAdmission,
                    onMessage = onMessage,
                )
                AdminSection.FEES -> AdminFeesTab(
                    fees = state.feeStructure,
                    onSaveFee = onUpdateFeeRow,
                )
                AdminSection.ATTENDANCE -> AdminAttendanceTab(
                    items = state.attendanceSubmissions,
                    onToggleVerified = onToggleAttendanceVerified,
                    onDelete = onDeleteAttendance,
                )
                AdminSection.RESULTS -> AdminResultsTab(
                    results = state.results,
                    onDelete = onDeleteResult,
                )
                AdminSection.MESSAGES -> AdminMessagesTab(
                    inquiries = state.contactInquiries,
                    onToggleResolved = onToggleInquiryResolved,
                    onDelete = onDeleteInquiry,
                    onMessage = onMessage,
                )
                AdminSection.SETTINGS -> AdminSettingsTab(
                    settings = state.settings,
                    adminName = state.adminAccount?.displayName ?: "",
                    adminUsername = state.adminAccount?.username ?: "",
                    onSaveSettings = onSaveSettings,
                    onUpdateAdminProfile = onUpdateAdminProfile,
                    onChangePassword = onChangePassword,
                )
            }
        }
    }

    if (showNewNoticeDialog) {
        NoticeEditorDialog(
            initial = noticeDialogTarget,
            onDismiss = {
                showNewNoticeDialog = false
                noticeDialogTarget = null
            },
            onSave = { title, summary, details, cat, isNew, date ->
                onUpsertNotice(noticeDialogTarget?.id, title, summary, details, cat, isNew, date)
                showNewNoticeDialog = false
                noticeDialogTarget = null
            },
        )
    }

    if (showNewResultDialog) {
        ResultEditorDialog(
            onDismiss = { showNewResultDialog = false },
            onSave = { roll, name, cls, father, attendance, marks ->
                onAddResult(roll, name, cls, father, attendance, marks)
                showNewResultDialog = false
            },
        )
    }
}

@Composable
private fun AdminOverviewTab(
    state: SchoolUiState,
    onJump: (AdminSection) -> Unit,
    onQuickAddNotice: () -> Unit,
) {
    val pendingAdmissions = state.admissionSubmissions.count { it.status == AdmissionStatus.PENDING }
    val unresolvedMessages = state.contactInquiries.count { !it.isResolved }
    val unverifiedAttendance = state.attendanceSubmissions.count { !it.isVerified }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = GurukulSkySurface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.settings.schoolName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = GurukulNavy,
                        )
                        Text(
                            text = "${state.settings.activeSession} • Admissions: ${if (state.settings.admissionOpen) "OPEN" else "CLOSED"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (state.settings.admissionOpen) GurukulEmerald else GurukulCrimson,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Button(
                        onClick = onQuickAddNotice,
                        colors = ButtonDefaults.buttonColors(containerColor = GurukulCrimson),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Post Notice")
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OverviewStatCard("Notices", "${state.notices.size}", "${state.notices.count { it.isNew }} NEW", Icons.Rounded.Campaign, GurukulCrimson, Modifier.weight(1f)) { onJump(AdminSection.NOTICES) }
                    OverviewStatCard("Admissions", "${state.admissionSubmissions.size}", "$pendingAdmissions pending", Icons.Rounded.Assignment, GurukulNavy, Modifier.weight(1f)) { onJump(AdminSection.ADMISSIONS) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OverviewStatCard("Attendance", "${state.attendanceSubmissions.size}", "$unverifiedAttendance to verify", Icons.Rounded.CameraAlt, Color(0xFF0E7A48), Modifier.weight(1f)) { onJump(AdminSection.ATTENDANCE) }
                    OverviewStatCard("Messages", "${state.contactInquiries.size}", "$unresolvedMessages open", Icons.Rounded.Email, Color(0xFF92400E), Modifier.weight(1f)) { onJump(AdminSection.MESSAGES) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OverviewStatCard("Fee Groups", "${state.feeStructure.size}", "Edit rates", Icons.Rounded.CurrencyRupee, GurukulNavy, Modifier.weight(1f)) { onJump(AdminSection.FEES) }
                    OverviewStatCard("Results", "${state.results.size}", "Publish marks", Icons.Rounded.EmojiEvents, GurukulCrimson, Modifier.weight(1f)) { onJump(AdminSection.RESULTS) }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = { onJump(AdminSection.SETTINGS) },
                border = BorderStroke(1.dp, GurukulNavy),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Edit School Branding, Phones, Motto & Password")
            }
        }
    }
}

@Composable
private fun OverviewStatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = accent)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AdminNoticesTab(
    notices: List<SchoolNotice>,
    onEdit: (SchoolNotice) -> Unit,
    onToggleNew: (String) -> Unit,
    onDelete: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(notices, key = { it.id }) { notice ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (notice.isNew) NewBadge()
                        Text(notice.category.label, style = MaterialTheme.typography.labelSmall, color = GurukulNavy)
                        Spacer(modifier = Modifier.weight(1f))
                        Text(notice.date, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(notice.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(notice.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("NEW Badge", style = MaterialTheme.typography.labelSmall)
                        Spacer(modifier = Modifier.width(6.dp))
                        Switch(checked = notice.isNew, onCheckedChange = { onToggleNew(notice.id) })
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = { onEdit(notice) }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit notice", tint = GurukulNavy)
                        }
                        IconButton(onClick = { onDelete(notice.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete notice", tint = GurukulCrimson)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminAdmissionsTab(
    admissions: List<AdmissionApplication>,
    onUpdateStatus: (String, AdmissionStatus) -> Unit,
    onDelete: (String) -> Unit,
    onMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    if (admissions.isEmpty()) {
        EmptyAdminState(Icons.Rounded.Assignment, "No admission inquiries yet", "Submitted forms from the Admission page will appear here.")
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(admissions, key = { it.referenceId }) { entry ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(entry.referenceId, style = MaterialTheme.typography.titleSmall, color = GurukulCrimson, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.weight(1f))
                        Surface(
                            color = when (entry.status) {
                                AdmissionStatus.APPROVED -> GurukulEmeraldSoft
                                AdmissionStatus.REJECTED -> GurukulCrimson.copy(alpha = 0.12f)
                                AdmissionStatus.CONTACTED -> GurukulSkySurface
                                AdmissionStatus.PENDING -> GurukulGoldSoft
                            },
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = entry.status.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = when (entry.status) {
                                    AdmissionStatus.APPROVED -> GurukulEmerald
                                    AdmissionStatus.REJECTED -> GurukulCrimson
                                    AdmissionStatus.CONTACTED -> GurukulNavy
                                    AdmissionStatus.PENDING -> Color(0xFF92400E)
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            )
                        }
                    }
                    Text("${entry.studentName} (${entry.classApplying})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Guardian: ${entry.guardianName} • Ph: ${entry.phone}", style = MaterialTheme.typography.bodySmall)
                    Text("DOB: ${entry.dateOfBirth} • Transport: ${if (entry.needsTransport) "Yes" else "No"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        AdmissionStatus.entries.forEach { st ->
                            FilterChip(
                                selected = entry.status == st,
                                onClick = { onUpdateStatus(entry.referenceId, st) },
                                label = { Text(st.label) },
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { context.launchDialer(entry.phone, onMessage) }) {
                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Call")
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = { onDelete(entry.referenceId) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete admission", tint = GurukulCrimson)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminFeesTab(
    fees: List<FeeRow>,
    onSaveFee: (FeeRow) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(fees, key = { it.id }) { row ->
            var admission by remember(row) { mutableStateOf(row.admissionFee.toString()) }
            var annual by remember(row) { mutableStateOf(row.annualCharges.toString()) }
            var tuition by remember(row) { mutableStateOf(row.monthlyTuition.toString()) }
            var transport by remember(row) { mutableStateOf(row.transportMonthly.toString()) }
            var activity by remember(row) { mutableStateOf(row.labOrActivityFee.toString()) }

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(row.classGroup, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = GurukulNavy)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumericField("Admission ₹", admission, { admission = it }, Modifier.weight(1f))
                        NumericField("Annual ₹", annual, { annual = it }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumericField("Tuition/mo ₹", tuition, { tuition = it }, Modifier.weight(1f))
                        NumericField("Bus/mo ₹", transport, { transport = it }, Modifier.weight(1f))
                        NumericField("Lab/qtr ₹", activity, { activity = it }, Modifier.weight(1f))
                    }
                    Button(
                        onClick = {
                            onSaveFee(
                                row.copy(
                                    admissionFee = admission.toIntOrNull() ?: row.admissionFee,
                                    annualCharges = annual.toIntOrNull() ?: row.annualCharges,
                                    monthlyTuition = tuition.toIntOrNull() ?: row.monthlyTuition,
                                    transportMonthly = transport.toIntOrNull() ?: row.transportMonthly,
                                    labOrActivityFee = activity.toIntOrNull() ?: row.labOrActivityFee,
                                ),
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GurukulNavy),
                        modifier = Modifier.align(Alignment.End),
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Fees")
                    }
                }
            }
        }
    }
}

@Composable
private fun NumericField(label: String, value: String, onValue: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValue(it.filter { ch -> ch.isDigit() }) },
        label = { Text(label, maxLines = 1) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier,
    )
}

@Composable
private fun NoticeEditorDialog(
    initial: SchoolNotice?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, NoticeCategory, Boolean, String) -> Unit,
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var summary by remember { mutableStateOf(initial?.summary ?: "") }
    var details by remember { mutableStateOf(initial?.details ?: "") }
    var date by remember { mutableStateOf(initial?.date ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: NoticeCategory.EVENTS) }
    var isNew by remember { mutableStateOf(initial?.isNew ?: true) }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (initial == null) "Publish New Notice" else "Edit Notice", style = MaterialTheme.typography.titleLarge, color = GurukulNavy)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("admin_notice_title_input"))
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Short Summary") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text("Full Details") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date (blank = today)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NoticeCategory.entries.filterNot { it == NoticeCategory.ALL }.forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.label) })
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Mark as NEW", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Switch(checked = isNew, onCheckedChange = { isNew = it })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = { if (title.isNotBlank()) onSave(title, summary, details, category, isNew, date) },
                        colors = ButtonDefaults.buttonColors(containerColor = GurukulCrimson),
                        modifier = Modifier.testTag("admin_notice_save_button"),
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}
