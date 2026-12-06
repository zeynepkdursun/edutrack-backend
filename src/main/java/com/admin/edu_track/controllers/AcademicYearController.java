package com.admin.edu_track.controllers;


import com.admin.edu_track.entities.AcademicYear;
import com.admin.edu_track.services.AcademicYearService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/years")
public class AcademicYearController {
    private final AcademicYearService yearService;

    public AcademicYearController(AcademicYearService yearService){
        this.yearService = yearService;
    }

    @GetMapping
    public ResponseEntity<List<AcademicYear>> getAcademicYears(){
        return ResponseEntity.ok(yearService.getAllAcademicYears());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicYear> getAcademicYearById(@PathVariable Long id){
        AcademicYear academicYear = yearService.getAcademicYearById(id);
        if(academicYear != null){
            return ResponseEntity.ok(academicYear);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/search/active")
    public ResponseEntity<AcademicYear> getActiveAcademicYear(){
        AcademicYear activeYear = yearService.getActiveAcademicYear();
        if (activeYear != null){
            return ResponseEntity.ok(activeYear);
        }
        else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<AcademicYear> createAcademicYear(@RequestBody @Valid AcademicYear year){
        return ResponseEntity.status(HttpStatus.CREATED).body(yearService.createAcademicYear(year));
    }

    //maybe it can be something like this: /activate/{id}
    @PutMapping("/change/{id}")
    public ResponseEntity<AcademicYear> changeActiveAcademicYear(@PathVariable("id") Long yearId){
        return ResponseEntity.ok(yearService.activateAcademicYear(yearId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicYear(@PathVariable Long id){
        if(yearService.deleteAcademicYear(id)){
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
