package com.admin.edu_track.requestDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentEnrollmentRequestDto {

    @NotBlank(message = "Student name cannot be blank")
    private String studentName;

    @NotBlank(message = "Student surname cannot be blank")
    private String studentSurname;

    @NotBlank(message = "Student number cannot be blank")
    private String studentNumber;

    @NotNull(message = "School class selection is required")
    private Long classId;
}