package com.admin.edu_track.responseDto;

import com.admin.edu_track.embeddings.Rankings;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ExamResultResponseDto {
    private Long id;
    private String studentName;
    private String studentSurname;
    private String studentNumber;
    private String branch;
    private int level;

    private String examTitle;
    private LocalDate date;

    private double lgsScore;
    private double netCount;
    private int totalCorrect;
    private int totalWrong;
    private Rankings rankings;
    // we are going to add the lessonScores in the service, not here in the constructor
    private List<LessonScoreDto> lessonScores = new ArrayList<>();

}