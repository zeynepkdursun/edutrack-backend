package com.admin.edu_track.entities;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


/*Eğer StudentRegistry tablosunda UNIQUE(student_number, academic_year_id) kuralı varsa,
 kullanıcı butona kaç kez basarsa bassın sistem ikinci kaydı engeller.
 Dolayısıyla evet, bunu StudentRegistry modülüne geldiğimizde konuşmak en mantıklısı.*/
@Entity
@Table(
        name = "student_registry",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_student_academic_year", columnNames = {"student_id", "academic_year_id"})
        }
)
@Getter
@Setter
@NoArgsConstructor
public class StudentRegistry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Student can not be null") // control in java level
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="student_id", nullable=false) // control in db level
    @JsonIgnore
    private Student student;

    @NotNull(message = "Class can not be null")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="school_class_id", nullable=false)
    //@JsonIgnore simdilik koymuyorum ?
    private SchoolClass schoolClass;

    /*
    ACADEMIC YEAR ICIN
    * Sütunu Tutmak Ama Değerini Otomatik Atamak (En Sağlam Yol):

Dışarıdan (Request DTO'dan veya Controller'dan) kullanıcıdan sadece schoolClassId ve studentId alırsın, academicYearId istemezsin.

Servis katmanında sınıfı bulduğun an yılı doğrudan o sınıfın içinden çekip set edersin:

SchoolClass schoolClass = classRepo.findById(classId).orElseThrow(...);
registry.setSchoolClass(schoolClass);
registry.setAcademicYear(schoolClass.getAcademicYear()); // Yıl otomatik ve %100 tutarlı gelir
Kazancı: Hem dışarıdan yanlış yıl girilme ihtimali sıfırlanır hem de veritabanındaki UNIQUE(student_id, academic_year_id) kuralı korunur.
    * */

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="academic_year_id", nullable=false)
    private AcademicYear academicYear;

}
