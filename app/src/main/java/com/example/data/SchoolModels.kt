package com.example.data

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.vector.ImageVector

enum class BottomTab(val label: String, val routeKey: String) {
    HOME("Home", "home"),
    SCHOOL("School", "school"),
    NOTICES("Notices", "notices"),
    GALLERY("Gallery", "gallery"),
    ADMISSION("Admission", "admission"),
}

enum class SchoolHubTab(val label: String) {
    ABOUT("About Us"),
    ACADEMICS("Academics"),
    FACILITIES("Facilities"),
}

sealed class SchoolScreen(val routeKey: String) {
    data object Home : SchoolScreen("home")
    data class SchoolHub(val initialTab: SchoolHubTab = SchoolHubTab.ABOUT) : SchoolScreen("school_hub_${initialTab.name}")
    data object Notices : SchoolScreen("notices")
    data object Gallery : SchoolScreen("gallery")
    data object Admission : SchoolScreen("admission")
    data object FeeDetails : SchoolScreen("fee_details")
    data object TimeTable : SchoolScreen("time_table")
    data object Results : SchoolScreen("results")
    data object OnlineServices : SchoolScreen("online_services")
    data object TeacherAttendance : SchoolScreen("teacher_attendance")
    data object ContactUs : SchoolScreen("contact_us")
    data object AdminLogin : SchoolScreen("admin_login")
    data object AdminDashboard : SchoolScreen("admin_dashboard")
}

enum class AdminSection(val label: String) {
    OVERVIEW("Overview"),
    NOTICES("Notices"),
    ADMISSIONS("Admissions"),
    FEES("Fees"),
    ATTENDANCE("Attendance"),
    RESULTS("Results"),
    MESSAGES("Messages"),
    SETTINGS("Settings"),
}

data class AdminAccountInfo(
    val displayName: String,
    val username: String,
)

data class SchoolSettings(
    val schoolName: String,
    val affiliation: String,
    val trustName: String,
    val hindiMotto: String,
    val englishTagline: String,
    val email: String,
    val phonePrimary: String,
    val phoneSecondary: String,
    val addressFull: String,
    val addressShort: String,
    val officeHours: String,
    val activeSession: String,
    val admissionOpen: Boolean,
)

enum class AdmissionStatus(val label: String) {
    PENDING("Pending"),
    CONTACTED("Contacted"),
    APPROVED("Approved"),
    REJECTED("Rejected"),
}

data class FeatureHighlight(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
)

enum class NoticeCategory(val label: String) {
    ALL("All"),
    ADMISSION("Admission"),
    STAFF("Staff"),
    EVENTS("Events"),
    FEES("Fees"),
}

data class SchoolNotice(
    val id: String,
    val title: String,
    val date: String,
    val isNew: Boolean,
    val category: NoticeCategory,
    val summary: String,
    val details: String,
    val actionLabel: String? = null,
    val actionScreen: SchoolScreen? = null,
)

data class QuickLinkItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val targetScreen: SchoolScreen,
)

data class AcademicWing(
    val id: String,
    val title: String,
    val grades: String,
    val description: String,
    val subjects: List<String>,
    val icon: ImageVector,
)

data class FacilityItem(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    @DrawableRes val imageRes: Int? = null,
)

enum class GalleryCategory(val label: String) {
    ALL("All"),
    CAMPUS("Campus"),
    CLASSROOMS("Classrooms"),
    ACTIVITIES("Activities"),
    EVENTS("Events"),
}

data class GalleryItem(
    val id: String,
    val title: String,
    val caption: String,
    val category: GalleryCategory,
    val date: String,
    @DrawableRes val imageRes: Int,
)

data class FeeRow(
    val id: String,
    val classGroup: String,
    val admissionFee: Int,
    val annualCharges: Int,
    val monthlyTuition: Int,
    val transportMonthly: Int,
    val labOrActivityFee: Int,
)

data class TimeTablePeriod(
    val periodLabel: String,
    val timeRange: String,
    val subject: String,
    val teacher: String,
    val isBreak: Boolean = false,
)

data class SubjectMark(
    val subject: String,
    val maxMarks: Int,
    val obtained: Int,
    val grade: String,
)

data class SampleStudentResult(
    val rollNumber: String,
    val studentName: String,
    val className: String,
    val fatherName: String,
    val session: String,
    val marks: List<SubjectMark>,
    val attendancePercent: Int,
) {
    val totalObtained: Int get() = marks.sumOf { it.obtained }
    val totalMax: Int get() = marks.sumOf { it.maxMarks }
    val percentage: Float get() = if (totalMax == 0) 0f else (totalObtained * 100f) / totalMax
    val overallGrade: String
        get() = when {
            percentage >= 90f -> "A+"
            percentage >= 80f -> "A"
            percentage >= 70f -> "B+"
            percentage >= 60f -> "B"
            percentage >= 50f -> "C"
            else -> "D"
        }
}

data class AdmissionApplication(
    val referenceId: String,
    val studentName: String,
    val guardianName: String,
    val classApplying: String,
    val dateOfBirth: String,
    val phone: String,
    val address: String,
    val previousSchool: String,
    val needsTransport: Boolean,
    val submittedAt: String,
    val status: AdmissionStatus = AdmissionStatus.PENDING,
)

data class AttendanceSubmission(
    val id: String,
    val teacherName: String,
    val staffId: String,
    val classOrShift: String,
    val remarks: String,
    val photoUri: Uri,
    val timestamp: String,
    val isVerified: Boolean = false,
)

data class ContactInquiry(
    val id: String,
    val name: String,
    val phone: String,
    val message: String,
    val timestamp: String,
    val isResolved: Boolean = false,
)
