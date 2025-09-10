package org.example;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;
import java.util.Map;

/**
 * Main controller to handle web requests and manage user session information.
 */
@Controller
public class MainController {

    /**
     * Home page - shows login/logout options
     */
    @GetMapping("/")
    public String home(Model model, Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            model.addAttribute("isAuthenticated", true);
            model.addAttribute("user", authentication.getPrincipal());
        } else {
            model.addAttribute("isAuthenticated", false);
        }
        return "home";
    }

    /**
     * Dashboard - protected page for authenticated users
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication, HttpSession session) {
        if (authentication != null && authentication.getPrincipal() instanceof OidcUser) {
            OidcUser user = (OidcUser) authentication.getPrincipal();

            // Add user information to model
            model.addAttribute("user", user);
            model.addAttribute("username", user.getPreferredUsername());
            model.addAttribute("email", user.getEmail());
            model.addAttribute("name", user.getFullName());

            // Store in session for other pages
            session.setAttribute("currentUser", user);
            session.setAttribute("isLoggedIn", true);
        }
        return "dashboard";
    }

    /**
     * Profile page - another protected page
     */
    @GetMapping("/profile")
    public String profile(Model model, HttpSession session) {
        // Check if user is logged in via session
        Boolean isLoggedIn = (Boolean) session.getAttribute("isLoggedIn");
        if (isLoggedIn == null || !isLoggedIn) {
            return "redirect:/";
        }

        // Get user from session
        OidcUser user = (OidcUser) session.getAttribute("currentUser");
        if (user != null) {
            model.addAttribute("user", user);
            model.addAttribute("userAttributes", user.getAttributes());
        }

        return "profile";
    }

    /**
     * API endpoint to check authentication status
     */
    @GetMapping("/api/auth-status")
    public String checkAuthStatus(HttpSession session) {
        Boolean isLoggedIn = (Boolean) session.getAttribute("isLoggedIn");
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        return (isLoggedIn != null && isLoggedIn && auth != null && auth.isAuthenticated())
                ? "authenticated" : "not-authenticated";
    }
}
