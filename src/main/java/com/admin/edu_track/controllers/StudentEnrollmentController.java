package com.admin.edu_track.controllers;

import com.admin.edu_track.entities.StudentRegistry;
import com.admin.edu_track.requestDto.StudentEnrollmentRequestDto;
import com.admin.edu_track.responseDto.StudentRegistryResponseDto;
import com.admin.edu_track.services.StudentEnrollmentService;
import com.admin.edu_track.services.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class StudentEnrollmentController {
    private final StudentEnrollmentService enrollmentService;

    @PostMapping
    public ResponseEntity<StudentRegistryResponseDto> enrollNewStudent(@Valid @RequestBody StudentEnrollmentRequestDto dto) {
       return ResponseEntity.status(HttpStatus.CREATED).body(enrollmentService.enrollNewStudent(dto));
    }

    // take the file and constants at the same time
    @PostMapping("/upload-excel")
    public ResponseEntity<List<StudentRegistryResponseDto>> uploadExcel(
            @RequestParam("file") MultipartFile file,
            @RequestParam("classId") Long classId) {
        List<StudentRegistryResponseDto> savedStudents = enrollmentService.saveStudentsFromExcel(file, classId);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedStudents);    }
}
