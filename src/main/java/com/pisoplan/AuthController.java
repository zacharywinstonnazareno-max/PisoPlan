
package com.pisoplan;

import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    private final JdbcTemplate jdbcTemplate;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(
            @RequestParam("full_name") String fullName,
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            @RequestParam("confirm_password") String confirmPassword,
            Model model) {

        fullName = fullName.trim();
        email = email.trim().toLowerCase();

        if (!password.equals(confirmPassword)) {
            model.addAttribute("message", "Passwords do not match.");
            return "register";
        }

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE email = ?",
                Integer.class,
                email
        );

        if (count != null && count > 0) {
            model.addAttribute("message", "Email is already registered.");
            return "register";
        }

        String hashedPassword = passwordEncoder.encode(password);

        jdbcTemplate.update(
                "INSERT INTO users (full_name, email, password) VALUES (?, ?, ?)",
                fullName,
                email,
                hashedPassword
        );

        return "redirect:/";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            HttpSession session,
            Model model) {

        email = email.trim().toLowerCase();

        try {
            Map<String, Object> user = jdbcTemplate.queryForMap(
                    "SELECT id, full_name, password FROM users WHERE email = ?",
                    email
            );

            String savedPassword = (String) user.get("password");

            if (passwordEncoder.matches(password, savedPassword)) {
                session.setAttribute("user_id", user.get("id"));
                session.setAttribute("full_name", user.get("full_name"));

                return "redirect:/dashboard";
            }

            model.addAttribute("message", "Incorrect email or password.");
            return "index";

        } catch (org.springframework.dao.EmptyResultDataAccessException e) {
            model.addAttribute("message", "Account not found.");
            return "index";
        }
    }


@GetMapping("/logout")
public String logout(HttpSession session) {

    session.invalidate();

    return "redirect:/";
}

}
