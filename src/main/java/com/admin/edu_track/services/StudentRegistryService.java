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
import com.admin.edu_track.responseDto.StudentRegistryResponseDto;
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

    public List<StudentRegistryResponseDto> getRegistriesByStudentId(Long studentId){
        if (!studentRepo.existsById(studentId)) { throw new ResourceNotFoundException("Student not found"); }
        return registryRepo.findAllDtosByStudentId(studentId);    }

    @Transactional
    public StudentRegistryResponseDto createRegistry(StudentRegistryRequestDto dto){
        // Fetch student and class and academic year data
        Student student = studentRepo.findById(dto.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        SchoolClass schoolClass = classRepo.findById(dto.getSchoolClassId())
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        AcademicYear academicYear = schoolClass.getAcademicYear();

        // check for contraints. there is no registry id to be excluded because it is a new registry.
        validateRegistryConstraints(student, academicYear, null);

        StudentRegistry newRegistry = new StudentRegistry();
        newRegistry.setStudent(student);
        newRegistry.setSchoolClass(schoolClass);
        newRegistry.setAcademicYear(academicYear);
        registryRepo.save(newRegistry);
        return StudentRegistryResponseDto.fromEntity(newRegistry);
    }

    @Transactional
    public StudentRegistryResponseDto updateRegistry(Long registryId, StudentRegistryRequestDto registryDto){
        // first control if the registry exists
        StudentRegistry currentRegistry = registryRepo.findById(registryId)
                .orElseThrow(() -> new ResourceNotFoundException("Registry not found!"));

        // Fetch student and class data
        Student student = studentRepo.findById(registryDto.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        SchoolClass schoolClass = classRepo.findById(registryDto.getSchoolClassId())
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        AcademicYear academicYear = schoolClass.getAcademicYear();


        // check for contraints. exclude the registry's own id with registryId because we are doing an update
        validateRegistryConstraints(student, academicYear, registryId);

        // update the existed registry
        currentRegistry.setStudent(student);
        currentRegistry.setSchoolClass(schoolClass);
        currentRegistry.setAcademicYear(academicYear);

        // save the changes
        registryRepo.save(currentRegistry);
        return StudentRegistryResponseDto.fromEntity(currentRegistry);
    }


    @Transactional
    public void deleteRegistry(Long registryId) {
        StudentRegistry registry = registryRepo.findById(registryId)
                .orElseThrow(() -> new ResourceNotFoundException("Registry not found with id: " + registryId));

        // (Not: İleride ExamResult entity'sini incelediğimizde, bu kayda bağlı
        // sınav sonucu varsa silmeyi engelleyen iş kuralını buraya ekleyeceğiz.)

        registryRepo.delete(registry);
    }

    // validation rule for both create and update methods
    private void validateRegistryConstraints(Student student, AcademicYear academicYear, Long excludeRegistryId) {

        // RULE1: Does this student already exist in a class for this academic year?
        // if excludeRegistryId is null --> new registry: search all records
        // if excludeRegistryId is not null --> registry update: search except its own record
        boolean alreadyRegisteredInYear = (excludeRegistryId == null)
                ? registryRepo.existsByStudentIdAndAcademicYearId(student.getId(), academicYear.getId())
                : registryRepo.existsByStudentIdAndAcademicYearIdAndIdNot(student.getId(), academicYear.getId(), excludeRegistryId);

        if (alreadyRegisteredInYear) {
            throw new AlreadyExistsException(String.format(
                    "The student (%s %s) is already registered in academic year %s",
                    student.getName(), student.getSurname(), academicYear.getLabel()
            ));
        }
        // RULE2: In this academic year, is the student's student number unique?
        // For example student number = 500, is this given to another student?
        boolean studentNumberInUse = (excludeRegistryId == null)
                ? registryRepo.existsByStudentStudentNumberAndAcademicYearId(student.getStudentNumber(), academicYear.getId())
                : registryRepo.existsByStudentStudentNumberAndAcademicYearIdAndIdNot(student.getStudentNumber(), academicYear.getId(), excludeRegistryId);

        if (studentNumberInUse) {
            throw new AlreadyExistsException(String.format(
                    "Student number %s is already in use in academic year %s",
                    student.getStudentNumber(), academicYear.getLabel()
            ));
        }
    }


    /*
    * id
    * student +
    * class
    * year
    * */
}
