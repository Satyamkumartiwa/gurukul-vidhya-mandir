package com.example.data

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject

/**
 * On-device JSON persistence store (MODE_PRIVATE SharedPreferences) so admin edits
 * to school settings, notices, fee structure, admissions, results, inquiries, and
 * attendance logs survive app restarts on this device.
 */
class SchoolLocalStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSettings(): SchoolSettings {
        val raw = prefs.getString(KEY_SETTINGS, null) ?: return SchoolRepository.defaultSettings
        return try {
            val o = JSONObject(raw)
            SchoolSettings(
                schoolName = o.optString("schoolName", SchoolRepository.SCHOOL_NAME),
                affiliation = o.optString("affiliation", SchoolRepository.AFFILIATION),
                trustName = o.optString("trustName", SchoolRepository.TRUST_NAME),
                hindiMotto = o.optString("hindiMotto", SchoolRepository.HINDI_MOTTO),
                englishTagline = o.optString("englishTagline", SchoolRepository.ENGLISH_TAGLINE),
                email = o.optString("email", SchoolRepository.EMAIL),
                phonePrimary = o.optString("phonePrimary", SchoolRepository.PHONE_PRIMARY),
                phoneSecondary = o.optString("phoneSecondary", SchoolRepository.PHONE_SECONDARY),
                addressFull = o.optString("addressFull", SchoolRepository.ADDRESS_FULL),
                addressShort = o.optString("addressShort", SchoolRepository.ADDRESS_SHORT),
                officeHours = o.optString("officeHours", SchoolRepository.OFFICE_HOURS),
                activeSession = o.optString("activeSession", "Session 2026–27"),
                admissionOpen = o.optBoolean("admissionOpen", true),
            )
        } catch (_: Exception) {
            SchoolRepository.defaultSettings
        }
    }

    fun saveSettings(s: SchoolSettings) {
        val o = JSONObject()
            .put("schoolName", s.schoolName)
            .put("affiliation", s.affiliation)
            .put("trustName", s.trustName)
            .put("hindiMotto", s.hindiMotto)
            .put("englishTagline", s.englishTagline)
            .put("email", s.email)
            .put("phonePrimary", s.phonePrimary)
            .put("phoneSecondary", s.phoneSecondary)
            .put("addressFull", s.addressFull)
            .put("addressShort", s.addressShort)
            .put("officeHours", s.officeHours)
            .put("activeSession", s.activeSession)
            .put("admissionOpen", s.admissionOpen)
        prefs.edit().putString(KEY_SETTINGS, o.toString()).apply()
    }

    fun loadNotices(): List<SchoolNotice> {
        val raw = prefs.getString(KEY_NOTICES, null) ?: return SchoolRepository.notices
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val catName = o.optString("category", NoticeCategory.EVENTS.name)
                val category = NoticeCategory.entries.firstOrNull { it.name == catName } ?: NoticeCategory.EVENTS
                val actionKey = o.optString("actionScreenKey", "")
                SchoolNotice(
                    id = o.optString("id"),
                    title = o.optString("title"),
                    date = o.optString("date"),
                    isNew = o.optBoolean("isNew", false),
                    category = category,
                    summary = o.optString("summary"),
                    details = o.optString("details"),
                    actionLabel = o.optString("actionLabel").ifBlank { null },
                    actionScreen = screenFromKey(actionKey),
                )
            }
        } catch (_: Exception) {
            SchoolRepository.notices
        }
    }

    fun saveNotices(list: List<SchoolNotice>) {
        val arr = JSONArray()
        list.forEach { n ->
            arr.put(
                JSONObject()
                    .put("id", n.id)
                    .put("title", n.title)
                    .put("date", n.date)
                    .put("isNew", n.isNew)
                    .put("category", n.category.name)
                    .put("summary", n.summary)
                    .put("details", n.details)
                    .put("actionLabel", n.actionLabel ?: "")
                    .put("actionScreenKey", n.actionScreen?.routeKey ?: ""),
            )
        }
        prefs.edit().putString(KEY_NOTICES, arr.toString()).apply()
    }

    fun loadFees(): List<FeeRow> {
        val raw = prefs.getString(KEY_FEES, null) ?: return SchoolRepository.feeStructure
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                FeeRow(
                    id = o.optString("id"),
                    classGroup = o.optString("classGroup"),
                    admissionFee = o.optInt("admissionFee"),
                    annualCharges = o.optInt("annualCharges"),
                    monthlyTuition = o.optInt("monthlyTuition"),
                    transportMonthly = o.optInt("transportMonthly"),
                    labOrActivityFee = o.optInt("labOrActivityFee"),
                )
            }
        } catch (_: Exception) {
            SchoolRepository.feeStructure
        }
    }

    fun saveFees(list: List<FeeRow>) {
        val arr = JSONArray()
        list.forEach { f ->
            arr.put(
                JSONObject()
                    .put("id", f.id)
                    .put("classGroup", f.classGroup)
                    .put("admissionFee", f.admissionFee)
                    .put("annualCharges", f.annualCharges)
                    .put("monthlyTuition", f.monthlyTuition)
                    .put("transportMonthly", f.transportMonthly)
                    .put("labOrActivityFee", f.labOrActivityFee),
            )
        }
        prefs.edit().putString(KEY_FEES, arr.toString()).apply()
    }

    fun loadAdmissions(): List<AdmissionApplication> {
        val raw = prefs.getString(KEY_ADMISSIONS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val statusName = o.optString("status", AdmissionStatus.PENDING.name)
                val status = AdmissionStatus.entries.firstOrNull { it.name == statusName } ?: AdmissionStatus.PENDING
                AdmissionApplication(
                    referenceId = o.optString("referenceId"),
                    studentName = o.optString("studentName"),
                    guardianName = o.optString("guardianName"),
                    classApplying = o.optString("classApplying"),
                    dateOfBirth = o.optString("dateOfBirth"),
                    phone = o.optString("phone"),
                    address = o.optString("address"),
                    previousSchool = o.optString("previousSchool"),
                    needsTransport = o.optBoolean("needsTransport", true),
                    submittedAt = o.optString("submittedAt"),
                    status = status,
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveAdmissions(list: List<AdmissionApplication>) {
        val arr = JSONArray()
        list.forEach { a ->
            arr.put(
                JSONObject()
                    .put("referenceId", a.referenceId)
                    .put("studentName", a.studentName)
                    .put("guardianName", a.guardianName)
                    .put("classApplying", a.classApplying)
                    .put("dateOfBirth", a.dateOfBirth)
                    .put("phone", a.phone)
                    .put("address", a.address)
                    .put("previousSchool", a.previousSchool)
                    .put("needsTransport", a.needsTransport)
                    .put("submittedAt", a.submittedAt)
                    .put("status", a.status.name),
            )
        }
        prefs.edit().putString(KEY_ADMISSIONS, arr.toString()).apply()
    }

    fun loadInquiries(): List<ContactInquiry> {
        val raw = prefs.getString(KEY_INQUIRIES, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                ContactInquiry(
                    id = o.optString("id"),
                    name = o.optString("name"),
                    phone = o.optString("phone"),
                    message = o.optString("message"),
                    timestamp = o.optString("timestamp"),
                    isResolved = o.optBoolean("isResolved", false),
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveInquiries(list: List<ContactInquiry>) {
        val arr = JSONArray()
        list.forEach { c ->
            arr.put(
                JSONObject()
                    .put("id", c.id)
                    .put("name", c.name)
                    .put("phone", c.phone)
                    .put("message", c.message)
                    .put("timestamp", c.timestamp)
                    .put("isResolved", c.isResolved),
            )
        }
        prefs.edit().putString(KEY_INQUIRIES, arr.toString()).apply()
    }

    fun loadResults(): List<SampleStudentResult> {
        val raw = prefs.getString(KEY_RESULTS, null) ?: return SchoolRepository.sampleResults
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val marksArr = o.getJSONArray("marks")
                val marks = (0 until marksArr.length()).map { j ->
                    val m = marksArr.getJSONObject(j)
                    SubjectMark(
                        subject = m.optString("subject"),
                        maxMarks = m.optInt("maxMarks", 100),
                        obtained = m.optInt("obtained", 0),
                        grade = m.optString("grade", "A"),
                    )
                }
                SampleStudentResult(
                    rollNumber = o.optString("rollNumber"),
                    studentName = o.optString("studentName"),
                    className = o.optString("className"),
                    fatherName = o.optString("fatherName"),
                    session = o.optString("session"),
                    marks = marks,
                    attendancePercent = o.optInt("attendancePercent", 90),
                )
            }
        } catch (_: Exception) {
            SchoolRepository.sampleResults
        }
    }

    fun saveResults(list: List<SampleStudentResult>) {
        val arr = JSONArray()
        list.forEach { r ->
            val marksArr = JSONArray()
            r.marks.forEach { m ->
                marksArr.put(
                    JSONObject()
                        .put("subject", m.subject)
                        .put("maxMarks", m.maxMarks)
                        .put("obtained", m.obtained)
                        .put("grade", m.grade),
                )
            }
            arr.put(
                JSONObject()
                    .put("rollNumber", r.rollNumber)
                    .put("studentName", r.studentName)
                    .put("className", r.className)
                    .put("fatherName", r.fatherName)
                    .put("session", r.session)
                    .put("attendancePercent", r.attendancePercent)
                    .put("marks", marksArr),
            )
        }
        prefs.edit().putString(KEY_RESULTS, arr.toString()).apply()
    }

    fun loadAttendance(): List<AttendanceSubmission> {
        val raw = prefs.getString(KEY_ATTENDANCE, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                AttendanceSubmission(
                    id = o.optString("id"),
                    teacherName = o.optString("teacherName"),
                    staffId = o.optString("staffId"),
                    classOrShift = o.optString("classOrShift"),
                    remarks = o.optString("remarks"),
                    photoUri = Uri.parse(o.optString("photoUri")),
                    timestamp = o.optString("timestamp"),
                    isVerified = o.optBoolean("isVerified", false),
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveAttendance(list: List<AttendanceSubmission>) {
        val arr = JSONArray()
        list.forEach { a ->
            arr.put(
                JSONObject()
                    .put("id", a.id)
                    .put("teacherName", a.teacherName)
                    .put("staffId", a.staffId)
                    .put("classOrShift", a.classOrShift)
                    .put("remarks", a.remarks)
                    .put("photoUri", a.photoUri.toString())
                    .put("timestamp", a.timestamp)
                    .put("isVerified", a.isVerified),
            )
        }
        prefs.edit().putString(KEY_ATTENDANCE, arr.toString()).apply()
    }

    private fun screenFromKey(key: String): SchoolScreen? = when (key) {
        "admission" -> SchoolScreen.Admission
        "teacher_attendance" -> SchoolScreen.TeacherAttendance
        "fee_details" -> SchoolScreen.FeeDetails
        "time_table" -> SchoolScreen.TimeTable
        "results" -> SchoolScreen.Results
        "gallery" -> SchoolScreen.Gallery
        "contact_us" -> SchoolScreen.ContactUs
        else -> null
    }

    companion object {
        private const val PREFS_NAME = "gvm_school_data_store"
        private const val KEY_SETTINGS = "settings_json"
        private const val KEY_NOTICES = "notices_json"
        private const val KEY_FEES = "fees_json"
        private const val KEY_ADMISSIONS = "admissions_json"
        private const val KEY_INQUIRIES = "inquiries_json"
        private const val KEY_RESULTS = "results_json"
        private const val KEY_ATTENDANCE = "attendance_json"
    }
}
