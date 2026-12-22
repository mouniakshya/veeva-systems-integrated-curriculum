package com.pharmatrack.controller;

import com.pharmatrack.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    @GetMapping("/")
    public String home(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(AuthService.SESSION_USER_KEY) == null) {
            return "redirect:/login.html";
        }
        return "forward:/index.html";
    }

    @GetMapping("/login")
    public String login() {
        return "redirect:/login.html";
    }
}
