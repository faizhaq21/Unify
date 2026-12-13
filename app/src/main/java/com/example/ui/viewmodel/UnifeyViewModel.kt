package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AcademicAnnouncement
import com.example.data.model.AlumniProfile
import com.example.data.model.CampusClub
import com.example.data.model.CampusEvent
import com.example.data.model.CommunityPost
import com.example.data.model.CourseEntity
import com.example.data.model.Exam
import com.example.data.model.ScholarshipEntity
import com.example.data.model.StudentCvEntity
import com.example.data.repository.UnifeyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class UnifeyTab(val label: String) {
    HOME("Kampüs"),
    ACADEMIC("Akademik"),
    SCHOLARSHIPS("Burslar"),
    CAMPUS_CLUBS("Kulüpler"),
    ALUMNI_CAREER("Mezunlar"),
    AI_CV_LAB("Yapay Zeka CV")
}

data class ChatMessage(
    val sender: String, // "user" or "ai"
    val text: String,
    val timestamp: String = "Şimdi"
)

data class UnifeyUiState(
    val currentTab: UnifeyTab = UnifeyTab.HOME,
    val selectedDayOfWeek: Int = 1, // 1..5
    val scholarshipFilter: String = "Tümü",
    val scholarshipSearchQuery: String = "",
    val showAddCourseDialog: Boolean = false,
    val showPlusDialog: Boolean = false,
    val showNewPostDialog: Boolean = false,
    val isAiAnalyzing: Boolean = false,
    val isChatLoading: Boolean = false,
    val chatMessages: List<ChatMessage> = listOf(
        ChatMessage("ai", "Merhaba! Ben Unify Yapay Zeka Kariyer Asistanın. Staj, çift anadal, burs başvurusu veya CV hazırlığı hakkında aklına takılan her şeyi sorabilirsin!")
    ),
    val snackbarMessage: String? = null
)

class UnifeyViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = UnifeyRepository(application)

    private val _uiState = MutableStateFlow(UnifeyUiState())
    val uiState: StateFlow<UnifeyUiState> = _uiState.asStateFlow()

    val courses: StateFlow<List<CourseEntity>> = repository.courses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val scholarships: StateFlow<List<ScholarshipEntity>> = repository.scholarships
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val studentCv: StateFlow<StudentCvEntity> = repository.studentCv
        .combine(_uiState) { cv, _ -> cv ?: StudentCvEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StudentCvEntity())

    val clubs: StateFlow<List<CampusClub>> = repository.clubs
    val events: StateFlow<List<CampusEvent>> = repository.events
    val alumni: StateFlow<List<AlumniProfile>> = repository.alumni
    val communityPosts: StateFlow<List<CommunityPost>> = repository.communityPosts
    val exams: StateFlow<List<Exam>> = repository.exams
    val announcements: StateFlow<List<AcademicAnnouncement>> = repository.announcements

    fun selectTab(tab: UnifeyTab) {
        _uiState.value = _uiState.value.copy(currentTab = tab)
    }

    fun selectDay(day: Int) {
        _uiState.value = _uiState.value.copy(selectedDayOfWeek = day)
    }

    fun setScholarshipFilter(filter: String) {
        _uiState.value = _uiState.value.copy(scholarshipFilter = filter)
    }

    fun setScholarshipSearch(query: String) {
        _uiState.value = _uiState.value.copy(scholarshipSearchQuery = query)
    }

    fun toggleAddCourseDialog(show: Boolean) {
        _uiState.value = _uiState.value.copy(showAddCourseDialog = show)
    }

    fun togglePlusDialog(show: Boolean) {
        _uiState.value = _uiState.value.copy(showPlusDialog = show)
    }

    fun toggleNewPostDialog(show: Boolean) {
        _uiState.value = _uiState.value.copy(showNewPostDialog = show)
    }

    fun clearSnackbar() {
        _uiState.value = _uiState.value.copy(snackbarMessage = null)
    }

    fun addNewCourse(code: String, name: String, instructor: String, day: Int, start: String, end: String, classroom: String, credits: Int) {
        viewModelScope.launch {
            val colors = listOf(0xFF4F46E5, 0xFF0EA5E9, 0xFFF59E0B, 0xFF10B981, 0xFF9333EA, 0xFFF43F5E)
            val randomColor = colors.random()
            repository.addCourse(
                CourseEntity(
                    code = code.uppercase(),
                    name = name,
                    instructor = instructor,
                    dayOfWeek = day,
                    startTime = start,
                    endTime = end,
                    classroom = classroom,
                    credits = credits,
                    colorHex = randomColor
                )
            )
            _uiState.value = _uiState.value.copy(
                showAddCourseDialog = false,
                snackbarMessage = "$code ders programına eklendi!"
            )
        }
    }

    fun deleteCourse(course: CourseEntity) {
        viewModelScope.launch {
            repository.deleteCourse(course)
            _uiState.value = _uiState.value.copy(snackbarMessage = "${course.code} dersi silindi.")
        }
    }

    fun toggleScholarshipSaved(scholarship: ScholarshipEntity) {
        viewModelScope.launch {
            repository.toggleScholarshipSaved(scholarship.id, !scholarship.isSaved)
            val msg = if (!scholarship.isSaved) "Burs kaydedilenlere eklendi!" else "Burs kaydedilenlerden çıkarıldı."
            _uiState.value = _uiState.value.copy(snackbarMessage = msg)
        }
    }

    fun toggleScholarshipApplied(scholarship: ScholarshipEntity) {
        viewModelScope.launch {
            repository.toggleScholarshipApplied(scholarship.id, !scholarship.isApplied)
            val msg = if (!scholarship.isApplied) "Başvuru durumunuz 'Başvuruldu' olarak güncellendi!" else "Başvuru durumu kaldırıldı."
            _uiState.value = _uiState.value.copy(snackbarMessage = msg)
        }
    }

    fun toggleClubMembership(clubId: String) {
        repository.toggleClubMembership(clubId)
    }

    fun toggleEventRegistration(eventId: String) {
        repository.toggleEventRegistration(eventId)
        _uiState.value = _uiState.value.copy(snackbarMessage = "Etkinlik katılım durumunuz güncellendi!")
    }

    fun upvotePost(postId: String) {
        repository.upvoteCommunityPost(postId)
    }

    fun createCommunityPost(title: String, content: String, tag: String) {
        repository.addCommunityPost(title, content, tag)
        _uiState.value = _uiState.value.copy(
            showNewPostDialog = false,
            snackbarMessage = "Sorunuz topluluk akışında paylaşıldı!"
        )
    }

    fun updateCvProfile(
        fullName: String,
        university: String,
        department: String,
        currentYear: String,
        gpa: String,
        targetRole: String,
        skills: String,
        experience: String,
        projects: String,
        summary: String
    ) {
        viewModelScope.launch {
            val current = studentCv.value
            val updated = current.copy(
                fullName = fullName,
                university = university,
                department = department,
                currentYear = currentYear,
                gpa = gpa,
                targetRole = targetRole,
                skillsText = skills,
                experienceText = experience,
                projectsText = projects,
                summaryText = summary
            )
            repository.saveCv(updated)
            _uiState.value = _uiState.value.copy(snackbarMessage = "CV bilgileriniz başarıyla kaydedildi.")
        }
    }

    fun runAiCvReview(isRevamp: Boolean) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isAiAnalyzing = true)
            try {
                repository.analyzeCvWithAi(studentCv.value, isRevamp)
                val msg = if (isRevamp) "Yapay Zeka CV'nizi başarıyla revize etti!" else "CV analiziniz tamamlandı!"
                _uiState.value = _uiState.value.copy(
                    isAiAnalyzing = false,
                    snackbarMessage = msg
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isAiAnalyzing = false,
                    snackbarMessage = "Analiz sırasında hata oluştu."
                )
            }
        }
    }

    fun activatePlusSimulation() {
        viewModelScope.launch {
            repository.unlockPlus()
            _uiState.value = _uiState.value.copy(
                showPlusDialog = false,
                snackbarMessage = "🎉 Unify Plus aktif edildi! Sınırsız Yapay Zeka CV Revizyonu açıldı."
            )
        }
    }

    fun sendAdvisorMessage(text: String) {
        if (text.isBlank()) return
        val currentMessages = _uiState.value.chatMessages
        val newMessages = currentMessages + ChatMessage("user", text)
        _uiState.value = _uiState.value.copy(
            chatMessages = newMessages,
            isChatLoading = true
        )

        viewModelScope.launch {
            val response = repository.askCareerAdvisor(text)
            _uiState.value = _uiState.value.copy(
                chatMessages = _uiState.value.chatMessages + ChatMessage("ai", response),
                isChatLoading = false
            )
        }
    }
}
