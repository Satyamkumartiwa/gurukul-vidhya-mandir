package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.BottomTab
import com.example.data.SchoolScreen
import com.example.ui.SchoolUiState
import com.example.ui.SchoolViewModel
import com.example.ui.screens.AdminAuthScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdmissionScreen
import com.example.ui.screens.ContactUsScreen
import com.example.ui.screens.FeeDetailsScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NoticeDetailDialog
import com.example.ui.screens.NoticesScreen
import com.example.ui.screens.OnlineServicesHubScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.SchoolHubScreen
import com.example.ui.screens.TeacherAttendanceScreen
import com.example.ui.screens.TimeTableScreen
import com.example.ui.theme.GurukulCrimson
import com.example.ui.theme.GurukulNavy
import com.example.ui.theme.GurukulVidyaMandirTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GurukulVidyaMandirTheme {
                GurukulApp()
            }
        }
    }
}

private fun BottomTab.icon(selected: Boolean): ImageVector = when (this) {
    BottomTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    BottomTab.SCHOOL -> if (selected) Icons.Rounded.School else Icons.Outlined.School
    BottomTab.NOTICES -> if (selected) Icons.Rounded.Campaign else Icons.Outlined.Campaign
    BottomTab.GALLERY -> if (selected) Icons.Rounded.PhotoLibrary else Icons.Outlined.PhotoLibrary
    BottomTab.ADMISSION -> if (selected) Icons.Rounded.Assignment else Icons.Outlined.Assignment
}

@Composable
fun GurukulApp(
    viewModel: SchoolViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val message = state.snackbarMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbar()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 840.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp,
                    ) {
                        BottomTab.entries.forEach { tab ->
                            val selected = state.activeBottomTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectBottomTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon(selected),
                                        contentDescription = tab.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.White,
                                    selectedTextColor = GurukulCrimson,
                                    indicatorColor = GurukulCrimson,
                                    unselectedIconColor = GurukulNavy.copy(alpha = 0.72f),
                                    unselectedTextColor = GurukulNavy.copy(alpha = 0.72f),
                                ),
                                modifier = Modifier.testTag("bottom_nav_${tab.routeKey}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        BottomTab.entries.forEach { tab ->
                            val selected = state.activeBottomTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectBottomTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon(selected),
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = Color.White,
                                    selectedTextColor = GurukulCrimson,
                                    indicatorColor = GurukulCrimson,
                                    unselectedIconColor = GurukulNavy.copy(alpha = 0.72f),
                                    unselectedTextColor = GurukulNavy.copy(alpha = 0.72f),
                                ),
                                modifier = Modifier.testTag("rail_nav_${tab.routeKey}"),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    ScreenHost(state = state, viewModel = viewModel)
                }
            }
        }
    }

    // Notice detail dialog when tapped directly from HomeScreen
    if (state.currentScreen is SchoolScreen.Home && state.activeNotice != null) {
        NoticeDetailDialog(
            notice = state.activeNotice!!,
            onDismiss = { viewModel.openNotice(null) },
            onActionClick = { screen ->
                viewModel.openNotice(null)
                viewModel.navigateTo(screen)
            },
        )
    }
}

@Composable
private fun ScreenHost(
    state: SchoolUiState,
    viewModel: SchoolViewModel,
) {
    AnimatedContent(
        targetState = state.currentScreen,
        transitionSpec = {
            fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(160))
        },
        label = "gurukul_screen_transition",
    ) { screen ->
        when (screen) {
            is SchoolScreen.Home -> HomeScreen(
                settings = state.settings,
                notices = state.notices,
                isAdminLoggedIn = state.isAdminLoggedIn,
                onNavigate = viewModel::navigateTo,
                onOpenNotice = viewModel::openNotice,
                onMessage = viewModel::showMessage,
            )

            is SchoolScreen.SchoolHub -> SchoolHubScreen(
                initialTab = screen.initialTab,
                onBack = { viewModel.navigateBack() },
            )

            is SchoolScreen.Notices -> NoticesScreen(
                notices = state.notices,
                selectedCategory = state.selectedNoticeCategory,
                searchQuery = state.noticeQuery,
                activeNotice = state.activeNotice,
                onCategoryChange = viewModel::setNoticeCategory,
                onQueryChange = viewModel::setNoticeQuery,
                onOpenNotice = viewModel::openNotice,
                onNavigate = viewModel::navigateTo,
                onBack = { viewModel.navigateBack() },
            )

            is SchoolScreen.Gallery -> GalleryScreen(
                selectedCategory = state.selectedGalleryCategory,
                activeItem = state.activeGalleryItem,
                onCategoryChange = viewModel::setGalleryCategory,
                onOpenItem = viewModel::openGalleryItem,
                onBack = { viewModel.navigateBack() },
            )

            is SchoolScreen.Admission -> AdmissionScreen(
                submissions = state.admissionSubmissions,
                latestReceipt = state.latestAdmissionReceipt,
                onSubmitAdmission = viewModel::submitAdmission,
                onDismissReceipt = viewModel::dismissAdmissionReceipt,
                onOpenFeeDetails = { viewModel.navigateTo(SchoolScreen.FeeDetails) },
                onBack = { viewModel.navigateBack() },
            )

            is SchoolScreen.FeeDetails -> FeeDetailsScreen(
                feeStructure = state.feeStructure,
                selectedFeeClassId = state.selectedFeeClassId,
                includeTransport = state.includeTransportFee,
                onSelectClass = viewModel::selectFeeClass,
                onToggleTransport = viewModel::toggleIncludeTransport,
                onApplyAdmission = { viewModel.navigateTo(SchoolScreen.Admission) },
                onBack = { viewModel.navigateBack() },
            )

            is SchoolScreen.TimeTable -> TimeTableScreen(
                selectedClass = state.selectedTimeTableClass,
                selectedDay = state.selectedTimeTableDay,
                onSelectClass = viewModel::selectTimeTableClass,
                onSelectDay = viewModel::selectTimeTableDay,
                onBack = { viewModel.navigateBack() },
            )

            is SchoolScreen.Results -> ResultsScreen(
                rollInput = state.resultSearchRoll,
                result = state.foundResult,
                searched = state.resultSearched,
                onRollChange = viewModel::updateResultRollInput,
                onSearch = viewModel::searchSampleResult,
                onBack = { viewModel.navigateBack() },
            )

            is SchoolScreen.OnlineServices -> OnlineServicesHubScreen(
                isAdminLoggedIn = state.isAdminLoggedIn,
                onNavigate = viewModel::navigateTo,
                onBack = { viewModel.navigateBack() },
            )

            is SchoolScreen.TeacherAttendance -> TeacherAttendanceScreen(
                submissions = state.attendanceSubmissions,
                onSubmitAttendance = viewModel::submitTeacherAttendance,
                onBack = { viewModel.navigateBack() },
            )

            is SchoolScreen.ContactUs -> ContactUsScreen(
                settings = state.settings,
                inquiries = state.contactInquiries,
                onSubmitInquiry = viewModel::submitContactInquiry,
                onMessage = viewModel::showMessage,
                onBack = { viewModel.navigateBack() },
            )

            is SchoolScreen.AdminLogin -> AdminAuthScreen(
                isConfigured = state.isAdminConfigured,
                errorMessage = state.adminAuthError,
                onSetupAdmin = viewModel::setupAdminAccount,
                onLoginAdmin = viewModel::loginAdmin,
                onClearError = viewModel::clearAdminAuthError,
                onBack = { viewModel.navigateBack() },
            )

            is SchoolScreen.AdminDashboard -> AdminDashboardScreen(
                state = state,
                onSelectSection = viewModel::selectAdminSection,
                onLogout = viewModel::logoutAdmin,
                onBack = { viewModel.navigateBack() },
                onSaveSettings = viewModel::adminSaveSchoolSettings,
                onUpsertNotice = viewModel::adminUpsertNotice,
                onToggleNoticeNew = viewModel::adminToggleNoticeNew,
                onDeleteNotice = viewModel::adminDeleteNotice,
                onUpdateAdmissionStatus = viewModel::adminUpdateAdmissionStatus,
                onDeleteAdmission = viewModel::adminDeleteAdmission,
                onUpdateFeeRow = viewModel::adminUpdateFeeRow,
                onToggleAttendanceVerified = viewModel::adminToggleAttendanceVerified,
                onDeleteAttendance = viewModel::adminDeleteAttendance,
                onAddResult = viewModel::adminAddResult,
                onDeleteResult = viewModel::adminDeleteResult,
                onToggleInquiryResolved = viewModel::adminToggleInquiryResolved,
                onDeleteInquiry = viewModel::adminDeleteInquiry,
                onUpdateAdminProfile = viewModel::adminUpdateProfile,
                onChangePassword = viewModel::adminChangePassword,
                onMessage = viewModel::showMessage,
            )
        }
    }
}
