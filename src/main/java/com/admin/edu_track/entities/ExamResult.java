package com.admin.edu_track.entities;

import com.admin.edu_track.embeddings.Rankings;
import com.admin.edu_track.embeddings.ScoreMetrics;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "exam_result", indexes = {
        @Index(name = "idx_perf_student_exam", columnList = "student_id, exam_id", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
public class ExamResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_id", nullable = false)
    private Exam exam;

    @Embedded
    private ScoreMetrics scoreMetrics;

    @Column(name = "lgs_score", nullable = false)
    private double lgsScore;

    @Embedded
    private Rankings rankings;

    // CascadeType.ALL ensures LessonScores are persisted/removed alongside ExamResult.
    // Use JOIN FETCH or @EntityGraph in repository queries when lessonScores are needed.
    @OneToMany(mappedBy = "examResult", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LessonScore> lessonScores = new ArrayList<>();

    // Keeps bidirectional relationship in sync
    public void addLessonScore(LessonScore score) {
        lessonScores.add(score);
        score.setExamResult(this);
    }

    public void removeLessonScore(LessonScore score) {
        lessonScores.remove(score);
        score.setExamResult(null);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ExamResult that)) return false;
        return id != null && id.equals(that.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}