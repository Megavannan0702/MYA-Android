package com.mya.attendance.data.local

import com.mya.attendance.data.model.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Fully functional offline Demo Mode backend mirroring MYA v7.2 rules and seed data.
 * Allows Google Play reviewers, students, and admins to explore every role screen
 * even before connecting a live Vercel HTTPS backend URL.
 *
 * Demo credentials:
 *  - Student (Class Rep): CSE24001 / 1234
 *  - Student:             CSE24002 / 1234
 *  - Staff:               STF001   / staff@123
 *  - Admin:               admin    / admin@123
 */
class DemoRepository {
    private val istTz = TimeZone.getTimeZone("Asia/Kolkata")
    private val isoFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = istTz }
    private val ymFmt = SimpleDateFormat("yyyy-MM", Locale.US).apply { timeZone = istTz }
    private val monthNameFmt = SimpleDateFormat("MMMM yyyy", Locale.US).apply { timeZone = istTz }
    private val fullDateFmt = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.US).apply { timeZone = istTz }
    private val dayNameFmt = SimpleDateFormat("EEEE", Locale.US).apply { timeZone = istTz }

    private val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
    private val periods = listOf(1, 2, 3, 4, 5, 6, 7)
    private val studentFields = listOf(
        "Admission No.", "Admission Date", "Register No.", "Batch",
        "Programme", "Section", "Semester", "Date of Birth", "Blood Group"
    )
    private val staffFields = listOf("Department", "Designation", "Email", "Phone", "Date of Birth", "Blood Group")

    private data class MutableUser(var username: String, var password: String, var role: String, var name: String, var isRep: Boolean = false)
    private data class MutableSubject(val id: Int, var name: String)
    private data class MutableAssignment(val id: Int, val subjectId: Int, val number: Int, var title: String, var dueDate: String, val createdBy: String)
    private data class MutableLeave(val id: Int, val username: String, val fromDate: String, val toDate: String, val reason: String, var status: String = "Pending", var decidedBy: String = "")
    private data class MutableDept(val id: Int, var name: String)

    private val users = linkedMapOf<String, MutableUser>()
    private val attendance = mutableMapOf<Pair<String, String>, String>() // (username, yyyy-MM-dd) -> P/A
    private val timetable = mutableMapOf<String, String>() // "Monday1" -> subject
    private val leaves = mutableListOf<MutableLeave>()
    private val subjects = mutableListOf<MutableSubject>()
    private val assignments = mutableListOf<MutableAssignment>()
    private val submissions = mutableMapOf<Pair<Int, String>, Boolean>()
    private val profiles = mutableMapOf<Pair<String, String>, String>()
    private val departments = mutableListOf<MutableDept>()
    private val studentDepts = mutableMapOf<String, Int>()

    private var semStart = "2026-08-01"
    private var semEnd = "2026-11-30"
    private var nextSubjectId = 1
    private var nextAssignmentId = 1
    private var nextLeaveId = 1
    private var nextDeptId = 1

    init {
        seed()
    }

    private fun seed() {
        users["admin"] = MutableUser("admin", "admin@123", "admin", "Administrator", false)
        users["STF001"] = MutableUser("STF001", "staff@123", "staff", "Dr. Karthik Raja", false)

        val deptAiml = MutableDept(nextDeptId++, "AIML")
        val deptCse = MutableDept(nextDeptId++, "CSE")
        departments.addAll(listOf(deptAiml, deptCse))

        val studentNames = listOf(
            "Arjun Kumar", "Divya Shree", "Karthikeyan S", "Meena Lakshmi", "Pravin Raj",
            "Sneha Priya", "Vikramaditya R", "Ananya Devi", "Bharath M", "Charumathi V",
            "Deepak N", "Eswari K"
        )
        studentNames.forEachIndexed { idx, name ->
            val roll = if (idx < 6) String.format(Locale.US, "CSE24%03d", idx + 1)
            else String.format(Locale.US, "AIML24%03d", idx - 5)
            users[roll] = MutableUser(roll, "1234", "student", name, isRep = (idx == 0 || idx == 6))
            studentDepts[roll] = if (idx < 6) deptCse.id else deptAiml.id
            val tail = roll.filter { it.isDigit() }.takeLast(3).padStart(3, '0')
            profiles[roll to "Register No."] = "110524148$tail"
            profiles[roll to "Batch"] = "2024-2028"
            profiles[roll to "Programme"] = "B.E - CSE (ARTIFICIAL INTELLIGENCE AND MACHINE LEARNING ENGINEERING)"
            profiles[roll to "Section"] = "A"
            profiles[roll to "Semester"] = "5 SEMESTER"
            profiles[roll to "Blood Group"] = listOf("O+", "A+", "B+", "AB+")[idx % 4]
        }

        profiles["STF001" to "Department"] = "CSE (AI & ML)"
        profiles["STF001" to "Designation"] = "Assistant Professor"
        profiles["STF001" to "Email"] = "karthik@college.edu"
        profiles["STF001" to "Phone"] = "9876543210"

        // Sample timetable
        val sampleSubjects = listOf("AI & ML", "DBMS", "OS", "CN", "Java", "Math", "Lab")
        days.forEachIndexed { dIdx, d ->
            periods.forEachIndexed { pIdx, p ->
                timetable["$d$p"] = sampleSubjects[(dIdx + pIdx) % sampleSubjects.size]
            }
        }

        // Sample attendance over last 24 non-Sunday days up to today
        val cal = Calendar.getInstance(istTz)
        var markedDays = 0
        while (markedDays < 22) {
            cal.add(Calendar.DAY_OF_MONTH, -1)
            if (cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) continue
            val iso = isoFmt.format(cal.time)
            users.values.filter { it.role == "student" }.forEachIndexed { sIdx, s ->
                val present = ((markedDays + sIdx) % 6 != 0)
                attendance[s.username to iso] = if (present) "P" else "A"
            }
            markedDays++
        }

        // Sample subjects & assignments
        val s1 = MutableSubject(nextSubjectId++, "Artificial Intelligence")
        val s2 = MutableSubject(nextSubjectId++, "Database Systems")
        subjects.addAll(listOf(s1, s2))

        val a1 = MutableAssignment(nextAssignmentId++, s1.id, 1, "Search Algorithms Report", plusDays(-2), "STF001")
        val a2 = MutableAssignment(nextAssignmentId++, s1.id, 2, "Heuristic Problem Set", plusDays(7), "STF001")
        val a3 = MutableAssignment(nextAssignmentId++, s2.id, 1, "ER Diagram Design", plusDays(5), "STF001")
        assignments.addAll(listOf(a1, a2, a3))

        users.values.filter { it.role == "student" }.forEachIndexed { idx, s ->
            submissions[a1.id to s.username] = idx % 4 != 0
            submissions[a2.id to s.username] = idx % 3 == 0
            submissions[a3.id to s.username] = idx % 2 == 0
        }

        // Sample leaves
        leaves.add(MutableLeave(nextLeaveId++, "CSE24002", plusDays(2), plusDays(3), "Family function", "Pending", ""))
        leaves.add(MutableLeave(nextLeaveId++, "CSE24001", plusDays(-10), plusDays(-9), "Medical checkup", "Approved", "Dr. Karthik Raja"))
    }

    private fun plusDays(offset: Int): String {
        val c = Calendar.getInstance(istTz)
        c.add(Calendar.DAY_OF_MONTH, offset)
        return isoFmt.format(c.time)
    }

    private fun todayIso(): String = isoFmt.format(Calendar.getInstance(istTz).time)

    private fun toUserInfo(u: MutableUser) = UserInfo(u.username, u.name, u.role, u.isRep)

    private fun stats(username: String, startIso: String, endIso: String): AttendanceStats {
        var total = 0
        var present = 0
        attendance.forEach { (k, v) ->
            if (k.first == username && k.second >= startIso && k.second <= endIso) {
                total++
                if (v == "P") present++
            }
        }
        val pct = if (total > 0) Math.round(present * 1000.0 / total) / 10.0 else 0.0
        return AttendanceStats(present = present, total = total, pct = pct)
    }

    fun reminderDue(): Boolean {
        val now = Calendar.getInstance(istTz)
        if (now.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) return false
        if (now.get(Calendar.HOUR_OF_DAY) < 9) return false
        val today = todayIso()
        return attendance.keys.none { it.second == today }
    }

    fun login(username: String, password: String, role: String): Result<AuthResponse> {
        val u = users.values.firstOrNull {
            it.username.equals(username.trim(), ignoreCase = role == "student") &&
                it.password == password &&
                it.role == role.lowercase(Locale.US)
        } ?: return Result.failure(IllegalArgumentException("Invalid ID, password or role.\nDemo: CSE24001/1234, STF001/staff@123, admin/admin@123"))
        return Result.success(AuthResponse(token = "demo-${u.username}", user = toUserInfo(u)))
    }

    fun studentDashboard(user: UserInfo, monthKey: String?): StudentDashboardResponse {
        val todayCal = Calendar.getInstance(istTz)
        val cal = Calendar.getInstance(istTz)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        if (!monthKey.isNullOrBlank()) {
            try {
                val parsed = ymFmt.parse(monthKey)
                if (parsed != null) {
                    cal.time = parsed
                    cal.set(Calendar.DAY_OF_MONTH, 1)
                }
            } catch (_: Exception) {}
        }
        val year = cal.get(Calendar.YEAR)
        val monthZero = cal.get(Calendar.MONTH)
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

        // Build Monday-first weeks matrix
        val firstDow = cal.get(Calendar.DAY_OF_WEEK) // Sun=1, Mon=2..Sat=7
        val leadBlanks = (firstDow + 5) % 7
        val flat = mutableListOf<CalendarDay?>()
        repeat(leadBlanks) { flat.add(null) }
        for (d in 1..maxDay) {
            val iso = String.format(Locale.US, "%04d-%02d-%02d", year, monthZero + 1, d)
            val rec = attendance[user.username to iso]
            val col = (leadBlanks + d - 1) % 7
            val st = when {
                rec == "P" -> "present"
                rec == "A" -> "absent"
                col == 6 -> "off"
                else -> "none"
            }
            flat.add(CalendarDay(d, iso, st))
        }
        while (flat.size % 7 != 0) flat.add(null)
        val weeks = flat.chunked(7)

        val selStart = String.format(Locale.US, "%04d-%02d-01", year, monthZero + 1)
        val selEnd = String.format(Locale.US, "%04d-%02d-%02d", year, monthZero + 1, maxDay)
        val sel = stats(user.username, selStart, selEnd)

        val prevCal = (cal.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
        val nextCal = (cal.clone() as Calendar).apply { add(Calendar.MONTH, 1) }

        val months = mutableListOf<AttendanceStats>()
        val cur = Calendar.getInstance(istTz)
        try {
            cur.time = isoFmt.parse(semStart) ?: cur.time
            cur.set(Calendar.DAY_OF_MONTH, 1)
            val endDate = isoFmt.parse(semEnd) ?: cur.time
            while (!cur.time.after(endDate)) {
                val cStart = isoFmt.format(cur.time).coerceAtLeast(semStart)
                val last = cur.getActualMaximum(Calendar.DAY_OF_MONTH)
                val cEnd = String.format(Locale.US, "%04d-%02d-%02d", cur.get(Calendar.YEAR), cur.get(Calendar.MONTH) + 1, last)
                    .coerceAtMost(semEnd)
                val st = stats(user.username, cStart, cEnd).copy(
                    label = monthNameFmt.format(cur.time),
                    key = ymFmt.format(cur.time)
                )
                months.add(st)
                cur.add(Calendar.MONTH, 1)
            }
        } catch (_: Exception) {}

        val todayDayName = dayNameFmt.format(todayCal.time)
        val todayPeriods = if (todayDayName in days) {
            periods.mapNotNull { p ->
                val sub = timetable["$todayDayName$p"].orEmpty()
                if (sub.isNotBlank()) PeriodItem(p, sub) else null
            }
        } else emptyList()

        return StudentDashboardResponse(
            user = users[user.username]?.let(::toUserInfo) ?: user,
            today = fullDateFmt.format(todayCal.time),
            monthKey = ymFmt.format(cal.time),
            monthName = monthNameFmt.format(cal.time),
            prevMonth = ymFmt.format(prevCal.time),
            nextMonth = ymFmt.format(nextCal.time),
            semStart = semStart,
            semEnd = semEnd,
            sem = stats(user.username, semStart, semEnd),
            sel = sel,
            weeks = weeks,
            months = months,
            periods = todayPeriods
        )
    }

    fun staffAttendance(date: String): StaffAttendanceResponse {
        val targetDate = date.ifBlank { todayIso() }
        val students = users.values.filter { it.role == "student" }.sortedBy { it.username }
        val totalA = assignments.size
        return StaffAttendanceResponse(
            date = targetDate,
            reminderDue = reminderDue(),
            totalAssignments = totalA,
            students = students.map { s ->
                val subCount = assignments.count { submissions[it.id to s.username] == true }
                AttendanceStudentRow(
                    username = s.username,
                    name = s.name,
                    status = attendance[s.username to targetDate] ?: "-",
                    submittedCount = subCount
                )
            }
        )
    }

    fun saveAttendance(date: String, records: Map<String, String>): String {
        records.forEach { (u, v) ->
            if (v == "P" || v == "A") attendance[u to date] = v
            else attendance.remove(u to date)
        }
        return "Attendance saved for $date (Demo Mode)"
    }

    private fun deptGroups(): List<DeptGroup> {
        val groups = departments.sortedBy { it.name }.map { d ->
            val st = users.values.filter { it.role == "student" && studentDepts[it.username] == d.id }
                .sortedBy { it.username }
                .map { DeptStudent(it.username, it.name, it.isRep) }
            DeptGroup(d.id, d.name, st.size, st)
        }.toMutableList()
        val unassigned = users.values.filter { it.role == "student" && studentDepts[it.username] == null }
            .sortedBy { it.username }
            .map { DeptStudent(it.username, it.name, it.isRep) }
        if (unassigned.isNotEmpty()) {
            groups.add(DeptGroup(0, "Not assigned", unassigned.size, unassigned))
        }
        return groups
    }

    fun getReps(): RepsResponse = RepsResponse(deptGroups())

    fun saveReps(chosen: List<String>): String {
        val set = chosen.toSet()
        users.values.filter { it.role == "student" }.forEach { it.isRep = it.username in set }
        return "Representatives updated (Demo Mode)"
    }

    fun getDepartments(): DepartmentsResponse =
        DepartmentsResponse(deptGroups().map { DepartmentSummary(it.id, it.name, it.count) })

    fun getDepartmentDetail(did: Int): DeptGroup =
        deptGroups().firstOrNull { it.id == did } ?: DeptGroup(0, "Not found", 0, emptyList())

    private fun repScope(username: String): List<MutableUser> {
        val did = studentDepts[username]
        return users.values.filter { it.role == "student" && studentDepts[it.username] == did }.sortedBy { it.username }
    }

    fun getAssignments(user: UserInfo): AssignmentsResponse {
        val liveUser = users[user.username]
        val rep = liveUser?.role == "student" && liveUser.isRep
        val scopeIds = if (rep) repScope(user.username).map { it.username }.toSet() else emptySet()
        val total = if (rep) scopeIds.size else users.values.count { it.role == "student" }
        val groups = subjects.sortedBy { it.name }.map { s ->
            val items = assignments.filter { it.subjectId == s.id }.sortedBy { it.number }.map { a ->
                val done = users.values.count { u ->
                    u.role == "student" && (!rep || u.username in scopeIds) && submissions[a.id to u.username] == true
                }
                AssignmentItem(
                    id = a.id,
                    subjectId = a.subjectId,
                    number = a.number,
                    title = a.title,
                    dueDate = a.dueDate,
                    done = done,
                    mine = submissions[a.id to user.username] == true
                )
            }
            SubjectGroup(s.id, s.name, items)
        }
        return AssignmentsResponse(groups, total, rep, todayIso())
    }

    fun addSubject(name: String): Result<String> {
        val clean = name.trim()
        if (clean.isEmpty()) return Result.failure(IllegalArgumentException("Subject name is required."))
        if (subjects.any { it.name.equals(clean, ignoreCase = true) }) {
            return Result.failure(IllegalArgumentException("Subject already exists."))
        }
        subjects.add(MutableSubject(nextSubjectId++, clean))
        return Result.success("Subject added.")
    }

    fun deleteSubject(id: Int): String {
        val aids = assignments.filter { it.subjectId == id }.map { it.id }.toSet()
        submissions.keys.removeAll { it.first in aids }
        assignments.removeAll { it.subjectId == id }
        subjects.removeAll { it.id == id }
        return "Subject deleted."
    }

    fun addAssignment(subjectId: Int, title: String, dueDate: String, createdBy: String): Result<String> {
        val existing = assignments.filter { it.subjectId == subjectId }
        if (existing.size >= 4) return Result.failure(IllegalArgumentException("A subject can have only 4 assignments."))
        if (title.isBlank() || dueDate.isBlank()) return Result.failure(IllegalArgumentException("Title and due date are required."))
        val used = existing.map { it.number }.toSet()
        val num = (1..4).first { it !in used }
        assignments.add(MutableAssignment(nextAssignmentId++, subjectId, num, title.trim(), dueDate.trim(), createdBy))
        return Result.success("Created A$num.")
    }

    fun deleteAssignment(id: Int): String {
        submissions.keys.removeAll { it.first == id }
        assignments.removeAll { it.id == id }
        return "Assignment deleted."
    }

    fun getAssignmentReview(user: UserInfo, aid: Int): AssignmentReviewResponse {
        val a = assignments.first { it.id == aid }
        val subj = subjects.firstOrNull { it.id == a.subjectId }?.name ?: ""
        val liveUser = users[user.username]
        val canEdit = liveUser?.role == "student" && liveUser.isRep
        val students = if (canEdit) repScope(user.username) else users.values.filter { it.role == "student" }.sortedBy { it.username }
        return AssignmentReviewResponse(
            assignment = ReviewAssignmentInfo(a.id, subj, a.number, a.title, a.dueDate),
            canEdit = canEdit,
            students = students.map { ReviewStudent(it.username, it.name, submissions[aid to it.username] == true) }
        )
    }

    fun saveSubmissions(aid: Int, map: Map<String, Boolean>): String {
        map.forEach { (u, ok) -> submissions[aid to u] = ok }
        return "Submissions saved."
    }

    fun getTimetable(user: UserInfo): TimetableResponse {
        val todayDay = dayNameFmt.format(Calendar.getInstance(istTz).time)
        return TimetableResponse(
            days = days,
            periods = periods,
            today = if (todayDay in days) todayDay else "Sunday",
            canEdit = user.role in listOf("staff", "admin"),
            grid = timetable.toMap()
        )
    }

    fun saveTimetable(grid: Map<String, String>): String {
        grid.forEach { (k, v) -> timetable[k] = v.trim() }
        return "Timetable saved."
    }

    fun getLeaves(user: UserInfo): LeavesResponse {
        val rows = if (user.role == "student") leaves.filter { it.username == user.username } else leaves
        return LeavesResponse(
            rows.sortedByDescending { it.id }.map {
                LeaveItem(it.id, it.username, it.fromDate, it.toDate, it.reason, it.status, it.decidedBy)
            }
        )
    }

    fun applyLeave(user: UserInfo, fromDate: String, toDate: String, reason: String): Result<String> {
        if (fromDate.isBlank() || toDate.isBlank() || reason.isBlank()) {
            return Result.failure(IllegalArgumentException("All fields are required."))
        }
        if (toDate < fromDate) {
            return Result.failure(IllegalArgumentException("'To' date cannot be before 'From' date."))
        }
        leaves.add(MutableLeave(nextLeaveId++, user.username, fromDate, toDate, reason.trim()))
        return Result.success("Leave request submitted.")
    }

    fun decideLeave(user: UserInfo, id: Int, decision: String): String {
        leaves.firstOrNull { it.id == id }?.let {
            it.status = decision
            it.decidedBy = user.name
        }
        return "Leave ${decision.lowercase(Locale.US)}."
    }

    fun getProfile(user: UserInfo): ProfileResponse {
        val u = users[user.username] ?: MutableUser(user.username, "", user.role, user.name, user.isRep)
        val fields = if (u.role == "student") studentFields else staffFields
        val list = mutableListOf(
            ProfileField(if (u.role == "student") "Roll No" else "Staff ID", u.username),
            ProfileField("Name", u.name)
        )
        fields.forEach { k ->
            val raw = profiles[u.username to k].orEmpty()
            val pretty = if (raw.isEmpty()) "-" else if (k.contains("Date") && raw.length == 10 && raw[4] == '-') {
                val p = raw.split("-")
                "${p[2]}-${p[1]}-${p[0]}"
            } else raw
            list.add(ProfileField(k, pretty))
        }
        return ProfileResponse(toUserInfo(u), list)
    }

    fun adminOverview(): AdminOverviewResponse = AdminOverviewResponse(
        semStart = semStart,
        semEnd = semEnd,
        staff = users.values.filter { it.role == "staff" }.sortedBy { it.username }
            .map { AdminUserRow(it.username, it.name, it.password, "staff", false) },
        students = users.values.filter { it.role == "student" }.sortedBy { it.username }
            .map { AdminUserRow(it.username, it.name, it.password, "student", it.isRep) },
        departments = departments.sortedBy { it.name }.map { d ->
            DepartmentSummary(d.id, d.name, studentDepts.count { it.value == d.id })
        },
        studentDepts = studentDepts.toMap()
    )

    fun saveSemester(start: String, end: String): Result<String> {
        if (end < start) return Result.failure(IllegalArgumentException("End date cannot be before start date."))
        semStart = start; semEnd = end
        return Result.success("Semester dates saved.")
    }

    fun addUser(role: String, username: String, name: String, password: String, deptId: Int?): Result<String> {
        val id = if (role == "student") username.trim().uppercase(Locale.US) else username.trim()
        if (id.isEmpty() || name.isBlank() || password.isEmpty()) {
            return Result.failure(IllegalArgumentException("ID, name and password are required."))
        }
        if (role == "student" && !(password.length == 4 && password.all { it.isDigit() })) {
            return Result.failure(IllegalArgumentException("Student password must be a 4-digit number."))
        }
        if (users.containsKey(id)) return Result.failure(IllegalArgumentException("This ID already exists."))
        users[id] = MutableUser(id, password, role, name.trim(), false)
        if (role == "student" && deptId != null) studentDepts[id] = deptId
        return Result.success("${role.replaceFirstChar { it.uppercase() }} added.")
    }

    fun updateUser(username: String, name: String, password: String): Result<String> {
        val u = users[username] ?: return Result.failure(IllegalArgumentException("User not found."))
        if (u.role == "student" && !(password.length == 4 && password.all { it.isDigit() })) {
            return Result.failure(IllegalArgumentException("Student password must be a 4-digit number."))
        }
        u.name = name.trim().ifEmpty { u.name }
        u.password = password
        return Result.success("Updated.")
    }

    fun deleteUser(username: String): String {
        if (username != "admin") {
            users.remove(username)
            attendance.keys.removeAll { it.first == username }
            profiles.keys.removeAll { it.first == username }
            studentDepts.remove(username)
            submissions.keys.removeAll { it.second == username }
            leaves.removeAll { it.username == username }
        }
        return "User deleted."
    }

    fun getAdminProfile(username: String): AdminProfileResponse {
        val u = users[username]!!
        val fields = if (u.role == "student") studentFields else staffFields
        return AdminProfileResponse(
            user = toUserInfo(u),
            fields = fields.map { k ->
                EditableProfileField(k, profiles[username to k].orEmpty(), if (k.contains("Date")) "date" else "text")
            }
        )
    }

    fun saveAdminProfile(username: String, name: String, values: Map<String, String>): String {
        users[username]?.let { it.name = name.trim().ifEmpty { it.name } }
        values.forEach { (k, v) -> profiles[username to k] = v.trim() }
        return "Profile saved."
    }

    fun addDepartment(name: String): Result<String> {
        val clean = name.trim().uppercase(Locale.US)
        if (clean.isEmpty()) return Result.failure(IllegalArgumentException("Enter a department name."))
        if (departments.any { it.name == clean }) return Result.failure(IllegalArgumentException("Department already exists."))
        departments.add(MutableDept(nextDeptId++, clean))
        return Result.success("Department added.")
    }

    fun deleteDepartment(id: Int): String {
        studentDepts.entries.removeAll { it.value == id }
        departments.removeAll { it.id == id }
        return "Department deleted."
    }

    fun saveStudentDepartments(mapping: Map<String, Int?>): String {
        mapping.forEach { (u, did) ->
            if (did != null && did > 0) studentDepts[u] = did else studentDepts.remove(u)
        }
        return "Departments saved."
    }
}
