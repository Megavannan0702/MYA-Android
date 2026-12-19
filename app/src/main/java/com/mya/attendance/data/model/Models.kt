package com.mya.attendance.data.model

data class UserInfo(
    val username: String = "",
    val name: String = "",
    val role: String = "student",
    val isRep: Boolean = false
)

data class AuthResponse(
    val token: String = "",
    val user: UserInfo = UserInfo()
)

data class MeResponse(
    val user: UserInfo = UserInfo()
)

data class MessageResponse(
    val message: String = "",
    val error: String? = null
)

data class AttendanceStats(
    val present: Int = 0,
    val total: Int = 0,
    val pct: Double = 0.0,
    val label: String = "",
    val key: String = ""
)

data class CalendarDay(
    val day: Int = 0,
    val date: String = "",
    val status: String = "none" // present, absent, off, none
)

data class PeriodItem(
    val period: Int = 0,
    val subject: String = ""
)

data class StudentDashboardResponse(
    val user: UserInfo = UserInfo(),
    val today: String = "",
    val monthKey: String = "",
    val monthName: String = "",
    val prevMonth: String = "",
    val nextMonth: String = "",
    val semStart: String = "",
    val semEnd: String = "",
    val sem: AttendanceStats = AttendanceStats(),
    val sel: AttendanceStats = AttendanceStats(),
    val weeks: List<List<CalendarDay?>> = emptyList(),
    val months: List<AttendanceStats> = emptyList(),
    val periods: List<PeriodItem> = emptyList()
)

data class StaffReminderResponse(
    val due: Boolean = false,
    val hour: Int = 9
)

data class AttendanceStudentRow(
    val username: String = "",
    val name: String = "",
    val status: String = "-", // P, A, -
    val submittedCount: Int = 0
)

data class StaffAttendanceResponse(
    val date: String = "",
    val reminderDue: Boolean = false,
    val totalAssignments: Int = 0,
    val students: List<AttendanceStudentRow> = emptyList()
)

data class DeptStudent(
    val username: String = "",
    val name: String = "",
    val isRep: Boolean = false
)

data class DeptGroup(
    val id: Int = 0,
    val name: String = "",
    val count: Int = 0,
    val students: List<DeptStudent> = emptyList()
)

data class RepsResponse(
    val groups: List<DeptGroup> = emptyList()
)

data class DepartmentSummary(
    val id: Int = 0,
    val name: String = "",
    val count: Int = 0
)

data class DepartmentsResponse(
    val departments: List<DepartmentSummary> = emptyList()
)

data class AssignmentItem(
    val id: Int = 0,
    val subjectId: Int = 0,
    val number: Int = 0,
    val title: String = "",
    val dueDate: String = "",
    val done: Int = 0,
    val mine: Boolean = false
)

data class SubjectGroup(
    val id: Int = 0,
    val name: String = "",
    val assignments: List<AssignmentItem> = emptyList()
)

data class AssignmentsResponse(
    val subjects: List<SubjectGroup> = emptyList(),
    val totalStudents: Int = 0,
    val isRep: Boolean = false,
    val today: String = ""
)

data class ReviewAssignmentInfo(
    val id: Int = 0,
    val subject: String = "",
    val number: Int = 0,
    val title: String = "",
    val dueDate: String = ""
)

data class ReviewStudent(
    val username: String = "",
    val name: String = "",
    val submitted: Boolean = false
)

data class AssignmentReviewResponse(
    val assignment: ReviewAssignmentInfo = ReviewAssignmentInfo(),
    val canEdit: Boolean = false,
    val students: List<ReviewStudent> = emptyList()
)

data class TimetableResponse(
    val days: List<String> = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"),
    val periods: List<Int> = listOf(1, 2, 3, 4, 5, 6, 7),
    val today: String = "",
    val canEdit: Boolean = false,
    val grid: Map<String, String> = emptyMap()
)

data class LeaveItem(
    val id: Int = 0,
    val username: String = "",
    val fromDate: String = "",
    val toDate: String = "",
    val reason: String = "",
    val status: String = "Pending",
    val decidedBy: String = ""
)

data class LeavesResponse(
    val leaves: List<LeaveItem> = emptyList()
)

data class ProfileField(
    val label: String = "",
    val value: String = ""
)

data class ProfileResponse(
    val user: UserInfo = UserInfo(),
    val fields: List<ProfileField> = emptyList()
)

data class AdminUserRow(
    val username: String = "",
    val name: String = "",
    val password: String = "",
    val role: String = "student",
    val isRep: Boolean = false
)

data class AdminOverviewResponse(
    val semStart: String = "2026-08-01",
    val semEnd: String = "2026-11-30",
    val staff: List<AdminUserRow> = emptyList(),
    val students: List<AdminUserRow> = emptyList(),
    val departments: List<DepartmentSummary> = emptyList(),
    val studentDepts: Map<String, Int> = emptyMap()
)

data class EditableProfileField(
    val key: String = "",
    val value: String = "",
    val type: String = "text"
)

data class AdminProfileResponse(
    val user: UserInfo = UserInfo(),
    val fields: List<EditableProfileField> = emptyList()
)

data class HealthResponse(
    val status: String = "",
    val app: String = "",
    val version: String = ""
)
