package com.mya.attendance.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mya.attendance.data.local.SessionStore
import com.mya.attendance.data.model.*
import com.mya.attendance.data.remote.ApiException
import com.mya.attendance.data.repository.MyaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val store = SessionStore(application)
    val repo = MyaRepository(store)

    private val istTz = TimeZone.getTimeZone("Asia/Kolkata")
    private val isoFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = istTz }

    private val _currentUser = MutableStateFlow(store.currentUser)
    val currentUser: StateFlow<UserInfo?> = _currentUser.asStateFlow()

    private val _demoMode = MutableStateFlow(store.demoMode)
    val demoMode: StateFlow<Boolean> = _demoMode.asStateFlow()

    private val _serverUrl = MutableStateFlow(store.serverUrl)
    val serverUrl: StateFlow<String> = _serverUrl.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _reminderDue = MutableStateFlow(false)
    val reminderDue: StateFlow<Boolean> = _reminderDue.asStateFlow()

    private val _studentDash = MutableStateFlow<StudentDashboardResponse?>(null)
    val studentDash: StateFlow<StudentDashboardResponse?> = _studentDash.asStateFlow()

    private val _staffAttendance = MutableStateFlow<StaffAttendanceResponse?>(null)
    val staffAttendance: StateFlow<StaffAttendanceResponse?> = _staffAttendance.asStateFlow()

    private val _reps = MutableStateFlow<RepsResponse?>(null)
    val reps: StateFlow<RepsResponse?> = _reps.asStateFlow()

    private val _departments = MutableStateFlow<DepartmentsResponse?>(null)
    val departments: StateFlow<DepartmentsResponse?> = _departments.asStateFlow()

    private val _deptDetail = MutableStateFlow<DeptGroup?>(null)
    val deptDetail: StateFlow<DeptGroup?> = _deptDetail.asStateFlow()

    private val _assignments = MutableStateFlow<AssignmentsResponse?>(null)
    val assignments: StateFlow<AssignmentsResponse?> = _assignments.asStateFlow()

    private val _review = MutableStateFlow<AssignmentReviewResponse?>(null)
    val review: StateFlow<AssignmentReviewResponse?> = _review.asStateFlow()

    private val _timetable = MutableStateFlow<TimetableResponse?>(null)
    val timetable: StateFlow<TimetableResponse?> = _timetable.asStateFlow()

    private val _leaves = MutableStateFlow<LeavesResponse?>(null)
    val leaves: StateFlow<LeavesResponse?> = _leaves.asStateFlow()

    private val _profile = MutableStateFlow<ProfileResponse?>(null)
    val profile: StateFlow<ProfileResponse?> = _profile.asStateFlow()

    private val _adminOverview = MutableStateFlow<AdminOverviewResponse?>(null)
    val adminOverview: StateFlow<AdminOverviewResponse?> = _adminOverview.asStateFlow()

    private val _adminProfile = MutableStateFlow<AdminProfileResponse?>(null)
    val adminProfile: StateFlow<AdminProfileResponse?> = _adminProfile.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun todayIso(): String = isoFmt.format(Calendar.getInstance(istTz).time)

    fun clearMessage() { _message.value = null }
    fun clearError() { _error.value = null }

    fun setConnection(demo: Boolean, url: String) {
        store.demoMode = demo
        store.serverUrl = url
        _demoMode.value = demo
        _serverUrl.value = store.serverUrl
    }

    fun testServer(url: String) = launchCall {
        val res = repo.testConnection(url).getOrThrow()
        _message.value = "Connected: ${res.app} v${res.version}"
    }

    fun login(username: String, password: String, role: String, onSuccess: (UserInfo) -> Unit) = launchCall {
        val res = repo.login(username, password, role).getOrThrow()
        _currentUser.value = res.user
        _error.value = null
        if (res.user.role == "staff") checkReminder()
        onSuccess(res.user)
    }

    fun logout() {
        store.clearSession()
        _currentUser.value = null
        _studentDash.value = null
        _staffAttendance.value = null
        _adminOverview.value = null
        _assignments.value = null
        _timetable.value = null
        _leaves.value = null
        _profile.value = null
        _reminderDue.value = false
    }

    fun checkReminder() {
        if (_currentUser.value?.role != "staff") return
        viewModelScope.launch {
            repo.staffReminder().onSuccess { _reminderDue.value = it.due }
        }
    }

    fun loadStudentDashboard(monthKey: String? = null) = launchCall {
        _studentDash.value = repo.studentDashboard(monthKey).getOrThrow()
    }

    fun loadStaffAttendance(date: String = todayIso()) = launchCall {
        val res = repo.staffAttendance(date).getOrThrow()
        _staffAttendance.value = res
        _reminderDue.value = res.reminderDue
    }

    fun saveAttendance(date: String, records: Map<String, String>) = launchCall {
        _message.value = repo.saveAttendance(date, records).getOrThrow()
        loadStaffAttendance(date)
    }

    fun loadReps() = launchCall {
        _reps.value = repo.getReps().getOrThrow()
    }

    fun saveReps(chosen: List<String>) = launchCall {
        _message.value = repo.saveReps(chosen).getOrThrow()
        _reps.value = repo.getReps().getOrThrow()
    }

    fun loadDepartments() = launchCall {
        _departments.value = repo.getDepartments().getOrThrow()
    }

    fun loadDepartmentDetail(id: Int) = launchCall {
        _deptDetail.value = repo.getDepartmentDetail(id).getOrThrow()
    }

    fun loadAssignments() = launchCall {
        _assignments.value = repo.getAssignments().getOrThrow()
    }

    fun addSubject(name: String) = launchCall {
        _message.value = repo.addSubject(name).getOrThrow()
        _assignments.value = repo.getAssignments().getOrThrow()
    }

    fun deleteSubject(id: Int) = launchCall {
        _message.value = repo.deleteSubject(id).getOrThrow()
        _assignments.value = repo.getAssignments().getOrThrow()
    }

    fun addAssignment(subjectId: Int, title: String, dueDate: String) = launchCall {
        _message.value = repo.addAssignment(subjectId, title, dueDate).getOrThrow()
        _assignments.value = repo.getAssignments().getOrThrow()
    }

    fun deleteAssignment(id: Int) = launchCall {
        _message.value = repo.deleteAssignment(id).getOrThrow()
        _assignments.value = repo.getAssignments().getOrThrow()
    }

    fun loadAssignmentReview(id: Int) = launchCall {
        _review.value = repo.getAssignmentReview(id).getOrThrow()
    }

    fun saveSubmissions(id: Int, map: Map<String, Boolean>) = launchCall {
        _message.value = repo.saveSubmissions(id, map).getOrThrow()
        _review.value = repo.getAssignmentReview(id).getOrThrow()
    }

    fun loadTimetable() = launchCall {
        _timetable.value = repo.getTimetable().getOrThrow()
    }

    fun saveTimetable(grid: Map<String, String>) = launchCall {
        _message.value = repo.saveTimetable(grid).getOrThrow()
        _timetable.value = repo.getTimetable().getOrThrow()
    }

    fun loadLeaves() = launchCall {
        _leaves.value = repo.getLeaves().getOrThrow()
    }

    fun applyLeave(from: String, to: String, reason: String) = launchCall {
        _message.value = repo.applyLeave(from, to, reason).getOrThrow()
        _leaves.value = repo.getLeaves().getOrThrow()
    }

    fun decideLeave(id: Int, decision: String) = launchCall {
        _message.value = repo.decideLeave(id, decision).getOrThrow()
        _leaves.value = repo.getLeaves().getOrThrow()
    }

    fun loadProfile() = launchCall {
        _profile.value = repo.getProfile().getOrThrow()
    }

    fun loadAdminOverview() = launchCall {
        _adminOverview.value = repo.adminOverview().getOrThrow()
    }

    fun saveSemester(start: String, end: String) = launchCall {
        _message.value = repo.saveSemester(start, end).getOrThrow()
        _adminOverview.value = repo.adminOverview().getOrThrow()
    }

    fun addUser(role: String, username: String, name: String, password: String, deptId: Int?) = launchCall {
        _message.value = repo.addUser(role, username, name, password, deptId).getOrThrow()
        _adminOverview.value = repo.adminOverview().getOrThrow()
    }

    fun updateUser(username: String, name: String, password: String) = launchCall {
        _message.value = repo.updateUser(username, name, password).getOrThrow()
        _adminOverview.value = repo.adminOverview().getOrThrow()
    }

    fun deleteUser(username: String) = launchCall {
        _message.value = repo.deleteUser(username).getOrThrow()
        _adminOverview.value = repo.adminOverview().getOrThrow()
    }

    fun loadAdminProfile(username: String) = launchCall {
        _adminProfile.value = repo.getAdminProfile(username).getOrThrow()
    }

    fun saveAdminProfile(username: String, name: String, values: Map<String, String>, onDone: () -> Unit) = launchCall {
        _message.value = repo.saveAdminProfile(username, name, values).getOrThrow()
        onDone()
    }

    fun addDepartment(name: String) = launchCall {
        _message.value = repo.addDepartment(name).getOrThrow()
        _adminOverview.value = repo.adminOverview().getOrThrow()
    }

    fun deleteDepartment(id: Int) = launchCall {
        _message.value = repo.deleteDepartment(id).getOrThrow()
        _adminOverview.value = repo.adminOverview().getOrThrow()
    }

    fun saveStudentDepartments(mapping: Map<String, Int?>) = launchCall {
        _message.value = repo.saveStudentDepartments(mapping).getOrThrow()
        _adminOverview.value = repo.adminOverview().getOrThrow()
    }

    private fun launchCall(block: suspend () -> Unit) {
        viewModelScope.launch {
            _busy.value = true
            _error.value = null
            try {
                block()
            } catch (e: ApiException) {
                if (e.code == 401 && _currentUser.value != null) {
                    logout()
                    _error.value = "Session expired. Please sign in again."
                } else {
                    _error.value = e.message
                    _message.value = e.message
                }
            } catch (e: Exception) {
                val msg = e.message ?: "Unexpected error occurred."
                _error.value = msg
                _message.value = msg
            } finally {
                _busy.value = false
            }
        }
    }
}
