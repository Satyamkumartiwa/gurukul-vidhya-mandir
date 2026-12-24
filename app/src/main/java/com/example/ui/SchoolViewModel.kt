package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import com.example.data.AdminAccountInfo
import com.example.data.AdminSection
import com.example.data.AdminSecurityManager
import com.example.data.AdmissionApplication
import com.example.data.AdmissionStatus
import com.example.data.AttendanceSubmission
import com.example.data.BottomTab
import com.example.data.ContactInquiry
import com.example.data.FeeRow
import com.example.data.GalleryCategory
import com.example.data.GalleryItem
import com.example.data.NoticeCategory
import com.example.data.SampleStudentResult
import com.example.data.SchoolHubTab
import com.example.data.SchoolLocalStore
import com.example.data.SchoolNotice
import com.example.data.SchoolRepository
import com.example.data.SchoolScreen
import com.example.data.SchoolSettings
import com.example.data.SubjectMark
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SchoolUiState(
    val backStack: List<SchoolScreen> = listOf(SchoolScreen.Home),
    val settings: SchoolSettings = SchoolRepository.defaultSettings,
    val notices: List<SchoolNotice> = SchoolRepository.notices,
    val feeStructure: List<FeeRow> = SchoolRepository.feeStructure,
    val results: List<SampleStudentResult> = SchoolRepository.sampleResults,
    val selectedNoticeCategory: NoticeCategory = NoticeCategory.ALL,
    val noticeQuery: String = "",
    val selectedGalleryCategory: GalleryCategory = GalleryCategory.ALL,
    val activeNotice: SchoolNotice? = null,
    val activeGalleryItem: GalleryItem? = null,
    val selectedFeeClassId: String = "i_v",
    val includeTransportFee: Boolean = true,
    val selectedTimeTableClass: String = "Class V",
    val selectedTimeTableDay: String = "Mon",
    val admissionSubmissions: List<AdmissionApplication> = emptyList(),
    val latestAdmissionReceipt: AdmissionApplication? = null,
    val attendanceSubmissions: List<AttendanceSubmission> = emptyList(),
    val contactInquiries: List<ContactInquiry> = emptyList(),
    val resultSearchRoll: String = "101",
    val foundResult: SampleStudentResult? = SchoolRepository.sampleResults.firstOrNull(),
    val resultSearched: Boolean = false,
    // Admin State
    val isAdminConfigured: Boolean = false,
    val isAdminLoggedIn: Boolean = false,
    val adminAccount: AdminAccountInfo? = null,
    val adminSection: AdminSection = AdminSection.OVERVIEW,
    val adminAuthError: String? = null,
    val snackbarMessage: String? = null,
) {
    val currentScreen: SchoolScreen get() = backStack.lastOrNull() ?: SchoolScreen.Home

    val activeBottomTab: BottomTab
        get() = when (currentScreen) {
            is SchoolScreen.Home -> BottomTab.HOME
            is SchoolScreen.SchoolHub -> BottomTab.SCHOOL
            is SchoolScreen.Notices -> BottomTab.NOTICES
            is SchoolScreen.Gallery -> BottomTab.GALLERY
            is SchoolScreen.Admission, is SchoolScreen.FeeDetails -> BottomTab.ADMISSION
            is SchoolScreen.TimeTable,
            is SchoolScreen.Results,
            is SchoolScreen.OnlineServices,
            is SchoolScreen.TeacherAttendance,
            is SchoolScreen.ContactUs,
            is SchoolScreen.AdminLogin,
            is SchoolScreen.AdminDashboard -> BottomTab.HOME
        }
}

class SchoolViewModel @JvmOverloads constructor(
    application: Application,
) : AndroidViewModel(application) {

    private val securityManager = AdminSecurityManager(application.applicationContext)
    private val localStore = SchoolLocalStore(application.applicationContext)

    private val initialResults = localStore.loadResults()
    private val initialAdmissions = localStore.loadAdmissions()
    private val initialAttendance = localStore.loadAttendance()

    private val _uiState = MutableStateFlow(
        SchoolUiState(
            settings = localStore.loadSettings(),
            notices = localStore.loadNotices(),
            feeStructure = localStore.loadFees(),
            results = initialResults,
            foundResult = initialResults.firstOrNull(),
            admissionSubmissions = initialAdmissions,
            attendanceSubmissions = initialAttendance,
            contactInquiries = localStore.loadInquiries(),
            isAdminConfigured = securityManager.isConfigured(),
            adminAccount = securityManager.getAccountInfo(),
        ),
    )
    val uiState: StateFlow<SchoolUiState> = _uiState.asStateFlow()

    private var admissionCounter = 1041 + initialAdmissions.size
    private var attendanceCounter = 1 + initialAttendance.size

    fun navigateTo(screen: SchoolScreen) {
        val destination = when {
            screen == SchoolScreen.AdminDashboard && !_uiState.value.isAdminLoggedIn -> SchoolScreen.AdminLogin
            screen == SchoolScreen.AdminLogin && _uiState.value.isAdminLoggedIn -> SchoolScreen.AdminDashboard
            else -> screen
        }
        _uiState.update { state ->
            if (state.currentScreen == destination) state
            else if (destination == SchoolScreen.Home) state.copy(backStack = listOf(SchoolScreen.Home))
            else state.copy(backStack = state.backStack + destination, adminAuthError = null)
        }
    }

    fun selectBottomTab(tab: BottomTab) {
        val target = when (tab) {
            BottomTab.HOME -> SchoolScreen.Home
            BottomTab.SCHOOL -> SchoolScreen.SchoolHub(SchoolHubTab.ABOUT)
            BottomTab.NOTICES -> SchoolScreen.Notices
            BottomTab.GALLERY -> SchoolScreen.Gallery
            BottomTab.ADMISSION -> SchoolScreen.Admission
        }
        _uiState.update { state ->
            if (tab == BottomTab.HOME) state.copy(backStack = listOf(SchoolScreen.Home))
            else state.copy(backStack = listOf(SchoolScreen.Home, target))
        }
    }

    fun navigateBack(): Boolean {
        var popped = false
        _uiState.update { state ->
            if (state.backStack.size > 1) {
                popped = true
                state.copy(backStack = state.backStack.dropLast(1), adminAuthError = null)
            } else {
                state
            }
        }
        return popped
    }

    // --- Public Screen Filters ---
    fun setNoticeCategory(category: NoticeCategory) {
        _uiState.update { it.copy(selectedNoticeCategory = category) }
    }

    fun setNoticeQuery(query: String) {
        _uiState.update { it.copy(noticeQuery = query) }
    }

    fun openNotice(notice: SchoolNotice?) {
        _uiState.update { it.copy(activeNotice = notice) }
    }

    fun setGalleryCategory(category: GalleryCategory) {
        _uiState.update { it.copy(selectedGalleryCategory = category) }
    }

    fun openGalleryItem(item: GalleryItem?) {
        _uiState.update { it.copy(activeGalleryItem = item) }
    }

    fun selectFeeClass(classId: String) {
        _uiState.update { it.copy(selectedFeeClassId = classId) }
    }

    fun toggleIncludeTransport(include: Boolean) {
        _uiState.update { it.copy(includeTransportFee = include) }
    }

    fun selectTimeTableClass(className: String) {
        _uiState.update { it.copy(selectedTimeTableClass = className) }
    }

    fun selectTimeTableDay(day: String) {
        _uiState.update { it.copy(selectedTimeTableDay = day) }
    }

    fun updateResultRollInput(roll: String) {
        _uiState.update { it.copy(resultSearchRoll = roll) }
    }

    fun searchSampleResult() {
        _uiState.update { state ->
            val trimmed = state.resultSearchRoll.trim()
            val match = state.results.find {
                it.rollNumber.equals(trimmed, ignoreCase = true) ||
                    it.studentName.contains(trimmed, ignoreCase = true)
            }
            state.copy(foundResult = match, resultSearched = true)
        }
    }

    // --- Public Submissions ---
    fun submitAdmission(
        studentName: String,
        guardianName: String,
        classApplying: String,
        dateOfBirth: String,
        phone: String,
        address: String,
        previousSchool: String,
        needsTransport: Boolean,
    ): AdmissionApplication {
        admissionCounter += 1
        val app = AdmissionApplication(
            referenceId = "GVM-2026-$admissionCounter",
            studentName = studentName.trim(),
            guardianName = guardianName.trim(),
            classApplying = classApplying,
            dateOfBirth = dateOfBirth.trim(),
            phone = phone.trim(),
            address = address.trim(),
            previousSchool = previousSchool.trim().ifBlank { "Fresh Admission" },
            needsTransport = needsTransport,
            submittedAt = nowFormatted(),
            status = AdmissionStatus.PENDING,
        )
        val updated = listOf(app) + _uiState.value.admissionSubmissions
        localStore.saveAdmissions(updated)
        _uiState.update { state ->
            state.copy(
                admissionSubmissions = updated,
                latestAdmissionReceipt = app,
                snackbarMessage = "Admission inquiry submitted (${app.referenceId})",
            )
        }
        return app
    }

    fun dismissAdmissionReceipt() {
        _uiState.update { it.copy(latestAdmissionReceipt = null) }
    }

    fun submitTeacherAttendance(
        teacherName: String,
        staffId: String,
        classOrShift: String,
        remarks: String,
        photoUri: Uri,
    ) {
        val entry = AttendanceSubmission(
            id = "ATT-${attendanceCounter++}",
            teacherName = teacherName.trim(),
            staffId = staffId.trim(),
            classOrShift = classOrShift,
            remarks = remarks.trim().ifBlank { "Morning campus check-in" },
            photoUri = photoUri,
            timestamp = nowFormatted(),
            isVerified = false,
        )
        val updated = listOf(entry) + _uiState.value.attendanceSubmissions
        localStore.saveAttendance(updated)
        _uiState.update { state ->
            state.copy(
                attendanceSubmissions = updated,
                snackbarMessage = "Attendance logged for ${entry.teacherName}",
            )
        }
    }

    fun submitContactInquiry(name: String, phone: String, message: String) {
        val inquiry = ContactInquiry(
            id = "INQ-${System.currentTimeMillis() % 100000}",
            name = name.trim(),
            phone = phone.trim(),
            message = message.trim(),
            timestamp = nowFormatted(),
            isResolved = false,
        )
        val updated = listOf(inquiry) + _uiState.value.contactInquiries
        localStore.saveInquiries(updated)
        _uiState.update { state ->
            state.copy(
                contactInquiries = updated,
                snackbarMessage = "Message recorded. Our office will call you back shortly.",
            )
        }
    }

    // --- Admin Authentication ---
    fun clearAdminAuthError() {
        _uiState.update { it.copy(adminAuthError = null) }
    }

    fun setupAdminAccount(name: String, username: String, password: String, confirmPassword: String) {
        if (password != confirmPassword) {
            _uiState.update { it.copy(adminAuthError = "Passwords do not match.") }
            return
        }
        val chars = password.toCharArray()
        val result = securityManager.setupAdmin(name, username, chars)
        chars.fill('\u0000')
        result.fold(
            onSuccess = { info ->
                _uiState.update { state ->
                    state.copy(
                        isAdminConfigured = true,
                        isAdminLoggedIn = true,
                        adminAccount = info,
                        adminAuthError = null,
                        adminSection = AdminSection.OVERVIEW,
                        backStack = state.backStack.filterNot { it == SchoolScreen.AdminLogin } + SchoolScreen.AdminDashboard,
                        snackbarMessage = "Admin account created. Welcome, ${info.displayName}!",
                    )
                }
            },
            onFailure = { err ->
                _uiState.update { it.copy(adminAuthError = err.message ?: "Could not create admin account.") }
            },
        )
    }

    fun loginAdmin(username: String, password: String) {
        val chars = password.toCharArray()
        val result = securityManager.verifyLogin(username, chars)
        chars.fill('\u0000')
        result.fold(
            onSuccess = { info ->
                _uiState.update { state ->
                    state.copy(
                        isAdminLoggedIn = true,
                        adminAccount = info,
                        adminAuthError = null,
                        adminSection = AdminSection.OVERVIEW,
                        backStack = state.backStack.filterNot { it == SchoolScreen.AdminLogin } + SchoolScreen.AdminDashboard,
                        snackbarMessage = "Signed in as ${info.displayName}",
                    )
                }
            },
            onFailure = { err ->
                _uiState.update { it.copy(adminAuthError = err.message ?: "Invalid credentials.") }
            },
        )
    }

    fun logoutAdmin() {
        _uiState.update { state ->
            state.copy(
                isAdminLoggedIn = false,
                adminAuthError = null,
                backStack = listOf(SchoolScreen.Home),
                snackbarMessage = "Logged out from Admin Panel",
            )
        }
    }

    fun selectAdminSection(section: AdminSection) {
        if (!requireAdminSession()) return
        _uiState.update { it.copy(adminSection = section) }
    }

    // --- Admin Controls (require active admin session) ---
    private fun requireAdminSession(): Boolean {
        if (!_uiState.value.isAdminLoggedIn) {
            _uiState.update { it.copy(snackbarMessage = "Please sign in as Admin first.") }
            return false
        }
        return true
    }

    fun adminSaveSchoolSettings(updated: SchoolSettings) {
        if (!requireAdminSession()) return
        localStore.saveSettings(updated)
        _uiState.update {
            it.copy(
                settings = updated,
                snackbarMessage = "School settings updated successfully",
            )
        }
    }

    fun adminUpsertNotice(
        existingId: String?,
        title: String,
        summary: String,
        details: String,
        category: NoticeCategory,
        isNew: Boolean,
        dateText: String,
    ) {
        if (!requireAdminSession()) return
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) return
        val id = existingId ?: "n-${System.currentTimeMillis() % 1000000}"
        val notice = SchoolNotice(
            id = id,
            title = cleanTitle,
            date = dateText.trim().ifBlank { todayShort() },
            isNew = isNew,
            category = category,
            summary = summary.trim().ifBlank { cleanTitle },
            details = details.trim().ifBlank { summary.trim().ifBlank { cleanTitle } },
        )
        val current = _uiState.value.notices
        val updated = if (existingId != null) {
            current.map { if (it.id == existingId) notice.copy(actionLabel = it.actionLabel, actionScreen = it.actionScreen) else it }
        } else {
            listOf(notice) + current
        }
        localStore.saveNotices(updated)
        _uiState.update {
            it.copy(
                notices = updated,
                snackbarMessage = if (existingId != null) "Notice updated" else "New notice published",
            )
        }
    }

    fun adminToggleNoticeNew(noticeId: String) {
        if (!requireAdminSession()) return
        val updated = _uiState.value.notices.map {
            if (it.id == noticeId) it.copy(isNew = !it.isNew) else it
        }
        localStore.saveNotices(updated)
        _uiState.update { it.copy(notices = updated) }
    }

    fun adminDeleteNotice(noticeId: String) {
        if (!requireAdminSession()) return
        val updated = _uiState.value.notices.filterNot { it.id == noticeId }
        localStore.saveNotices(updated)
        _uiState.update { it.copy(notices = updated, snackbarMessage = "Notice deleted") }
    }

    fun adminUpdateAdmissionStatus(referenceId: String, status: AdmissionStatus) {
        if (!requireAdminSession()) return
        val updated = _uiState.value.admissionSubmissions.map {
            if (it.referenceId == referenceId) it.copy(status = status) else it
        }
        localStore.saveAdmissions(updated)
        _uiState.update { it.copy(admissionSubmissions = updated, snackbarMessage = "$referenceId marked ${status.label}") }
    }

    fun adminDeleteAdmission(referenceId: String) {
        if (!requireAdminSession()) return
        val updated = _uiState.value.admissionSubmissions.filterNot { it.referenceId == referenceId }
        localStore.saveAdmissions(updated)
        _uiState.update { it.copy(admissionSubmissions = updated, snackbarMessage = "Admission record removed") }
    }

    fun adminUpdateFeeRow(row: FeeRow) {
        if (!requireAdminSession()) return
        val updated = _uiState.value.feeStructure.map {
            if (it.id == row.id) row else it
        }
        localStore.saveFees(updated)
        _uiState.update { it.copy(feeStructure = updated, snackbarMessage = "${row.classGroup} fees saved") }
    }

    fun adminToggleAttendanceVerified(id: String) {
        if (!requireAdminSession()) return
        val updated = _uiState.value.attendanceSubmissions.map {
            if (it.id == id) it.copy(isVerified = !it.isVerified) else it
        }
        localStore.saveAttendance(updated)
        _uiState.update { it.copy(attendanceSubmissions = updated) }
    }

    fun adminDeleteAttendance(id: String) {
        if (!requireAdminSession()) return
        val updated = _uiState.value.attendanceSubmissions.filterNot { it.id == id }
        localStore.saveAttendance(updated)
        _uiState.update { it.copy(attendanceSubmissions = updated, snackbarMessage = "Attendance entry deleted") }
    }

    fun adminToggleInquiryResolved(id: String) {
        if (!requireAdminSession()) return
        val updated = _uiState.value.contactInquiries.map {
            if (it.id == id) it.copy(isResolved = !it.isResolved) else it
        }
        localStore.saveInquiries(updated)
        _uiState.update { it.copy(contactInquiries = updated) }
    }

    fun adminDeleteInquiry(id: String) {
        if (!requireAdminSession()) return
        val updated = _uiState.value.contactInquiries.filterNot { it.id == id }
        localStore.saveInquiries(updated)
        _uiState.update { it.copy(contactInquiries = updated, snackbarMessage = "Message deleted") }
    }

    fun adminAddResult(
        rollNumber: String,
        studentName: String,
        className: String,
        fatherName: String,
        attendancePercent: Int,
        marks: List<SubjectMark>,
    ) {
        if (!requireAdminSession()) return
        val entry = SampleStudentResult(
            rollNumber = rollNumber.trim(),
            studentName = studentName.trim(),
            className = className.trim(),
            fatherName = fatherName.trim().ifBlank { "Parent" },
            session = _uiState.value.settings.activeSession,
            attendancePercent = attendancePercent.coerceIn(0, 100),
            marks = marks,
        )
        val filtered = _uiState.value.results.filterNot { it.rollNumber.equals(entry.rollNumber, ignoreCase = true) }
        val updated = listOf(entry) + filtered
        localStore.saveResults(updated)
        _uiState.update {
            it.copy(
                results = updated,
                foundResult = entry,
                resultSearchRoll = entry.rollNumber,
                snackbarMessage = "Result saved for Roll ${entry.rollNumber}",
            )
        }
    }

    fun adminDeleteResult(rollNumber: String) {
        if (!requireAdminSession()) return
        val updated = _uiState.value.results.filterNot { it.rollNumber == rollNumber }
        localStore.saveResults(updated)
        _uiState.update {
            it.copy(
                results = updated,
                foundResult = if (it.foundResult?.rollNumber == rollNumber) updated.firstOrNull() else it.foundResult,
                snackbarMessage = "Result removed",
            )
        }
    }

    fun adminUpdateProfile(displayName: String, username: String): Result<AdminAccountInfo> {
        if (!requireAdminSession()) return Result.failure(IllegalStateException("Not signed in"))
        val res = securityManager.updateProfile(displayName, username)
        res.onSuccess { info ->
            _uiState.update { it.copy(adminAccount = info, snackbarMessage = "Admin profile updated") }
        }
        return res
    }

    fun adminChangePassword(current: String, next: String): Result<Unit> {
        if (!requireAdminSession()) return Result.failure(IllegalStateException("Not signed in"))
        val cArr = current.toCharArray()
        val nArr = next.toCharArray()
        val res = securityManager.changePassword(cArr, nArr)
        cArr.fill('\u0000')
        nArr.fill('\u0000')
        res.onSuccess {
            _uiState.update { it.copy(snackbarMessage = "Admin password changed securely") }
        }
        return res
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun nowFormatted(): String =
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())

    private fun todayShort(): String =
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
}
