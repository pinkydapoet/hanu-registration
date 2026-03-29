package com.hanu.registration.service;

import com.hanu.registration.model.Course;
import com.hanu.registration.model.RegistrationRecord;
import com.hanu.registration.repository.CourseRepository;
import com.hanu.registration.repository.RegistrationRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class RegistrationService {

    @Autowired
    private CourseRepository courseRepo;
    @Autowired
    private RegistrationRecordRepository recordRepo;
    @Autowired
    private HanuScraperService scraperService;

    public String register(String studentId, Long courseId, Map<String, String> cookies) {
        Course course = courseRepo.findById(courseId).orElseThrow();

        if (!course.hasSlots()) {
            throw new RuntimeException("Course is full!");
        }

        boolean hanuSuccess = scraperService.registerCourseOnPortal(course.getCourseCode(), cookies);
        
        if (hanuSuccess) {
            course.setEnrolled(course.getEnrolled() + 1);
            courseRepo.save(course);

            RegistrationRecord record = new RegistrationRecord();
            record.setStudentId(studentId);
            record.setCourse(course);
            recordRepo.save(record);

            return "Q-" + System.currentTimeMillis();
        }
        throw new RuntimeException("HANU Portal rejected registration (Conflict or Full).");
    }

    public void drop(String studentId, Long courseId, Map<String, String> cookies) {
        RegistrationRecord record = recordRepo.findByStudentIdAndCourseId(studentId, courseId);
        if (record != null) {
            Course course = record.getCourse();
            boolean hanuSuccess = scraperService.dropCourseOnPortal(course.getCourseCode(), cookies);
            
            if (hanuSuccess) {
                course.setEnrolled(course.getEnrolled() - 1);
                courseRepo.save(course);
                recordRepo.delete(record);
            }
        }
    }
}