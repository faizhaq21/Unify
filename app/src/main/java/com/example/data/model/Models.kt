package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val code: String,
    val name: String,
    val instructor: String,
    val dayOfWeek: Int, // 1: Pazartesi, 2: Salı, 3: Çarşamba, 4: Perşembe, 5: Cuma
    val startTime: String,
    val endTime: String,
    val classroom: String,
    val credits: Int,
    val colorHex: Long = 0xFF4F46E5
)

@Entity(tableName = "scholarships")
data class ScholarshipEntity(
    @PrimaryKey
    val id: String,
    val provider: String,
    val title: String,
    val amount: String,
    val deadline: String,
    val daysLeft: Int,
    val category: String, // Mühendislik, Genel Başarı, İhtiyaç, Teknoloji, Sanat
    val description: String,
    val requirements: String,
    val isApplied: Boolean = false,
    val isSaved: Boolean = false,
    val applicationUrl: String = ""
)

@Entity(tableName = "student_cv")
data class StudentCvEntity(
    @PrimaryKey
    val id: Int = 1,
    val fullName: String = "Selin Yılmaz",
    val university: String = "İstanbul Teknik Üniversitesi",
    val department: String = "Bilgisayar Mühendisliği",
    val currentYear: String = "3. Sınıf",
    val gpa: String = "3.48",
    val targetRole: String = "Mobile & AI Developer",
    val skillsText: String = "Kotlin, Jetpack Compose, Python, Firebase, Git, Problem Solving, REST APIs",
    val experienceText: String = "Stajyer Mühendis @ TechSoft (Yaz 2025): Android uygulama geliştirme ve test otomasyonu.",
    val projectsText: String = "Kampüs Asistanı Android Uygulaması, Bitirme Ön Projesi: Yapay Zeka Destekli Ders Tavsiye Sistemi.",
    val summaryText: String = "Yapay zeka ve mobil teknolojilere tutkulu, takım çalışmasına yatkın 3. sınıf bilgisayar mühendisliği öğrencisi.",
    val aiScore: Int = 78,
    val aiFeedback: String = "Güçlü yönler: Teknik yetenekler ve güncel teknolojiler belirtilmiş. Gelişim alanı: Proje sonuçları sayısal başarı metrikleri ile desteklenmeli.",
    val aiImprovements: String = "1. Projelerinizdeki kullanıcı sayısını veya performans kazanımlarını ekleyin.\n2. GitHub ve LinkedIn bağlantılarınızı ekleyin.\n3. Katıldığınız topluluk ve hackathon tecrübelerini vurgulayın.",
    val isPlusUnlocked: Boolean = false
)

data class Exam(
    val id: String,
    val courseCode: String,
    val courseName: String,
    val examType: String, // Vize, Final, Quiz, Proje
    val date: String,
    val time: String,
    val classroom: String,
    val daysLeft: Int
)

data class CampusClub(
    val id: String,
    val name: String,
    val category: String, // Yazılım, Girişimcilik, Sanat, Spor, Kariyer
    val description: String,
    val memberCount: Int,
    val presidentName: String,
    val upcomingEventTitle: String,
    val tagColorHex: Long,
    val isJoined: Boolean = false
)

data class CampusEvent(
    val id: String,
    val title: String,
    val clubName: String,
    val date: String,
    val time: String,
    val location: String,
    val category: String,
    val description: String,
    val isRegistered: Boolean = false,
    val attendeeCount: Int = 42
)

data class AlumniMilestone(
    val year: String,
    val title: String,
    val description: String
)

data class AlumniProfile(
    val id: String,
    val name: String,
    val university: String,
    val department: String,
    val graduationYear: String,
    val currentRole: String,
    val company: String,
    val avatarInitials: String,
    val keyAdvice: String,
    val careerTimeline: List<AlumniMilestone>,
    val skills: List<String>
)

data class CommunityPost(
    val id: String,
    val authorName: String,
    val department: String,
    val title: String,
    val content: String,
    val tag: String, // Soru, Not Paylaşımı, Çift Anadal, Kariyer
    val timestamp: String,
    val upvotes: Int,
    val commentsCount: Int,
    val isUpvoted: Boolean = false
)

data class AcademicAnnouncement(
    val id: String,
    val title: String,
    val publisher: String, // Rektörlük, Öğrenci İşleri, Bölüm Başkanlığı
    val date: String,
    val summary: String,
    val priority: Boolean = false
)
