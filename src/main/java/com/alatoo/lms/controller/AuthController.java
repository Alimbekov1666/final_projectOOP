package com.alatoo.lms.controller;

import com.alatoo.lms.config.WebConfig;
import com.alatoo.lms.model.AppUser;
import com.alatoo.lms.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {
    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/")
    public String root(HttpSession session) {
        return "ADMIN".equals(session.getAttribute(WebConfig.SESSION_ROLE)) ? "redirect:/admin" : "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String loginForm() { return "login"; }

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password, HttpSession session) {
        AppUser user = userService.authenticate(username, password);
        session.setAttribute(WebConfig.SESSION_USER, user.getId());
        session.setAttribute(WebConfig.SESSION_ROLE, user.getRole());
        return "redirect:/";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
