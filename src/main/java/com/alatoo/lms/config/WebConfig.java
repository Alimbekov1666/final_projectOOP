package com.alatoo.lms.config;

import jakarta.servlet.http.HttpSession;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Session-based access control: everything needs a login, /admin/** needs the ADMIN role. */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    public static final String SESSION_USER = "uid";
    public static final String SESSION_ROLE = "role";

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new org.springframework.web.servlet.HandlerInterceptor() {
            @Override
            public boolean preHandle(jakarta.servlet.http.HttpServletRequest req,
                                     jakarta.servlet.http.HttpServletResponse res, Object handler) throws Exception {
                HttpSession session = req.getSession();
                if (session.getAttribute(SESSION_USER) == null) {
                    res.sendRedirect("/login");
                    return false;
                }
                if (req.getRequestURI().startsWith("/admin") && !"ADMIN".equals(session.getAttribute(SESSION_ROLE))) {
                    res.sendRedirect("/dashboard");
                    return false;
                }
                return true;
            }
        }).excludePathPatterns("/login", "/css/**", "/h2-console/**", "/error");
    }
}
