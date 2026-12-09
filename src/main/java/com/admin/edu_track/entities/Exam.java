package com.admin.edu_track.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.Date;

@Entity
@Getter
@Setter
@Table(name="exam")
public class Exam {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String title; // "Ozdebir Kasim" or "Genel Deneme"
    @Column(nullable = false)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;
    @Column(nullable = false)
    private int level;  // 5, 6, 7 or 8 (class level)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="academic_year_id", nullable = false)
    private AcademicYear academicYear;


}
