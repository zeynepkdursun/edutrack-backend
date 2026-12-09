package com.admin.edu_track.repositories;
import com.admin.edu_track.entities.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Long>{

    List<Exam> findByAcademicYearId(Long academicYearId);
    List<Exam> findByLevel(int level);
    List<Exam> findByAcademicYearIdAndLevel(Long academicYearId, int level);

    @Query("SELECT e FROM Exam e JOIN FETCH e.academicYear")
    List<Exam> findAllWithAcademicYear();

    @Query("SELECT e FROM Exam e JOIN FETCH e.academicYear WHERE e.id = :id")
    Optional<Exam> findByIdWithAcademicYear(@Param("id") Long id);

    @Query("SELECT e FROM Exam e JOIN FETCH e.academicYear WHERE e.level = :level")
    List<Exam> findByLevelWithAcademicYear(@Param("level") Integer level);

    @Query("SELECT e FROM Exam e JOIN FETCH e.academicYear WHERE e.academicYear.id = :yearId")
    List<Exam> findByAcademicYearIdWithAcademicYear(@Param("yearId") Long yearId);

    @Query("SELECT e FROM Exam e JOIN FETCH e.academicYear WHERE e.academicYear.id = :yearId AND e.level = :level")
    List<Exam> findByAcademicYearIdAndLevelWithAcademicYear(@Param("yearId") Long yearId, @Param("level") Integer level);
}
