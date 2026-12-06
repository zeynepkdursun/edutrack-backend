package com.admin.edu_track.responseDto;

import com.admin.edu_track.entities.StudentRegistry;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StudentRegistryResponseDto {

    private Long id; // Registry ID (for update or delete method)

    // Student Info
    private Long studentId;
    private String studentFullName; // Example: "Ali Yılmaz"
    private String studentNumber;

    // Class Info
    private Long schoolClassId;
    private Integer level;          // Example: 8
    private String branch;          // Example: "A"

    // Academic Year Info
    private Long academicYearId;
    private String academicYearLabel; // Example: "2025-2026"
    private Boolean isActiveYear;

    public static StudentRegistryResponseDto fromEntity(StudentRegistry registry) {
        return new StudentRegistryResponseDto(
                registry.getId(),
                registry.getStudent().getId(),
                registry.getStudent().getName() + " " + registry.getStudent().getSurname(),
                registry.getStudent().getStudentNumber(),
                registry.getSchoolClass().getId(),
                registry.getSchoolClass().getLevel(),
                registry.getSchoolClass().getBranch(),
                registry.getAcademicYear().getId(),
                registry.getAcademicYear().getLabel(),
                registry.getAcademicYear().isActive()
        );
    }
}