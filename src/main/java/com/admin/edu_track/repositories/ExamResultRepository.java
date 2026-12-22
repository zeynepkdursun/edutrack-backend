package com.admin.edu_track.repositories;
import com.admin.edu_track.entities.ExamResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExamResultRepository extends JpaRepository<ExamResult, Long>{

    @Query("SELECT DISTINCT er FROM ExamResult er " +
            "JOIN FETCH er.student s " +
            "JOIN FETCH er.exam e " +
            "JOIN FETCH e.academicYear ay " +
            "LEFT JOIN FETCH er.lessonScores ls " +
            "LEFT JOIN FETCH ls.lesson " +
            "WHERE (:studentId IS NULL OR s.id = :studentId) " +
            "AND (:examId IS NULL OR e.id = :examId)")
    List<ExamResult> findAllWithDetails(@Param("studentId") Long studentId, @Param("examId") Long examId);

    boolean existsByStudentIdAndExamId(Long studentId, Long examId);

}
