package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.PlusDialog
import com.example.ui.components.UnifeyBottomBar
import com.example.ui.components.UnifeyTopBar
import com.example.ui.screens.AcademicScreen
import com.example.ui.screens.AiCvReviewScreen
import com.example.ui.screens.AlumniCareerScreen
import com.example.ui.screens.CampusClubsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ScholarshipsScreen
import com.example.ui.theme.UnifeyTheme
import com.example.ui.viewmodel.UnifeyTab
import com.example.ui.viewmodel.UnifeyViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UnifeyTheme {
                UnifeyApp()
            }
        }
    }
}

@Composable
fun UnifeyApp(
    viewModel: UnifeyViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val courses by viewModel.courses.collectAsStateWithLifecycle()
    val scholarships by viewModel.scholarships.collectAsStateWithLifecycle()
    val studentCv by viewModel.studentCv.collectAsStateWithLifecycle()
    val clubs by viewModel.clubs.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val alumni by viewModel.alumni.collectAsStateWithLifecycle()
    val posts by viewModel.communityPosts.collectAsStateWithLifecycle()
    val exams by viewModel.exams.collectAsStateWithLifecycle()
    val announcements by viewModel.announcements.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    // Back handler: return to Home tab if on a sub-tab
    BackHandler(enabled = uiState.currentTab != UnifeyTab.HOME) {
        viewModel.selectTab(UnifeyTab.HOME)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            UnifeyTopBar(
                currentTab = uiState.currentTab,
                isPlusActive = studentCv.isPlusUnlocked,
                onPlusClick = { viewModel.togglePlusDialog(true) }
            )
        },
        bottomBar = {
            UnifeyBottomBar(
                currentTab = uiState.currentTab,
                onTabSelected = { viewModel.selectTab(it) }
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = uiState.currentTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "unifey_tab_transition"
            ) { targetTab ->
                when (targetTab) {
                    UnifeyTab.HOME -> {
                        val todayCourses = courses.filter { it.dayOfWeek == 1 } // Monday by default
                        val urgentBurs = scholarships.filter { it.daysLeft <= 16 }
                        HomeScreen(
                            studentCv = studentCv,
                            todayCourses = todayCourses,
                            urgentScholarships = urgentBurs,
                            featuredEvents = events,
                            announcements = announcements,
                            onNavigate = { viewModel.selectTab(it) }
                        )
                    }

                    UnifeyTab.ACADEMIC -> {
                        AcademicScreen(
                            courses = courses,
                            exams = exams,
                            selectedDay = uiState.selectedDayOfWeek,
                            onSelectDay = { viewModel.selectDay(it) },
                            showAddDialog = uiState.showAddCourseDialog,
                            onToggleAddDialog = { viewModel.toggleAddCourseDialog(it) },
                            onAddCourse = { code, name, teacher, day, start, end, room, credits ->
                                viewModel.addNewCourse(code, name, teacher, day, start, end, room, credits)
                            },
                            onDeleteCourse = { viewModel.deleteCourse(it) }
                        )
                    }

                    UnifeyTab.SCHOLARSHIPS -> {
                        ScholarshipsScreen(
                            scholarships = scholarships,
                            searchQuery = uiState.scholarshipSearchQuery,
                            onSearchChange = { viewModel.setScholarshipSearch(it) },
                            selectedCategory = uiState.scholarshipFilter,
                            onCategoryChange = { viewModel.setScholarshipFilter(it) },
                            onToggleSave = { viewModel.toggleScholarshipSaved(it) },
                            onToggleApplied = { viewModel.toggleScholarshipApplied(it) }
                        )
                    }

                    UnifeyTab.CAMPUS_CLUBS -> {
                        CampusClubsScreen(
                            clubs = clubs,
                            events = events,
                            posts = posts,
                            onToggleClub = { viewModel.toggleClubMembership(it) },
                            onToggleEvent = { viewModel.toggleEventRegistration(it) },
                            onUpvotePost = { viewModel.upvotePost(it) },
                            showNewPostDialog = uiState.showNewPostDialog,
                            onToggleNewPostDialog = { viewModel.toggleNewPostDialog(it) },
                            onCreatePost = { title, content, tag ->
                                viewModel.createCommunityPost(title, content, tag)
                            }
                        )
                    }

                    UnifeyTab.ALUMNI_CAREER -> {
                        AlumniCareerScreen(
                            alumniList = alumni
                        )
                    }

                    UnifeyTab.AI_CV_LAB -> {
                        AiCvReviewScreen(
                            studentCv = studentCv,
                            isAiAnalyzing = uiState.isAiAnalyzing,
                            isChatLoading = uiState.isChatLoading,
                            chatMessages = uiState.chatMessages,
                            onRunReview = { isRevamp ->
                                viewModel.runAiCvReview(isRevamp)
                            },
                            onSaveProfile = { name, uni, dept, year, gpa, targetRole, skills, exp, projects, summary ->
                                viewModel.updateCvProfile(name, uni, dept, year, gpa, targetRole, skills, exp, projects, summary)
                            },
                            onSendMessage = { text ->
                                viewModel.sendAdvisorMessage(text)
                            },
                            onOpenPlusDialog = { viewModel.togglePlusDialog(true) }
                        )
                    }
                }
            }
        }
    }

    if (uiState.showPlusDialog) {
        PlusDialog(
            onDismiss = { viewModel.togglePlusDialog(false) },
            onActivate = { viewModel.activatePlusSimulation() }
        )
    }
}
