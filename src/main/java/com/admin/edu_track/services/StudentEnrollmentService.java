package com.admin.edu_track.services;

import com.admin.edu_track.entities.Student;

import com.admin.edu_track.requestDto.StudentEnrollmentRequestDto;
import com.admin.edu_track.requestDto.StudentRegistryRequestDto;
import com.admin.edu_track.responseDto.StudentRegistryResponseDto;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentEnrollmentService {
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

        // 2. Create registryRequestDto (academic year will be fetched with schoolClass
        return registerStudentToClass(student, dto.getClassId());
    }

    @Transactional
    public List<StudentRegistryResponseDto> saveStudentsFromExcel(MultipartFile file, Long classId) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded Excel file cannot be empty");
        }
        try {
            List<Student> studentsFromExcel = excelService.parseStudentExcel(file.getInputStream());
            List<StudentRegistryResponseDto> registeredStudentList = new ArrayList<>();

            // register each student
            for (Student student : studentsFromExcel) {
                registeredStudentList.add(registerStudentToClass(student, classId));
            }
            return registeredStudentList;
        } catch (IOException e) {
            throw new RuntimeException("Error occurred while processing Excel file: " + e.getMessage(), e);        }
    }

    private StudentRegistryResponseDto registerStudentToClass(Student student, Long classId){
        Student savedStudent = studentService.saveStudent(student);

        StudentRegistryRequestDto registryReqDto = new StudentRegistryRequestDto();
        registryReqDto.setStudentId(savedStudent.getId());
        registryReqDto.setSchoolClassId(classId);
        return registryService.createRegistry(registryReqDto);
    }
}
