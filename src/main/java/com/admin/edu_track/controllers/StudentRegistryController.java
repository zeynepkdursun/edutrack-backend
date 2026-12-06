package com.admin.edu_track.controllers;


import com.admin.edu_track.entities.StudentRegistry;
import com.admin.edu_track.requestDto.StudentRegistryRequestDto;
import com.admin.edu_track.responseDto.StudentRegistryResponseDto;
import com.admin.edu_track.services.StudentRegistryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


//refactor(student): update entity logic

@RestController
@RequestMapping("/api/registries")
public class StudentRegistryController {
    private final StudentRegistryService registryService;
    public StudentRegistryController(StudentRegistryService registryService){
        this.registryService = registryService;
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<StudentRegistryResponseDto>> getAllRegistriesByStudentId(@PathVariable Long studentId) {
        return ResponseEntity.ok(registryService.getRegistriesByStudentId(studentId));
    }

    @PostMapping
    public ResponseEntity<StudentRegistryResponseDto> createRegistry(@Valid @RequestBody StudentRegistryRequestDto registry){
        return ResponseEntity.status(HttpStatus.CREATED).body(registryService.createRegistry(registry));
    }

    @PutMapping("/{registryId}")
    public ResponseEntity<StudentRegistryResponseDto> updateRegistry(@PathVariable Long registryId, @Valid @RequestBody StudentRegistryRequestDto registry){
        return ResponseEntity.ok(registryService.updateRegistry(registryId, registry));
    }
    @DeleteMapping("/{registryId}")
    public ResponseEntity<Void> deleteRegistry(@PathVariable Long registryId){
        registryService.deleteRegistry(registryId);
        return ResponseEntity.noContent().build();
    }
}
