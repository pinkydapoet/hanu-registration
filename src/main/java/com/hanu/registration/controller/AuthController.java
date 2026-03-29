package com.hanu.registration.controller;

import com.hanu.registration.service.HanuScraperService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.Map;

@Controller
public class AuthController {

    @Autowired
    private HanuScraperService scraperService;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String studentId, @RequestParam String password, HttpSession session, Model model) {
        Map<String, String> cookies = scraperService.login(studentId, password);
        
        if (cookies != null) {
            session.setAttribute("studentId", studentId);
            session.setAttribute("hanuCookies", cookies);
            return "redirect:/dashboard";
        }
        
        model.addAttribute("error", "Login failed. Check credentials.");
        return "login";
    }
    
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}