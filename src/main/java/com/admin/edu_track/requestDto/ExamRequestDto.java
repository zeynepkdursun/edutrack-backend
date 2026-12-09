package com.admin.edu_track.requestDto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ExamRequestDto {

    @NotBlank(message = "Exam title cannot be blank")
    private String title;

    @NotNull(message = "Class level is required")
    @Min(value = 5, message = "Class level must be at least 5")
    @Max(value = 8, message = "Class level must be at most 8")
    private Integer level;

    @NotNull(message = "Exam date is required")
    private LocalDate date;

    @NotNull(message = "Academic year ID is required")
    private Long academicYearId;
}