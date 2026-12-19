package com.mya.attendance.data.repository

import com.mya.attendance.data.local.DemoRepository
import com.mya.attendance.data.local.SessionStore
import com.mya.attendance.data.model.*
import com.mya.attendance.data.remote.MyaApiService

class MyaRepository(
    val session: SessionStore,
    private val api: MyaApiService = MyaApiService(),
    private val demo: DemoRepository = DemoRepository()
) {
    private val baseUrl get() = session.serverUrl
    private val token get() = session.token
    val isDemo get() = session.demoMode

    suspend fun testConnection(url: String): Result<HealthResponse> = runCatching {
        api.get<HealthResponse>(url, "/api/health")
    }

    suspend fun login(username: String, password: String, role: String): Result<AuthResponse> {
        return if (isDemo) {
            demo.login(username, password, role).onSuccess {
                session.token = it.token
                session.currentUser = it.user
            }
        } else {
            runCatching {
                api.post<AuthResponse>(
                    baseUrl,
                    "/api/auth/login",
                    mapOf("username" to username.trim(), "password" to password, "role" to role)
                ).also {
                    session.token = it.token
                    session.currentUser = it.user
                }
            }
        }
    }

    suspend fun refreshMe(): Result<UserInfo> = runCatching {
        val current = session.currentUser ?: error("Not logged in")
        if (isDemo) current else api.get<MeResponse>(baseUrl, "/api/auth/me", token).user
    }

    suspend fun studentDashboard(monthKey: String? = null): Result<StudentDashboardResponse> = runCatching {
        val user = session.currentUser ?: error("Not logged in")
        if (isDemo) demo.studentDashboard(user, monthKey)
        else {
            val q = if (!monthKey.isNullOrBlank()) "?m=$monthKey" else ""
            api.get(baseUrl, "/api/student/dashboard$q", token)
        }
    }

    suspend fun staffReminder(): Result<StaffReminderResponse> = runCatching {
        if (isDemo) StaffReminderResponse(demo.reminderDue(), 9)
        else api.get(baseUrl, "/api/staff/reminder", token)
    }

    suspend fun staffAttendance(date: String): Result<StaffAttendanceResponse> = runCatching {
        if (isDemo) demo.staffAttendance(date)
        else api.get(baseUrl, "/api/staff/attendance?date=$date", token)
    }

    suspend fun saveAttendance(date: String, records: Map<String, String>): Result<String> = runCatching {
        if (isDemo) demo.saveAttendance(date, records)
        else api.post<MessageResponse>(
            baseUrl, "/api/staff/attendance", mapOf("date" to date, "records" to records), token
        ).message
    }

    suspend fun getReps(): Result<RepsResponse> = runCatching {
        if (isDemo) demo.getReps() else api.get(baseUrl, "/api/staff/reps", token)
    }

    suspend fun saveReps(reps: List<String>): Result<String> = runCatching {
        if (isDemo) demo.saveReps(reps)
        else api.post<MessageResponse>(baseUrl, "/api/staff/reps", mapOf("reps" to reps), token).message
    }

    suspend fun getDepartments(): Result<DepartmentsResponse> = runCatching {
        if (isDemo) demo.getDepartments() else api.get(baseUrl, "/api/departments", token)
    }

    suspend fun getDepartmentDetail(id: Int): Result<DeptGroup> = runCatching {
        if (isDemo) demo.getDepartmentDetail(id) else api.get(baseUrl, "/api/departments/$id", token)
    }

    suspend fun getAssignments(): Result<AssignmentsResponse> = runCatching {
        val user = session.currentUser ?: error("Not logged in")
        if (isDemo) demo.getAssignments(user) else api.get(baseUrl, "/api/assignments", token)
    }

    suspend fun addSubject(name: String): Result<String> =
        if (isDemo) demo.addSubject(name)
        else runCatching { api.post<MessageResponse>(baseUrl, "/api/subjects", mapOf("name" to name), token).message }

    suspend fun deleteSubject(id: Int): Result<String> = runCatching {
        if (isDemo) demo.deleteSubject(id)
        else api.delete<MessageResponse>(baseUrl, "/api/subjects/$id", token).message
    }

    suspend fun addAssignment(subjectId: Int, title: String, dueDate: String): Result<String> {
        val user = session.currentUser ?: return Result.failure(IllegalStateException("Not logged in"))
        return if (isDemo) demo.addAssignment(subjectId, title, dueDate, user.username)
        else runCatching {
            api.post<MessageResponse>(
                baseUrl, "/api/assignments",
                mapOf("subjectId" to subjectId, "title" to title, "dueDate" to dueDate),
                token
            ).message
        }
    }

    suspend fun deleteAssignment(id: Int): Result<String> = runCatching {
        if (isDemo) demo.deleteAssignment(id)
        else api.delete<MessageResponse>(baseUrl, "/api/assignments/$id", token).message
    }

    suspend fun getAssignmentReview(id: Int): Result<AssignmentReviewResponse> = runCatching {
        val user = session.currentUser ?: error("Not logged in")
        if (isDemo) demo.getAssignmentReview(user, id)
        else api.get(baseUrl, "/api/assignments/$id/review", token)
    }

    suspend fun saveSubmissions(id: Int, map: Map<String, Boolean>): Result<String> = runCatching {
        if (isDemo) demo.saveSubmissions(id, map)
        else api.post<MessageResponse>(
            baseUrl, "/api/assignments/$id/review", mapOf("submissions" to map), token
        ).message
    }

    suspend fun getTimetable(): Result<TimetableResponse> = runCatching {
        val user = session.currentUser ?: error("Not logged in")
        if (isDemo) demo.getTimetable(user) else api.get(baseUrl, "/api/timetable", token)
    }

    suspend fun saveTimetable(grid: Map<String, String>): Result<String> = runCatching {
        if (isDemo) demo.saveTimetable(grid)
        else api.post<MessageResponse>(baseUrl, "/api/timetable", mapOf("grid" to grid), token).message
    }

    suspend fun getLeaves(): Result<LeavesResponse> = runCatching {
        val user = session.currentUser ?: error("Not logged in")
        if (isDemo) demo.getLeaves(user) else api.get(baseUrl, "/api/leaves", token)
    }

    suspend fun applyLeave(fromDate: String, toDate: String, reason: String): Result<String> {
        val user = session.currentUser ?: return Result.failure(IllegalStateException("Not logged in"))
        return if (isDemo) demo.applyLeave(user, fromDate, toDate, reason)
        else runCatching {
            api.post<MessageResponse>(
                baseUrl, "/api/leaves",
                mapOf("fromDate" to fromDate, "toDate" to toDate, "reason" to reason),
                token
            ).message
        }
    }

    suspend fun decideLeave(id: Int, decision: String): Result<String> = runCatching {
        val user = session.currentUser ?: error("Not logged in")
        if (isDemo) demo.decideLeave(user, id, decision)
        else api.post<MessageResponse>(
            baseUrl, "/api/leaves/$id/decide", mapOf("decision" to decision), token
        ).message
    }

    suspend fun getProfile(): Result<ProfileResponse> = runCatching {
        val user = session.currentUser ?: error("Not logged in")
        if (isDemo) demo.getProfile(user) else api.get(baseUrl, "/api/profile", token)
    }

    suspend fun adminOverview(): Result<AdminOverviewResponse> = runCatching {
        if (isDemo) demo.adminOverview() else api.get(baseUrl, "/api/admin/overview", token)
    }

    suspend fun saveSemester(start: String, end: String): Result<String> =
        if (isDemo) demo.saveSemester(start, end)
        else runCatching {
            api.put<MessageResponse>(baseUrl, "/api/admin/semester", mapOf("start" to start, "end" to end), token).message
        }

    suspend fun addUser(role: String, username: String, name: String, password: String, deptId: Int?): Result<String> =
        if (isDemo) demo.addUser(role, username, name, password, deptId)
        else runCatching {
            val body = mutableMapOf<String, Any>("role" to role, "username" to username, "name" to name, "password" to password)
            if (deptId != null && deptId > 0) body["deptId"] = deptId
            api.post<MessageResponse>(baseUrl, "/api/admin/users", body, token).message
        }

    suspend fun updateUser(username: String, name: String, password: String): Result<String> =
        if (isDemo) demo.updateUser(username, name, password)
        else runCatching {
            api.put<MessageResponse>(
                baseUrl, "/api/admin/users/$username",
                mapOf("name" to name, "password" to password),
                token
            ).message
        }

    suspend fun deleteUser(username: String): Result<String> = runCatching {
        if (isDemo) demo.deleteUser(username)
        else api.delete<MessageResponse>(baseUrl, "/api/admin/users/$username", token).message
    }

    suspend fun getAdminProfile(username: String): Result<AdminProfileResponse> = runCatching {
        if (isDemo) demo.getAdminProfile(username)
        else api.get(baseUrl, "/api/admin/profiles/$username", token)
    }

    suspend fun saveAdminProfile(username: String, name: String, values: Map<String, String>): Result<String> = runCatching {
        if (isDemo) demo.saveAdminProfile(username, name, values)
        else api.put<MessageResponse>(
            baseUrl, "/api/admin/profiles/$username",
            mapOf("name" to name, "values" to values),
            token
        ).message
    }

    suspend fun addDepartment(name: String): Result<String> =
        if (isDemo) demo.addDepartment(name)
        else runCatching {
            api.post<MessageResponse>(baseUrl, "/api/admin/departments", mapOf("name" to name), token).message
        }

    suspend fun deleteDepartment(id: Int): Result<String> = runCatching {
        if (isDemo) demo.deleteDepartment(id)
        else api.delete<MessageResponse>(baseUrl, "/api/admin/departments/$id", token).message
    }

    suspend fun saveStudentDepartments(mapping: Map<String, Int?>): Result<String> = runCatching {
        if (isDemo) demo.saveStudentDepartments(mapping)
        else api.put<MessageResponse>(
            baseUrl, "/api/admin/student-departments", mapOf("mapping" to mapping), token
        ).message
    }
}
