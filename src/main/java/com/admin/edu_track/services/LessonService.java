package com.admin.edu_track.services;

import com.admin.edu_track.entities.Lesson;
import com.admin.edu_track.repositories.LessonRepository;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

//Simple logging facade for java
@Slf4j
@Service
public class LessonService {
    private final LessonRepository lessonRepo;

    public LessonService(LessonRepository lessonRepo){
        this.lessonRepo = lessonRepo;
    }
    @PostConstruct
    public void createInitialLessons(){
        if(lessonRepo.count() == 0){
            List<String> lessonNames = List.of("Turkce", "Sosyal", "Din Kulturu", "Ingilizce", "Matematik", "Fen Bilgisi");
            List<Lesson> lessons = lessonNames.stream()
                    .map(name -> {
                        Lesson lesson = new Lesson();
                        lesson.setName(name);
                        return lesson;
                    })
                    .toList();

            lessonRepo.saveAll(lessons);
            log.info("Initial lessons loaded into the system.");
        }
    }
}
