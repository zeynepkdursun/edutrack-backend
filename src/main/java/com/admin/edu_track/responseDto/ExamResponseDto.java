package com.admin.edu_track.responseDto;

import com.admin.edu_track.entities.Exam;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamResponseDto {
    private Long id;
    private String title;
    private Integer level;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    private Long academicYearId;
    private String academicYearLabel;

    public static ExamResponseDto fromEntity(Exam exam) {
        return ExamResponseDto.builder()
                .id(exam.getId())
                .title(exam.getTitle())
                .level(exam.getLevel())
                .date(exam.getDate())
                .academicYearId(exam.getAcademicYear().getId())
                .academicYearLabel(exam.getAcademicYear().getLabel())
                .build();
    }
}