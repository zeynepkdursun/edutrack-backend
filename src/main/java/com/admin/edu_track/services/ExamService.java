package com.admin.edu_track.services;


import com.admin.edu_track.entities.AcademicYear;
import com.admin.edu_track.entities.Exam;
import com.admin.edu_track.exceptions.ResourceNotFoundException;
import com.admin.edu_track.repositories.AcademicYearRepository;
import com.admin.edu_track.repositories.ExamRepository;
import com.admin.edu_track.requestDto.ExamRequestDto;
import com.admin.edu_track.responseDto.ExamResponseDto;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExamService {
    private final ExamRepository examRepo;
    private final AcademicYearRepository yearRepo;

    ///  GET METHODS
    public List<ExamResponseDto> getAllExams() {
        return examRepo.findAllWithAcademicYear().stream()
                .map(ExamResponseDto::fromEntity)
                .toList();
    }
    public ExamResponseDto getExamById(Long examId) {
        Exam exam = examRepo.findByIdWithAcademicYear(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found with id: " + examId));
        return ExamResponseDto.fromEntity(exam);
    }
    public List<ExamResponseDto> getExamsByLevel(Integer level) {
        return examRepo.findByLevelWithAcademicYear(level).stream()
                .map(ExamResponseDto::fromEntity)
                .toList();
    }

    public List<ExamResponseDto> getExamsByAcademicYearId(Long yearId) {
        return examRepo.findByAcademicYearIdWithAcademicYear(yearId).stream()
                .map(ExamResponseDto::fromEntity)
                .toList();
    }

    public List<ExamResponseDto> getExamsByAcademicYearIdAndLevel(Long yearId, Integer level) {
        return examRepo.findByAcademicYearIdAndLevelWithAcademicYear(yearId, level).stream()
                .map(ExamResponseDto::fromEntity)
                .toList();
    }

    ///  POST METHOD
    ///
    @Transactional
    public ExamResponseDto saveExam(ExamRequestDto dto) {
        AcademicYear year = yearRepo.findById(dto.getAcademicYearId())
                .orElseThrow(() -> new ResourceNotFoundException("Academic year not found with id: " + dto.getAcademicYearId()));

        validateExamDateWithAcademicYear(dto.getDate(), year.getLabel());
        Exam newExam = new Exam();
        newExam.setLevel(dto.getLevel());
        newExam.setTitle(dto.getTitle());
        newExam.setDate(dto.getDate());
        newExam.setAcademicYear(year);


        Exam savedExam = examRepo.save(newExam);
        return ExamResponseDto.fromEntity(savedExam);
    }

    /// PUT METHOD
    @Transactional
    public ExamResponseDto updateExam(Long examId, ExamRequestDto dto) {
        Exam existingExam = examRepo.findByIdWithAcademicYear(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found with id: " + examId));

        AcademicYear newYear = yearRepo.findById(dto.getAcademicYearId())
                .orElseThrow(() -> new ResourceNotFoundException("Academic year not found with id: " + dto.getAcademicYearId()));

        validateExamDateWithAcademicYear(dto.getDate(), newYear.getLabel());

        existingExam.setTitle(dto.getTitle().trim());
        existingExam.setLevel(dto.getLevel());
        existingExam.setDate(dto.getDate());
        existingExam.setAcademicYear(newYear);

        Exam updatedExam = examRepo.save(existingExam);
        return ExamResponseDto.fromEntity(updatedExam);
    }

    /// DELETE METHOD
    @Transactional
    public void deleteExam(Long examId) {
        Exam exam = examRepo.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found with id: " + examId));
        examRepo.delete(exam);
    }

    private void validateExamDateWithAcademicYear(LocalDate examDate, String academicYearLabel) {
        String[] years = academicYearLabel.split("-");
        int startYear = Integer.parseInt(years[0]);
        int endYear = Integer.parseInt(years[1]);

        LocalDate periodStart = LocalDate.of(startYear, 9, 1);
        LocalDate periodEnd = LocalDate.of(endYear, 8, 31);

        if (examDate.isBefore(periodStart) || examDate.isAfter(periodEnd)) {
            throw new IllegalArgumentException(
                    "Exam date (" + examDate + ") must fall within the selected academic year (" + academicYearLabel + ")"
            );
        }
    }
}
