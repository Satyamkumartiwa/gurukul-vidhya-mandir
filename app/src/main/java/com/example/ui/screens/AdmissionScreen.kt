package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.AdmissionApplication
import com.example.data.SchoolRepository
import com.example.ui.components.InfoDivider
import com.example.ui.components.SchoolSubScreenTopBar
import com.example.ui.theme.GurukulCrimson
import com.example.ui.theme.GurukulEmerald
import com.example.ui.theme.GurukulEmeraldSoft
import com.example.ui.theme.GurukulNavy

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdmissionScreen(
    submissions: List<AdmissionApplication>,
    latestReceipt: AdmissionApplication?,
    onSubmitAdmission: (
        studentName: String,
        guardianName: String,
        classApplying: String,
        dateOfBirth: String,
        phone: String,
        address: String,
        previousSchool: String,
        needsTransport: Boolean,
    ) -> Unit,
    onDismissReceipt: () -> Unit,
    onOpenFeeDetails: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var studentName by remember { mutableStateOf("") }
    var guardianName by remember { mutableStateOf("") }
    var classApplying by remember { mutableStateOf("Class I") }
    var classDropdownExpanded by remember { mutableStateOf(false) }
    var dob by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var previousSchool by remember { mutableStateOf("") }
    var needsTransport by remember { mutableStateOf(true) }
    var validationError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SchoolSubScreenTopBar(
            title = "Admission Form",
            subtitle = "Session 2026–27 • Nursery to Class X",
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
                    colors = CardDefaults.cardColors(containerColor = GurukulCrimson),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Assignment,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Admissions Open 2026–27",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                            )
                            Text(
                                text = "Complete this inquiry form to reserve a counseling slot at the Nariyar campus.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f),
                            )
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
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Student Details",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = GurukulNavy,
                        )

                        OutlinedTextField(
                            value = studentName,
                            onValueChange = {
                                studentName = it
                                validationError = null
                            },
                            label = { Text("Student Full Name *") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admission_student_name_input"),
                        )

                        OutlinedTextField(
                            value = guardianName,
                            onValueChange = {
                                guardianName = it
                                validationError = null
                            },
                            label = { Text("Father's / Guardian's Name *") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admission_guardian_name_input"),
                        )

                        ExposedDropdownMenuBox(
                            expanded = classDropdownExpanded,
                            onExpandedChange = { classDropdownExpanded = it },
                        ) {
                            OutlinedTextField(
                                value = classApplying,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Class Applying For *") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = classDropdownExpanded)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                                    .testTag("admission_class_dropdown"),
                            )
                            ExposedDropdownMenu(
                                expanded = classDropdownExpanded,
                                onDismissRequest = { classDropdownExpanded = false },
                            ) {
                                SchoolRepository.classesList.forEach { cls ->
                                    DropdownMenuItem(
                                        text = { Text(cls) },
                                        onClick = {
                                            classApplying = cls
                                            classDropdownExpanded = false
                                        },
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = dob,
                            onValueChange = { dob = it },
                            label = { Text("Date of Birth (DD/MM/YYYY)") },
                            placeholder = { Text("e.g. 15/08/2018") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admission_dob_input"),
                        )

                        OutlinedTextField(
                            value = phone,
                            onValueChange = {
                                phone = it.filter { ch -> ch.isDigit() }.take(10)
                                validationError = null
                            },
                            label = { Text("Parent Mobile Number *") },
                            placeholder = { Text("10-digit mobile number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admission_phone_input"),
                        )

                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Residential Address / Village") },
                            maxLines = 2,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admission_address_input"),
                        )

                        OutlinedTextField(
                            value = previousSchool,
                            onValueChange = { previousSchool = it },
                            label = { Text("Previous School (Optional)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admission_prev_school_input"),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DirectionsBus,
                                contentDescription = null,
                                tint = GurukulNavy,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "School Bus Transport",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Request transport facility from nearby stop",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = needsTransport,
                                onCheckedChange = { needsTransport = it },
                                modifier = Modifier.testTag("admission_transport_switch"),
                            )
                        }

                        if (validationError != null) {
                            Text(
                                text = validationError!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = GurukulCrimson,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }

                        Button(
                            onClick = {
                                when {
                                    studentName.isBlank() -> validationError = "Please enter the student's full name."
                                    guardianName.isBlank() -> validationError = "Please enter father's or guardian's name."
                                    phone.length < 10 -> validationError = "Please enter a valid 10-digit mobile number."
                                    else -> {
                                        onSubmitAdmission(
                                            studentName,
                                            guardianName,
                                            classApplying,
                                            dob.ifBlank { "To be verified" },
                                            phone,
                                            address.ifBlank { "Muzaffarpur" },
                                            previousSchool,
                                            needsTransport,
                                        )
                                        studentName = ""
                                        guardianName = ""
                                        dob = ""
                                        phone = ""
                                        address = ""
                                        previousSchool = ""
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GurukulNavy),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("admission_submit_button"),
                        ) {
                            Text(
                                text = "Submit Admission Inquiry",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenFeeDetails,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GurukulNavy),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("admission_view_fees_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CurrencyRupee,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("View Class-Wise Fee Details")
                        }
                    }
                }
            }

            if (submissions.isNotEmpty()) {
                item {
                    Text(
                        text = "Submitted Inquiries (This Session)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                items(submissions, key = { it.referenceId }) { entry ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = GurukulEmeraldSoft),
                        border = BorderStroke(1.dp, GurukulEmerald.copy(alpha = 0.35f)),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = GurukulEmerald,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = entry.referenceId,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = GurukulEmerald,
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = entry.classApplying,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GurukulNavy,
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${entry.studentName} • C/O ${entry.guardianName}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Ph: ${entry.phone} • ${entry.submittedAt}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }

    if (latestReceipt != null) {
        Dialog(onDismissRequest = onDismissReceipt) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(GurukulEmeraldSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = GurukulEmerald,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Inquiry Received!",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Reference: ${latestReceipt.referenceId}",
                        style = MaterialTheme.typography.titleSmall,
                        color = GurukulCrimson,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    InfoDivider(verticalPadding = 2.dp)
                    ReceiptRow("Student", latestReceipt.studentName)
                    ReceiptRow("Guardian", latestReceipt.guardianName)
                    ReceiptRow("Class", latestReceipt.classApplying)
                    ReceiptRow("Phone", latestReceipt.phone)
                    ReceiptRow("Transport", if (latestReceipt.needsTransport) "Required" else "Not Required")
                    InfoDivider(verticalPadding = 2.dp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Please quote this reference ID when visiting the school admission desk at Nariyar campus. (Note: Inquiries are saved in this session on device.)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onDismissReceipt,
                        colors = ButtonDefaults.buttonColors(containerColor = GurukulNavy),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Done")
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
