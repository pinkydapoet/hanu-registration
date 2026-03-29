package com.hanu.registration.controller;

import com.hanu.registration.repository.CourseRepository;
import com.hanu.registration.repository.RegistrationRecordRepository;
import com.hanu.registration.service.RegistrationService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.Map;

@Controller
public class DashboardController {

    @Autowired
    private CourseRepository courseRepo;
    @Autowired
    private RegistrationRecordRepository recordRepo;
    @Autowired
    private RegistrationService regService;

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        String studentId = (String) session.getAttribute("studentId");
        if (studentId == null) return "redirect:/login";

        model.addAttribute("allCourses", courseRepo.findAll());
        model.addAttribute("myRecords", recordRepo.findByStudentId(studentId));
        return "dashboard";
    }

    @PostMapping("/register")
    public String registerCourse(@RequestParam Long courseId, HttpSession session, RedirectAttributes attrs) {
        String studentId = (String) session.getAttribute("studentId");
        Map<String, String> cookies = (Map<String, String>) session.getAttribute("hanuCookies");

        try {
            String queueId = regService.register(studentId, courseId, cookies);
            attrs.addFlashAttribute("msg", "Success! ID: " + queueId);
        } catch (Exception e) {
            attrs.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/dashboard";
    }

    @PostMapping("/drop")
    public String dropCourse(@RequestParam Long courseId, HttpSession session) {
        String studentId = (String) session.getAttribute("studentId");
        Map<String, String> cookies = (Map<String, String>) session.getAttribute("hanuCookies");
        regService.drop(studentId, courseId, cookies);
        return "redirect:/dashboard";
    }
}