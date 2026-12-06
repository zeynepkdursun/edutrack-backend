package com.admin.edu_track.requestDto;


import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StudentRegistryRequestDto {
    @NotNull(message = "Student ID cannot be null")
    private Long studentId;

    @NotNull(message = "School class ID cannot be null")
    private Long schoolClassId;
}
