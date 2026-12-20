package com.alatoo.lms.controller;

import com.alatoo.lms.config.WebConfig;
import com.alatoo.lms.exception.BusinessException;
import com.alatoo.lms.model.AppUser;
import com.alatoo.lms.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@ControllerAdvice
public class GlobalAdvice {
    private final UserService userService;

    public GlobalAdvice(UserService userService) {
        this.userService = userService;
    }

    @ModelAttribute("me")
    public AppUser me(HttpSession session) {
        Long id = (Long) session.getAttribute(WebConfig.SESSION_USER);
        return id == null ? null : userService.get(id);
    }

    @ModelAttribute("now")
    public LocalDateTime now() { return LocalDateTime.now(); }

    /** Business rule violations go back to the previous page with a red message. */
    @ExceptionHandler(BusinessException.class)
    public String onBusinessError(BusinessException ex, HttpServletRequest req, RedirectAttributes ra) {
        ra.addFlashAttribute("error", ex.getMessage());
        String referer = req.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/");
    }
}
