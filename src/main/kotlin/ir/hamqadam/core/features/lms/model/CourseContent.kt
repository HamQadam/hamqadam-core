package ir.hamqadam.core.features.lms.model

import jakarta.persistence.*
import java.util.UUID

@Entity
@Table(name = "course_modules")
class CourseModule(
    @Id
    val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    val course: Course,

    @Column(nullable = false)
    var title: String,

    @Column(nullable = false)
    var orderIndex: Int = 0,

    @OneToMany(mappedBy = "module", cascade = [CascadeType.ALL], orphanRemoval = true)
    var lessons: MutableList<CourseLesson> = mutableListOf()
)

@Entity
@Table(name = "course_lessons")
class CourseLesson(
    @Id
    val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id", nullable = false)
    val module: CourseModule,

    @Column(nullable = false)
    var title: String,

    @Column(columnDefinition = "TEXT")
    var contentBody: String? = null, // Markdown or HTML description

    var videoUrl: String? = null,

    var durationMinutes: Int = 0,

    @Column(nullable = false)
    var orderIndex: Int = 0
)