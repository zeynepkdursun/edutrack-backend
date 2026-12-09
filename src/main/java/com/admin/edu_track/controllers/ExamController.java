package com.admin.edu_track.controllers;

import com.admin.edu_track.requestDto.ExamRequestDto;
import com.admin.edu_track.responseDto.ExamResponseDto;
import com.admin.edu_track.services.ExamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exams")
@RequiredArgsConstructor
public class ExamController {

    private final ExamService examService;

    @GetMapping
    public ResponseEntity<List<ExamResponseDto>> getExams(
            @RequestParam(name = "yearId", required = false) Long academicYearId,
            @RequestParam(name = "level", required = false) Integer level) {

        if (academicYearId != null && level != null) {
            return ResponseEntity.ok(examService.getExamsByAcademicYearIdAndLevel(academicYearId, level));
        }
        if (academicYearId != null) {
            return ResponseEntity.ok(examService.getExamsByAcademicYearId(academicYearId));
        }
        if (level != null) {
            return ResponseEntity.ok(examService.getExamsByLevel(level));
        }
        return ResponseEntity.ok(examService.getAllExams());
    }

    @GetMapping("/{examId}")
    public ResponseEntity<ExamResponseDto> getExamById(@PathVariable Long examId) {
        return ResponseEntity.ok(examService.getExamById(examId));
    }

    @PostMapping
    public ResponseEntity<ExamResponseDto> createExam(@Valid @RequestBody ExamRequestDto examDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(examService.saveExam(examDto));
    }

    @PutMapping("/{examId}")
    public ResponseEntity<ExamResponseDto> updateExam(
            @PathVariable Long examId,
            @Valid @RequestBody ExamRequestDto examDto) {
        return ResponseEntity.ok(examService.updateExam(examId, examDto));
    }

    @DeleteMapping("/{examId}")
    public ResponseEntity<Void> deleteExam(@PathVariable Long examId) {
        examService.deleteExam(examId);
        return ResponseEntity.noContent().build();
    }
}