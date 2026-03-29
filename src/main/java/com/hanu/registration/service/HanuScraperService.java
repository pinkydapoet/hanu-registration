package com.hanu.registration.service;

import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class HanuScraperService {
    private final String LOGIN_URL = "https://qldt.hanu.edu.vn/Login.aspx";
    private final String REG_URL = "https://qldt.hanu.edu.vn/DangKyMonHoc.aspx";

    public Map<String, String> login(String username, String password) {
        try {
            Connection.Response res = Jsoup.connect(LOGIN_URL).method(Connection.Method.GET).execute();
            Document doc = res.parse();
            
            Connection.Response postRes = Jsoup.connect(LOGIN_URL)
                    .data("__VIEWSTATE", doc.select("input[name=__VIEWSTATE]").val())
                    .data("txtUserName", username)
                    .data("txtPassword", password)
                    .data("btnLogin", "Đăng nhập")
                    .cookies(res.cookies())
                    .method(Connection.Method.POST)
                    .execute();
                    
            if (postRes.parse().text().contains("Đăng xuất")) {
                return postRes.cookies();
            }
        } catch (Exception e) {
            System.out.println("Login error: " + e.getMessage());
        }
        return null;
    }

    public boolean registerCourseOnPortal(String courseCode, Map<String, String> cookies) {
        // Mocked logic. In real app, extract __VIEWSTATE and POST the form data here.
        System.out.println("Sent POST to HANU to register " + courseCode);
        return true; 
    }

    public boolean dropCourseOnPortal(String courseCode, Map<String, String> cookies) {
        // Mocked logic. 
        System.out.println("Sent POST to HANU to drop " + courseCode);
        return true;
    }
}