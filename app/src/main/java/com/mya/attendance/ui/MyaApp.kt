package com.mya.attendance.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mya.attendance.R
import com.mya.attendance.ui.components.ReminderBanner
import com.mya.attendance.ui.screens.*
import com.mya.attendance.ui.theme.MyaColors
import com.mya.attendance.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

private data class NavItem(val route: String, val label: String, val icon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyaApp(vm: MainViewModel = viewModel()) {
    val user by vm.currentUser.collectAsStateWithLifecycle()
    val demoMode by vm.demoMode.collectAsStateWithLifecycle()
    val serverUrl by vm.serverUrl.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    val reminderDue by vm.reminderDue.collectAsStateWithLifecycle()

    val studentDash by vm.studentDash.collectAsStateWithLifecycle()
    val staffAttendance by vm.staffAttendance.collectAsStateWithLifecycle()
    val reps by vm.reps.collectAsStateWithLifecycle()
    val departments by vm.departments.collectAsStateWithLifecycle()
    val deptDetail by vm.deptDetail.collectAsStateWithLifecycle()
    val assignments by vm.assignments.collectAsStateWithLifecycle()
    val review by vm.review.collectAsStateWithLifecycle()
    val timetable by vm.timetable.collectAsStateWithLifecycle()
    val leaves by vm.leaves.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val adminOverview by vm.adminOverview.collectAsStateWithLifecycle()
    val adminProfile by vm.adminProfile.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()

    LaunchedEffect(message) {
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message!!)
            vm.clearMessage()
        }
    }

    if (user == null) {
        Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                LoginScreen(
                    demoMode = demoMode,
                    serverUrl = serverUrl,
                    busy = busy,
                    error = error,
                    onSaveConnection = { d, u -> vm.setConnection(d, u) },
                    onTestServer = { vm.testServer(it) },
                    onLogin = { u, p, r -> vm.login(u, p, r) { } }
                )
            }
        }
        return
    }

    val activeUser = user!!
    val homeRoute = when (activeUser.role) {
        "student" -> "student"
        "staff" -> "staff"
        else -> "admin"
    }

    val menuItems = remember(activeUser.role) {
        when (activeUser.role) {
            "student" -> listOf(
                NavItem("student", "Dashboard", Icons.Default.Dashboard),
                NavItem("profile", "Profile", Icons.Default.Person),
                NavItem("assignments", "Assignments", Icons.AutoMirrored.Filled.Assignment),
                NavItem("timetable", "Timetable", Icons.Default.Schedule),
                NavItem("leave", "Leave", Icons.Default.EventBusy)
            )
            "staff" -> listOf(
                NavItem("staff", "Attendance", Icons.Default.FactCheck),
                NavItem("profile", "Profile", Icons.Default.Person),
                NavItem("assignments", "Assignments", Icons.AutoMirrored.Filled.Assignment),
                NavItem("timetable", "Timetable", Icons.Default.Schedule),
                NavItem("departments", "Departments", Icons.Default.Groups),
                NavItem("reps", "Representatives", Icons.Default.Badge),
                NavItem("leave", "Leave", Icons.Default.EventBusy)
            )
            else -> listOf(
                NavItem("admin", "Admin Dashboard", Icons.Default.AdminPanelSettings),
                NavItem("assignments", "Assignments", Icons.AutoMirrored.Filled.Assignment),
                NavItem("timetable", "Timetable", Icons.Default.Schedule),
                NavItem("leave", "Leave", Icons.Default.EventBusy)
            )
        }
    }

    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: homeRoute

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = MyaColors.Salt) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.logo_icon),
                            contentDescription = "MYA Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(11.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Make Your Attendance", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MyaColors.Pepper)
                            Text(
                                "${activeUser.name} (${activeUser.role.replaceFirstChar { it.uppercase() }})",
                                fontSize = 12.sp,
                                color = MyaColors.Gray600
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = MyaColors.Gray100)
                    Spacer(Modifier.height(8.dp))
                }
                menuItems.forEach { item ->
                    NavigationDrawerItem(
                        label = { Text(item.label, fontWeight = FontWeight.Medium) },
                        icon = { Icon(item.icon, contentDescription = null) },
                        selected = currentRoute == item.route,
                        onClick = {
                            scope.launch { drawerState.close() }
                            navController.navigate(item.route) {
                                launchSingleTop = true
                                popUpTo(homeRoute) { saveState = true }
                                restoreState = true
                            }
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = MyaColors.Pepper,
                            selectedIconColor = MyaColors.Salt,
                            selectedTextColor = MyaColors.Salt
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                NavigationDrawerItem(
                    label = { Text("Logout", fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        vm.logout()
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        unselectedContainerColor = MyaColors.Red,
                        unselectedIconColor = Color.White,
                        unselectedTextColor = Color.White
                    ),
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    ) {
        Scaffold(
            containerColor = MyaColors.Bg,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MyaColors.Salt,
                        titleContentColor = MyaColors.Pepper
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(R.drawable.logo_icon),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                if (demoMode) "MYA (Demo)" else "MYA Attendance",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MyaColors.Bg)
            ) {
                if (activeUser.role == "staff" && reminderDue) {
                    Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
                        ReminderBanner {
                            navController.navigate("staff") { launchSingleTop = true }
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = homeRoute,
                    modifier = Modifier.weight(1f)
                ) {
                    composable("student") {
                        StudentDashboardScreen(
                            data = studentDash,
                            busy = busy,
                            error = error,
                            onLoad = { vm.loadStudentDashboard(it) }
                        )
                    }
                    composable("staff") {
                        StaffDashboardScreen(
                            data = staffAttendance,
                            defaultDate = vm.todayIso(),
                            busy = busy,
                            error = error,
                            onLoadDate = { vm.loadStaffAttendance(it) },
                            onSave = { d, m -> vm.saveAttendance(d, m) }
                        )
                    }
                    composable("reps") {
                        RepsScreen(
                            data = reps,
                            busy = busy,
                            error = error,
                            onLoad = { vm.loadReps() },
                            onSave = { vm.saveReps(it) }
                        )
                    }
                    composable("departments") {
                        DepartmentsScreen(
                            data = departments,
                            error = error,
                            onLoad = { vm.loadDepartments() },
                            onOpenDept = { navController.navigate("department/$it") }
                        )
                    }
                    composable(
                        route = "department/{did}",
                        arguments = listOf(navArgument("did") { type = NavType.IntType })
                    ) { entry ->
                        val did = entry.arguments?.getInt("did") ?: 0
                        DepartmentDetailScreen(
                            deptId = did,
                            detail = deptDetail,
                            error = error,
                            onLoad = { vm.loadDepartmentDetail(it) },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("assignments") {
                        AssignmentsScreen(
                            user = activeUser,
                            data = assignments,
                            defaultDate = vm.todayIso(),
                            busy = busy,
                            error = error,
                            onLoad = { vm.loadAssignments() },
                            onAddSubject = { vm.addSubject(it) },
                            onDeleteSubject = { vm.deleteSubject(it) },
                            onAddAssignment = { sid, t, d -> vm.addAssignment(sid, t, d) },
                            onDeleteAssignment = { vm.deleteAssignment(it) },
                            onOpenReview = { navController.navigate("review/$it") }
                        )
                    }
                    composable(
                        route = "review/{aid}",
                        arguments = listOf(navArgument("aid") { type = NavType.IntType })
                    ) { entry ->
                        val aid = entry.arguments?.getInt("aid") ?: 0
                        AssignmentReviewScreen(
                            assignmentId = aid,
                            data = review,
                            busy = busy,
                            error = error,
                            onLoad = { vm.loadAssignmentReview(it) },
                            onSave = { id, m -> vm.saveSubmissions(id, m) },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("timetable") {
                        TimetableScreen(
                            data = timetable,
                            busy = busy,
                            error = error,
                            onLoad = { vm.loadTimetable() },
                            onSave = { vm.saveTimetable(it) }
                        )
                    }
                    composable("leave") {
                        LeaveScreen(
                            user = activeUser,
                            data = leaves,
                            defaultDate = vm.todayIso(),
                            busy = busy,
                            error = error,
                            onLoad = { vm.loadLeaves() },
                            onApply = { f, t, r -> vm.applyLeave(f, t, r) },
                            onDecide = { id, dec -> vm.decideLeave(id, dec) }
                        )
                    }
                    composable("profile") {
                        ProfileScreen(
                            data = profile,
                            error = error,
                            onLoad = { vm.loadProfile() }
                        )
                    }
                    composable("admin") {
                        AdminScreen(
                            data = adminOverview,
                            busy = busy,
                            error = error,
                            onLoad = { vm.loadAdminOverview() },
                            onSaveSemester = { s, e -> vm.saveSemester(s, e) },
                            onAddUser = { r, u, n, p, d -> vm.addUser(r, u, n, p, d) },
                            onUpdateUser = { u, n, p -> vm.updateUser(u, n, p) },
                            onDeleteUser = { vm.deleteUser(it) },
                            onEditProfile = { navController.navigate("admin_profile/$it") },
                            onAddDepartment = { vm.addDepartment(it) },
                            onDeleteDepartment = { vm.deleteDepartment(it) },
                            onOpenDepartment = { navController.navigate("department/$it") },
                            onSaveStudentDepts = { vm.saveStudentDepartments(it) }
                        )
                    }
                    composable(
                        route = "admin_profile/{username}",
                        arguments = listOf(navArgument("username") { type = NavType.StringType })
                    ) { entry ->
                        val uname = entry.arguments?.getString("username").orEmpty()
                        AdminProfileEditScreen(
                            username = uname,
                            data = adminProfile,
                            busy = busy,
                            error = error,
                            onLoad = { vm.loadAdminProfile(it) },
                            onSave = { u, n, vals ->
                                vm.saveAdminProfile(u, n, vals) { navController.popBackStack() }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
