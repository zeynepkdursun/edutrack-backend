package com.admin.edu_track.requestDto;

import com.admin.edu_track.embeddings.Rankings;
import com.admin.edu_track.embeddings.ScoreMetrics;
import com.admin.edu_track.responseDto.LessonScoreDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class ExamResultRequestDto {

    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotNull(message = "Exam ID is required")
    private Long examId;

    @Valid
    @NotNull(message = "Score metrics are required")
    private ScoreMetrics scoreMetrics;

    @PositiveOrZero(message = "LGS score cannot be negative")
    private double lgsScore;

    // tum derslerin ve her birinin score'larinin (D, Y, N) oldugu liste (alti ders ?)
    @Valid
    @NotEmpty(message = "At least one lesson score is required")
    private List<LessonScoreDto> lessonScores;

    @Valid
    private Rankings rankings;
}