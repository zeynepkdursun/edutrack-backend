package com.admin.edu_track.services;

import com.admin.edu_track.constants.ErrorMessages;
import com.admin.edu_track.entities.*;
import com.admin.edu_track.exceptions.AlreadyExistsException;
import com.admin.edu_track.exceptions.ResourceNotFoundException;
import com.admin.edu_track.mappers.ExamResultMapper;
import com.admin.edu_track.repositories.*;
import com.admin.edu_track.requestDto.ExamResultRequestDto;
import com.admin.edu_track.responseDto.ExamResultResponseDto;
import com.admin.edu_track.responseDto.LessonScoreDto;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExamResultService {
    private final ExamResultRepository resultRepo;
    private final StudentRegistryRepository registryRepo;
    private final StudentRepository studentRepo;
    private final ExamRepository examRepo;
    private final LessonRepository lessonRepo;
    private final ExamResultMapper resultMapper;


    @Transactional(readOnly = true)
    public List<ExamResultResponseDto> getAllExamResultsDto(Long studentId, Long examId) {
        // Fetch every examResult at once
        List<ExamResult> results = resultRepo.findAllWithDetails(studentId, examId);
        // Convert every entity to DTO with Stream API
        return results.stream()
                .map(this::convertToResponseDto)
                .toList();
    }


    private ExamResultResponseDto convertToResponseDto(ExamResult examResult) {
        if (examResult == null) {
            return null;
        }

        ExamResultResponseDto dto = new ExamResultResponseDto();
        dto.setId(examResult.getId());

        if (examResult.getStudent() != null) {
            dto.setId(examResult.getStudent().getId());
            dto.setStudentName(examResult.getStudent().getName());
            dto.setStudentNumber(examResult.getStudent().getStudentNumber());
        }

        if (examResult.getExam() != null) {
            dto.setExamTitle(examResult.getExam().getTitle());
            dto.setDate(examResult.getExam().getDate());
        }
        dto.setLgsScore(examResult.getLgsScore());
        dto.setRankings(examResult.getRankings());

        if (examResult.getScoreMetrics() != null) {
            dto.setNetCount(examResult.getScoreMetrics().getNetCount());
            dto.setTotalCorrect(examResult.getScoreMetrics().getCorrectCount());
            dto.setTotalWrong(examResult.getScoreMetrics().getWrongCount());
        }
        if (examResult.getLessonScores() != null) {
            List<LessonScoreDto> scoreDtos = examResult.getLessonScores().stream()
                    .map(score -> {
                        LessonScoreDto scoreDto = new LessonScoreDto();
                        if (score.getLesson() != null) {
                            scoreDto.setLessonName(score.getLesson().getName());
                        }
                        scoreDto.setScoreMetrics(score.getScoreMetrics());
                        return scoreDto;
                    })
                    .collect(Collectors.toList());

            dto.setLessonScores(scoreDtos);
        }

        return dto;
    }

    @Transactional
    public ExamResultResponseDto saveExamResult(ExamResultRequestDto examResultRequestDto){
        // 1. fetch student and exam
        Student student = findStudentByIdOrThrow(examResultRequestDto.getStudentId());
        Exam exam = findExamByIdOrThrow(examResultRequestDto.getExamId());

        validateExamConsistency(student, exam, examResultRequestDto);
        // use lessons in a map (For Performance and Security) (Single query for performance)
        // LessonMap: {Turkce, Lesson Object}
        Map<String, Lesson> lessonMap = fetchLessonMap();

        // lessonScoreDtoMap: { Turkce, LessonScoreDto(Turkce, scoreMetrics) }
        /* lessonScoreDtoMap: {
                    Turkce, { Turkce,
                                    {   correctCount: 12,
                                        wrongCount: 3,
                                        netCount: 11.25
                                     }
                             }
        }*/
        Map<String, LessonScoreDto> lessonScoreDtoMap = toLessonScoreDtoMap(examResultRequestDto.getLessonScores());

        // 4. MAPPING
        ExamResult examResult = resultMapper.toEntity(examResultRequestDto, student, exam, lessonMap, lessonScoreDtoMap);

        ExamResult saved = resultRepo.save(examResult);

        return convertToResponseDto(saved);    }

    @Transactional
    public ExamResultResponseDto saveExamResultWithNo(ExamResultRequestDto examResultRequestDto, String studentNo) {
        // 1. fetch student with studentNo
        Student student = findStudentByStudentNumberOrThrow(studentNo);
        if (student == null) {
            throw new ResourceNotFoundException(String.format(ErrorMessages.STUDENT_NOT_FOUND_BY_NUMBER, studentNo));
        }
        // 2. insert the studentId into the dto
        examResultRequestDto.setStudentId(student.getId());
        // 3. use the original save method
        return saveExamResult(examResultRequestDto);
    }
    @Transactional
    public ExamResultResponseDto updateExamResult(Long id, ExamResultRequestDto requestDto){
        // 1. Fetch the current examResult
        ExamResult existingResult = findExamResultByIdOrThrow(id);
        resultMapper.updateEntityFromDto(requestDto, existingResult);

        if (requestDto.getLessonScores() != null) {
            // Get all the lessons at once and store them into map
            Map<String, Lesson> lessonMap = fetchLessonMap();

            // Clear existing scores and flush to avoid unique constraint violation on (exam_result_id, lesson_id)
            existingResult.getLessonScores().clear();
            resultRepo.flush();

            for (LessonScoreDto scoreDto : requestDto.getLessonScores()) {
                Lesson lesson = lessonMap.get(scoreDto.getLessonName());
                if (lesson == null) {
                    throw new ResourceNotFoundException("Lesson not found: " + scoreDto.getLessonName());
                }

                LessonScore newScore = new LessonScore();
                newScore.setLesson(lesson);
                newScore.setScoreMetrics(scoreDto.getScoreMetrics());
                existingResult.addLessonScore(newScore);
            }
        }
        ExamResult updated = resultRepo.save(existingResult);

        return convertToResponseDto(updated);
    }

    //Şu an yaptığımız şey aslında manuel bir Mapping (Eşleştirme) işlemi.
    // Projen büyüdüğünde her servis için bu kadar uzun kodlar yazmak yerine
    // MapStruct kütüphanesini kullanabilirsin.
    // MapStruct, senin verdiğin kurallara göre Entity -> DTO veya
    // DTO -> Entity dönüşümlerini derleme zamanında otomatik olarak kodlar.


    public void deleteExamResult(Long id){
        ExamResult existingResult = findExamResultByIdOrThrow(id);
        resultRepo.delete(existingResult);
    }


    private Student findStudentByIdOrThrow(Long studentId) {
        return studentRepo.findById(studentId)
                .orElseThrow(() -> {
                    String errorMessage = String.format(ErrorMessages.STUDENT_NOT_FOUND, studentId);
                    return new ResourceNotFoundException(errorMessage);
                });
    }
    //yearId'yi de al (?)
    private Student findStudentByStudentNumberOrThrow(String studentNum) {
        Student student = studentRepo.findByStudentNumber(studentNum);
        if (student == null) {
            throw new ResourceNotFoundException(
                    String.format(ErrorMessages.STUDENT_NOT_FOUND_BY_NUMBER, studentNum)
            );
        }
        return student;
    }

    private Exam findExamByIdOrThrow(Long examId) {
        return examRepo.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.EXAM_NOT_FOUND, examId)
                ));
    }

    private ExamResult findExamResultByIdOrThrow(Long examResultId) {
        return resultRepo.findById(examResultId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.EXAM_RESULT_NOT_FOUND, examResultId)
                ));
    }

    /*
        { "Math" -> Lesson(Math),
        "Physics" -> Lesson(Physics)}
    */
    // fetched all lessons from db
    // Keys are lowercased for case-insensitive lookups (e.g., "turkce" -> Lesson("Turkce"))
    private Map<String, Lesson> fetchLessonMap() {
        return lessonRepo.findAll().stream()
                .collect(Collectors.toMap(
                        lesson -> lesson.getName().toLowerCase(Locale.ROOT),
                        lesson -> lesson
                ));
    }

    private Map<String, LessonScoreDto> toLessonScoreDtoMap(List<LessonScoreDto> list) {
        if (list == null) {
            return Map.of();
        }
        // lessonScoreDtoMap: { Turkce, LessonScoreDto(Turkce, scoreMetrics) }
        return list.stream()
                .collect(Collectors.toMap(
                        dto -> dto.getLessonName().toLowerCase(Locale.ROOT),
                        dto -> dto,
                        (existing, duplicate) -> {
                            throw new IllegalArgumentException(
                                    "Duplicate lesson score in request: " + duplicate.getLessonName()
                            );
                        }
                ));
    }

    //student_id ---> student ---> registry ----> year
    //exam_id ----> exam ----> year
    private void validateExamConsistency(Student student, Exam exam, ExamResultRequestDto examResultRequestDto){
        // Çift kayıt kontrolü
        if (resultRepo.existsByStudentIdAndExamId(student.getId(), exam.getId())) {
            throw new AlreadyExistsException(
                    String.format(ErrorMessages.STUDENT_EXAM_RESULT_ALREADY_EXISTS, student.getId(), exam.getId())
            );
        }

        // find the level of the student for this academic year
        int studentLevel = registryRepo.findSchoolClassLevelByStudentIdAndYearId(
                        student.getId(),
                        exam.getAcademicYear().getId()
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No registered class found for student ID " + student.getId()
                                + " in academic year " + exam.getAcademicYear().getLabel()
                ));
        // Kontrol: is this student's level (5, 6, 7 or 8) the same with the exam's level?
        if (exam.getLevel() != studentLevel) {
            throw new IllegalArgumentException(
                    "Student level (" + studentLevel + ") does not match exam level (" + exam.getLevel() + ")"
            );
        }

    }
}
