package com.admin.edu_track.services;


import com.admin.edu_track.entities.AcademicYear;
import com.admin.edu_track.entities.SchoolClass;
import com.admin.edu_track.entities.Student;
import com.admin.edu_track.entities.StudentRegistry;
import com.admin.edu_track.exceptions.AlreadyExistsException;
import com.admin.edu_track.exceptions.ResourceNotFoundException;
import com.admin.edu_track.repositories.AcademicYearRepository;
import com.admin.edu_track.repositories.SchoolClassRepository;
import com.admin.edu_track.repositories.StudentRegistryRepository;
import com.admin.edu_track.repositories.StudentRepository;
import com.admin.edu_track.requestDto.StudentRegistryRequestDto;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class StudentRegistryService {
    private final StudentRegistryRepository registryRepo;
    private final StudentRepository studentRepo;
    private final SchoolClassRepository classRepo;
    private final AcademicYearRepository yearRepo;
    public StudentRegistryService(StudentRegistryRepository registryRepo,
                                    StudentRepository studentRepo,
                                    SchoolClassRepository classRepo,
                                    AcademicYearRepository yearRepo){
        this.registryRepo = registryRepo;
        this.studentRepo = studentRepo;
        this.classRepo = classRepo;
        this.yearRepo = yearRepo;
    }

    public List<StudentRegistry> getRegistriesByStudentId(Long studentId){
        return registryRepo.findAllByStudentIdOrderByAcademicYearLabelDesc(studentId);
    }

    @Transactional
    public StudentRegistry createRegistry(StudentRegistryRequestDto dto){
        // Fetch student and class data
        Student student = studentRepo.findById(dto.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        SchoolClass schoolClass = classRepo.findById(dto.getSchoolClassId())
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        AcademicYear academicYear = schoolClass.getAcademicYear();

        // RULE1: Does this student already exist in a class for this academic year?
        if (registryRepo.existsByStudentIdAndAcademicYearId(student.getId(), academicYear.getId())) {
            throw new AlreadyExistsException(String.format(
                    "The student (%s %s) is already registered in academic year %s",
                    student.getName(), student.getSurname(), academicYear.getLabel()
            ));
        }
        // RULE2: In this academic year, is the student's student number unique?
        if (registryRepo.existsByStudentStudentNumberAndAcademicYearId(student.getStudentNumber(), academicYear.getId())) {
            throw new AlreadyExistsException(String.format(
                    "Student number %s is already in use in academic year %s",
                    student.getStudentNumber(), academicYear.getLabel()
            ));
        }
        StudentRegistry newRegistry = new StudentRegistry();
        newRegistry.setStudent(student);
        newRegistry.setSchoolClass(schoolClass);
        newRegistry.setAcademicYear(academicYear);
        return registryRepo.save(newRegistry);
    }

    @Transactional
    public StudentRegistry updateRegistry(Long registryId, StudentRegistry newRegistry){
        if(registryRepo.existsByStudentIdAndAcademicYearIdAndIdNot(
                newRegistry.getStudent().getId(),
                newRegistry.getAcademicYear().getId(),
                registryId)) {
            throw new AlreadyExistsException("Bu öğrenci bu yıl zaten başka bir sınıfa kayıtlı!");
        }
        Student newStudent = studentRepo.findById(newRegistry.getStudent().getId())
                .orElseThrow(()-> new ResourceNotFoundException("Öğrenci bulunamadı"));
        SchoolClass newClass = classRepo.findById(newRegistry.getSchoolClass().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Sınıf bulunamadı"));
        AcademicYear newYear = yearRepo.findById(newRegistry.getAcademicYear().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Akademik yıl bulunamadı"));
        return registryRepo.findById(registryId).map((currentRegistry) -> {
            currentRegistry.setStudent(newStudent);
            currentRegistry.setSchoolClass(newClass);
            currentRegistry.setAcademicYear(newYear);
            return registryRepo.save(currentRegistry);
        }).orElseThrow(() -> new ResourceNotFoundException("Kayıt bulunamadı!"));
    }

    public boolean deleteRegistry(Long registryId){
        if (registryRepo.existsById(registryId)){
            registryRepo.deleteById(registryId);
            return true;
        }
        return false;
    }


    /*
    * id
    * student +
    * class
    * year
    * */
}
