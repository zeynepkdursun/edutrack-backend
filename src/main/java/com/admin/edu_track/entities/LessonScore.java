package com.admin.edu_track.entities;

import com.admin.edu_track.embeddings.ScoreMetrics;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name="lesson_score", indexes = {
        @Index(name = "idx_ls_exam_result_id", columnList = "exam_result_id")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_ls_exam_result_lesson", columnNames = {"exam_result_id", "lesson_id"})
        }
)
@Getter
@Setter
@NoArgsConstructor
public class LessonScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_result_id", nullable = false)
    private ExamResult examResult;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lesson_id", nullable = false)
    private Lesson lesson;

    @Embedded
    private ScoreMetrics scoreMetrics;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LessonScore that = (LessonScore) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
