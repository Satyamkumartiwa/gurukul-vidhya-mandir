package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LaptopChromebook
import androidx.compose.material.icons.rounded.LocalLibrary
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WaterDrop
import com.example.R

object SchoolRepository {

    const val SCHOOL_NAME = "GURUKUL VIDYA MANDIR"
    const val AFFILIATION = "C.B.S.E. Curriculum"
    const val TRUST_NAME = "A Unit of OM SHAKTI Social & Educational Welfare Trust"
    const val HINDI_MOTTO = "“शिक्षा ही सफलता की कुंजी है”"
    const val ENGLISH_TAGLINE = "Educate • Empower • Excel"
    const val EMAIL = "info@gurukulvidyamandir.com"
    const val PHONE_PRIMARY = "9142743094"
    const val PHONE_SECONDARY = "9304438922"
    const val ADDRESS_FULL = "Nariyar, Near Panchmukhi Hanuman Mandir, Motipur, Muzaffarpur - 843109"
    const val ADDRESS_SHORT = "Nariyar, Motipur, Muzaffarpur, Bihar – 843109"
    const val OFFICE_HOURS = "Mon – Sat: 8:00 AM – 2:30 PM"

    val defaultSettings = SchoolSettings(
        schoolName = SCHOOL_NAME,
        affiliation = AFFILIATION,
        trustName = TRUST_NAME,
        hindiMotto = HINDI_MOTTO,
        englishTagline = ENGLISH_TAGLINE,
        email = EMAIL,
        phonePrimary = PHONE_PRIMARY,
        phoneSecondary = PHONE_SECONDARY,
        addressFull = ADDRESS_FULL,
        addressShort = ADDRESS_SHORT,
        officeHours = OFFICE_HOURS,
        activeSession = "Session 2026–27",
        admissionOpen = true,
    )

    val heroCheckpoints = listOf(
        "Quality Education",
        "Experienced Teachers",
        "Smart Classes",
        "Holistic Development",
    )

    val featureHighlights = listOf(
        FeatureHighlight(
            id = "cbse",
            title = "CBSE Curriculum",
            subtitle = "Structured national syllabus with conceptual clarity.",
            icon = Icons.AutoMirrored.Rounded.MenuBook,
        ),
        FeatureHighlight(
            id = "results",
            title = "Excellent Results",
            subtitle = "Consistent academic growth and top board performers.",
            icon = Icons.Rounded.EmojiEvents,
        ),
        FeatureHighlight(
            id = "smart",
            title = "Smart Classrooms",
            subtitle = "Interactive digital boards for visual learning.",
            icon = Icons.Rounded.DesktopWindows,
        ),
        FeatureHighlight(
            id = "faculty",
            title = "Experienced Faculty",
            subtitle = "Caring, qualified teachers mentoring every child.",
            icon = Icons.Rounded.Groups,
        ),
        FeatureHighlight(
            id = "safe",
            title = "Safe & Child-Friendly Campus",
            subtitle = "CCTV-monitored campus with caring supervision.",
            icon = Icons.Rounded.Park,
        ),
        FeatureHighlight(
            id = "overall",
            title = "Overall Development",
            subtitle = "Balanced focus on values, sports, arts, and leadership.",
            icon = Icons.Rounded.Star,
        ),
    )

    val notices = listOf(
        SchoolNotice(
            id = "n1",
            title = "Admission Open for Session 2026–27",
            date = "12 Dec 2026",
            isNew = true,
            category = NoticeCategory.ADMISSION,
            summary = "Admissions are open from Nursery to Class X for the 2026–27 academic session.",
            details = "Parents seeking admission for their wards in Nursery, LKG, UKG, and Classes I to X may submit the online inquiry form or visit the school admission desk on working days between 8:30 AM and 1:30 PM with birth certificate, Aadhaar copy, and passport photographs.",
            actionLabel = "Open Admission Form",
            actionScreen = SchoolScreen.Admission,
        ),
        SchoolNotice(
            id = "n2",
            title = "Teacher Attendance: Upload Photo",
            date = "10 Dec 2026",
            isNew = true,
            category = NoticeCategory.STAFF,
            summary = "All faculty members are requested to log daily attendance with a campus photo.",
            details = "As part of the school's digital attendance protocol under OM SHAKTI Social & Educational Welfare Trust, teachers must record their daily morning arrival by uploading a timestamped photo through the Teacher Attendance portal before 8:15 AM.",
            actionLabel = "Upload Attendance Photo",
            actionScreen = SchoolScreen.TeacherAttendance,
        ),
        SchoolNotice(
            id = "n3",
            title = "APAR Card Camp Tomorrow",
            date = "09 Dec 2026",
            isNew = true,
            category = NoticeCategory.EVENTS,
            summary = "Special APAAR / APAR student ID verification camp inside the campus auditorium.",
            details = "A dedicated camp for generating and verifying student APAR Cards will be conducted on campus from 9:00 AM to 1:00 PM. Parents are kindly requested to bring the student's Aadhaar card and signed consent slip.",
            actionLabel = "Contact Helpdesk",
            actionScreen = SchoolScreen.ContactUs,
        ),
        SchoolNotice(
            id = "n4",
            title = "Fee Payment Last Date Extended",
            date = "05 Dec 2026",
            isNew = true,
            category = NoticeCategory.FEES,
            summary = "Tuition fee submission deadline for the current quarter is extended by 10 days.",
            details = "Considering parents' requests, the last date for quarterly tuition and transport fee submission has been extended without late fee charges. Please review the updated class-wise fee breakdown before paying at the accounts counter.",
            actionLabel = "View Fee Details",
            actionScreen = SchoolScreen.FeeDetails,
        ),
        SchoolNotice(
            id = "n5",
            title = "Winter Timing Schedule Notice",
            date = "28 Nov 2026",
            isNew = false,
            category = NoticeCategory.EVENTS,
            summary = "Revised morning assembly and dismissal timings for December–January.",
            details = "During the winter season, school assembly will begin at 8:45 AM and regular classes will run until 2:30 PM. School buses will ply 30 minutes later than the summer schedule.",
            actionLabel = "View Time Table",
            actionScreen = SchoolScreen.TimeTable,
        ),
        SchoolNotice(
            id = "n6",
            title = "Annual Sports & Cultural Week",
            date = "20 Nov 2026",
            isNew = false,
            category = NoticeCategory.EVENTS,
            summary = "Students are invited to register for track events, quiz, drawing, and cultural stage programs.",
            details = "House captains and class teachers will collect participant names for athletics, debate, rangoli, science exhibition, and classical/folk dance performances.",
            actionLabel = "Explore Gallery",
            actionScreen = SchoolScreen.Gallery,
        ),
    )

    val quickLinks = listOf(
        QuickLinkItem(
            id = "admission",
            title = "Admission Form",
            subtitle = "Session 2026–27",
            icon = Icons.Rounded.Assignment,
            targetScreen = SchoolScreen.Admission,
        ),
        QuickLinkItem(
            id = "fees",
            title = "Fee Details",
            subtitle = "Structure & calculator",
            icon = Icons.Rounded.CurrencyRupee,
            targetScreen = SchoolScreen.FeeDetails,
        ),
        QuickLinkItem(
            id = "timetable",
            title = "Time Table",
            subtitle = "Class-wise periods",
            icon = Icons.Rounded.CalendarMonth,
            targetScreen = SchoolScreen.TimeTable,
        ),
        QuickLinkItem(
            id = "results",
            title = "Results",
            subtitle = "Sample marksheets",
            icon = Icons.Rounded.EmojiEvents,
            targetScreen = SchoolScreen.Results,
        ),
        QuickLinkItem(
            id = "services",
            title = "Online Services",
            subtitle = "Attendance & tools",
            icon = Icons.Rounded.LaptopChromebook,
            targetScreen = SchoolScreen.OnlineServices,
        ),
        QuickLinkItem(
            id = "contact",
            title = "Contact Us",
            subtitle = "Call, email & map",
            icon = Icons.Rounded.Call,
            targetScreen = SchoolScreen.ContactUs,
        ),
    )

    val academicWings = listOf(
        AcademicWing(
            id = "pre_primary",
            title = "Foundation Wing",
            grades = "Nursery • LKG • UKG",
            description = "Play-way Montessori learning focused on joyful discovery, phonics, rhythm, and early social confidence.",
            subjects = listOf("English Phonics", "Hindi Akshar", "Number Play", "Art & Craft", "Storytelling"),
            icon = Icons.Rounded.ChildCare,
        ),
        AcademicWing(
            id = "primary",
            title = "Primary Wing",
            grades = "Classes I – V",
            description = "Strong core foundation in literacy, numeracy, environmental curiosity, moral values, and smart-board activities.",
            subjects = listOf("English", "Hindi", "Mathematics", "EVS", "Computer", "General Knowledge"),
            icon = Icons.AutoMirrored.Rounded.MenuBook,
        ),
        AcademicWing(
            id = "middle",
            title = "Middle Wing",
            grades = "Classes VI – VIII",
            description = "Hands-on lab exploration, critical thinking, Olympiad preparation, Sanskrit, and team project learning.",
            subjects = listOf("English", "Hindi", "Mathematics", "Science", "Social Science", "Sanskrit", "IT"),
            icon = Icons.Rounded.Science,
        ),
        AcademicWing(
            id = "secondary",
            title = "Secondary Wing",
            grades = "Classes IX – X",
            description = "Focused CBSE board mentoring with regular mock tests, doubt-clearing clinics, and career guidance.",
            subjects = listOf("English Core", "Hindi / Sanskrit", "Mathematics", "Science", "Social Studies", "AI & IT"),
            icon = Icons.Rounded.School,
        ),
    )

    val facilities = listOf(
        FacilityItem(
            id = "f_smart",
            title = "Smart Classrooms",
            description = "Interactive digital panels with visual CBSE lessons that make concepts engaging and memorable.",
            icon = Icons.Rounded.DesktopWindows,
            imageRes = R.drawable.img_smart_classroom,
        ),
        FacilityItem(
            id = "f_campus",
            title = "Safe Green Campus",
            description = "Spacious, airy building surrounded by greenery, CCTV monitoring, and secure entry gates.",
            icon = Icons.Rounded.Security,
            imageRes = R.drawable.img_campus_building,
        ),
        FacilityItem(
            id = "f_science",
            title = "Science & Math Labs",
            description = "Well-equipped Physics, Chemistry, Biology, and Mathematics kits for practical discovery.",
            icon = Icons.Rounded.Science,
        ),
        FacilityItem(
            id = "f_computer",
            title = "Computer Lab",
            description = "Modern desktops teaching digital literacy, typing, logic building, and school IT syllabus.",
            icon = Icons.Rounded.Computer,
        ),
        FacilityItem(
            id = "f_library",
            title = "Library & Reading Room",
            description = "Curated collection of encyclopedias, Hindi & English storybooks, CBSE guides, and dailies.",
            icon = Icons.Rounded.LocalLibrary,
        ),
        FacilityItem(
            id = "f_transport",
            title = "Safe School Transport",
            description = "Reliable bus routes covering Motipur, Nariyar, and nearby areas with trained staff.",
            icon = Icons.Rounded.DirectionsBus,
        ),
        FacilityItem(
            id = "f_sports",
            title = "Playground & Sports",
            description = "Open field for athletics, cricket, badminton, kho-kho, yoga, and morning assembly.",
            icon = Icons.Rounded.SportsSoccer,
        ),
        FacilityItem(
            id = "f_water",
            title = "RO Drinking Water & Hygiene",
            description = "Clean filtered water stations and sanitized washrooms maintained daily.",
            icon = Icons.Rounded.WaterDrop,
        ),
    )

    val galleryItems = listOf(
        GalleryItem(
            id = "g1",
            title = "Gurukul Main Campus",
            caption = "A welcoming, sunlit two-story CBSE campus in Nariyar, Motipur, Muzaffarpur.",
            category = GalleryCategory.CAMPUS,
            date = "Academic Session 2026–27",
            imageRes = R.drawable.img_campus_building,
        ),
        GalleryItem(
            id = "g2",
            title = "Joyful Learners",
            caption = "Our students embody confidence, curiosity, and pride in learning every single day.",
            category = GalleryCategory.ACTIVITIES,
            date = "Morning Assembly",
            imageRes = R.drawable.img_school_hero,
        ),
        GalleryItem(
            id = "g3",
            title = "Interactive Smart Classroom",
            caption = "Visual digital lessons with active participation and caring faculty guidance.",
            category = GalleryCategory.CLASSROOMS,
            date = "Digital Learning Wing",
            imageRes = R.drawable.img_smart_classroom,
        ),
        GalleryItem(
            id = "g4",
            title = "School Crest & Values",
            caption = "Emblem of OM SHAKTI Social & Educational Welfare Trust — Knowledge is Power.",
            category = GalleryCategory.EVENTS,
            date = "Foundation Identity",
            imageRes = R.drawable.img_school_crest,
        ),
    )

    val feeStructure = listOf(
        FeeRow("nur_ukg", "Nursery – UKG", 2500, 1800, 650, 500, 300),
        FeeRow("i_v", "Classes I – V", 3000, 2200, 850, 550, 450),
        FeeRow("vi_viii", "Classes VI – VIII", 3500, 2600, 1100, 600, 650),
        FeeRow("ix_x", "Classes IX – X", 4500, 3200, 1450, 650, 900),
    )

    val classesList = listOf("Nursery", "LKG", "UKG", "Class I", "Class II", "Class III", "Class IV", "Class V", "Class VI", "Class VII", "Class VIII", "Class IX", "Class X")
    val timeTableClasses = listOf("Class I", "Class V", "Class VIII", "Class X")
    val weekDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    fun getTimeTable(className: String, day: String): List<TimeTablePeriod> {
        val offset = (className.hashCode() + day.hashCode()).let { kotlin.math.abs(it) % 3 }
        val baseSubjects = when (className) {
            "Class I" -> listOf("English Reading", "Hindi Akshar", "Number Magic", "EVS Stories", "Art & Craft", "Games & Yoga")
            "Class V" -> listOf("Mathematics", "English Grammar", "Science Explorer", "Hindi Vyakaran", "Social Studies", "Computer Lab")
            "Class VIII" -> listOf("Mathematics", "Science & Lab", "English Lit.", "Social Science", "Sanskrit / Hindi", "IT & Coding")
            else -> listOf("Mathematics", "Physics / Chem", "English Core", "Social Studies", "Hindi / Sanskrit", "AI & Mock Test")
        }
        val rotated = baseSubjects.indices.map { i -> baseSubjects[(i + offset) % baseSubjects.size] }
        val teachers = listOf("Mrs. Sunita Devi", "Mr. Rajesh Kumar", "Ms. Priya Sharma", "Mr. Amit Verma", "Mrs. Kavita Singh", "Mr. Deepak Thakur")
        return listOf(
            TimeTablePeriod("Assembly", "8:30 – 8:50 AM", "Morning Prayer & Thought", "All Faculty", isBreak = true),
            TimeTablePeriod("Period 1", "8:50 – 9:35 AM", rotated[0], teachers[0]),
            TimeTablePeriod("Period 2", "9:35 – 10:20 AM", rotated[1], teachers[1]),
            TimeTablePeriod("Period 3", "10:20 – 11:05 AM", rotated[2], teachers[2]),
            TimeTablePeriod("Recess", "11:05 – 11:30 AM", "Lunch Break & Hydration", "Supervised Courtyard", isBreak = true),
            TimeTablePeriod("Period 4", "11:30 – 12:15 PM", rotated[3], teachers[3]),
            TimeTablePeriod("Period 5", "12:15 – 1:00 PM", rotated[4], teachers[4]),
            TimeTablePeriod("Period 6", "1:00 – 1:45 PM", rotated[5], teachers[5]),
        )
    }

    val sampleResults = listOf(
        SampleStudentResult(
            rollNumber = "101",
            studentName = "Aarav Kumar",
            className = "Class X",
            fatherName = "Mr. Sanjeev Kumar",
            session = "2025–26 (Sample Preview)",
            attendancePercent = 94,
            marks = listOf(
                SubjectMark("English Core", 100, 91, "A+"),
                SubjectMark("Hindi", 100, 88, "A"),
                SubjectMark("Mathematics", 100, 95, "A+"),
                SubjectMark("Science", 100, 92, "A+"),
                SubjectMark("Social Studies", 100, 86, "A"),
            ),
        ),
        SampleStudentResult(
            rollNumber = "102",
            studentName = "Ananya Kumari",
            className = "Class VIII",
            fatherName = "Mr. Manoj Singh",
            session = "2025–26 (Sample Preview)",
            attendancePercent = 97,
            marks = listOf(
                SubjectMark("English", 100, 94, "A+"),
                SubjectMark("Hindi", 100, 90, "A+"),
                SubjectMark("Mathematics", 100, 89, "A"),
                SubjectMark("Science", 100, 93, "A+"),
                SubjectMark("Social Science", 100, 91, "A+"),
            ),
        ),
        SampleStudentResult(
            rollNumber = "103",
            studentName = "Rohan Raj",
            className = "Class V",
            fatherName = "Mr. Suresh Prasad",
            session = "2025–26 (Sample Preview)",
            attendancePercent = 91,
            marks = listOf(
                SubjectMark("English", 100, 84, "A"),
                SubjectMark("Hindi", 100, 87, "A"),
                SubjectMark("Mathematics", 100, 82, "A"),
                SubjectMark("EVS", 100, 88, "A"),
                SubjectMark("Computer", 100, 92, "A+"),
            ),
        ),
    )

    val leadershipValues = listOf(
        "Moral Values with Modern CBSE Learning" to "Blending timeless Indian sanskar with digital smart classrooms and practical inquiry.",
        "Individual Attention" to "Balanced classroom ratios so every student feels seen, heard, and encouraged to excel.",
        "Safe & Supportive Community" to "Strong parent-teacher partnership managed by OM SHAKTI Social & Educational Welfare Trust.",
    )
}
