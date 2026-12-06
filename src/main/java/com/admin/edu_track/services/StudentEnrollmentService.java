package com.admin.edu_track.services;

import com.admin.edu_track.entities.Student;
import com.admin.edu_track.entities.StudentRegistry;
import com.admin.edu_track.repositories.AcademicYearRepository;
import com.admin.edu_track.repositories.SchoolClassRepository;

import com.admin.edu_track.requestDto.StudentEnrollmentRequestDto;
import com.admin.edu_track.requestDto.StudentRegistryRequestDto;
import com.admin.edu_track.responseDto.StudentRegistryResponseDto;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentEnrollmentService {
    private final SchoolClassRepository classRepo;
    private final StudentService studentService;
    private final StudentRegistryService registryService;
    private final ExcelService excelService;

    @Transactional
    public StudentRegistryResponseDto enrollNewStudent(StudentEnrollmentRequestDto dto){
        // 1. Create and save student
        Student student = new Student();
        student.setName(dto.getStudentName());
        student.setSurname(dto.getStudentSurname());
        student.setStudentNumber(dto.getStudentNumber());
        Student savedStudent = studentService.saveStudent(student);

        // 2. Create registryRequestDto (academic year will be fetched with schoolClass
        StudentRegistryRequestDto registryReqDto = new StudentRegistryRequestDto();
        registryReqDto.setStudentId(student.getId());
        registryReqDto.setSchoolClassId(dto.getClassId());
        return registryService.createRegistry(registryReqDto);

    }

    @Transactional
    public void saveStudentsFromExcel(MultipartFile file, Long classId, Long yearId) {
        try {
            List<Student> studentsFromExcel = excelService.parseStudentExcel(file.getInputStream());

            for (Student s : studentsFromExcel) {
                // for each student, create an enrollment object
                StudentEnrollmentRequestDto enrollmentDto = new StudentEnrollmentRequestDto();
                enrollmentDto.setStudentName(s.getName());
                enrollmentDto.setStudentSurname(s.getSurname());
                enrollmentDto.setStudentNumber(s.getStudentNumber());
                enrollmentDto.setClassId(classId);

                // 3. Mevcut servisi kullanarak kaydı gerçekleştir
                enrollNewStudent(enrollmentDto);
            }
        } catch (IOException e) {
            throw new RuntimeException("Error occurred while processing Excel file: " + e.getMessage(), e);        }
    }
}
