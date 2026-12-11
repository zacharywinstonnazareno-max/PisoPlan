
package com.pisoplan;

import java.math.BigDecimal;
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
public class AccountController {

    private final JdbcTemplate jdbcTemplate;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AccountController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/accounts")
    public String accountPage(HttpSession session, Model model) {

        Object userId = session.getAttribute("user_id");

        if (userId == null) {
            return "redirect:/";
        }

        Map<String, Object> user = jdbcTemplate.queryForMap(
                "SELECT full_name, email, created_at FROM users WHERE id = ?",
                userId
        );

        BigDecimal totalAllowances = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(amount), 0) FROM allowances WHERE user_id = ?",
                BigDecimal.class,
                userId
        );

        BigDecimal totalExpenses = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(amount), 0) FROM expenses WHERE user_id = ?",
                BigDecimal.class,
                userId
        );

        model.addAttribute("user", user);
        model.addAttribute("totalAllowances", totalAllowances);
        model.addAttribute("totalExpenses", totalExpenses);

        return "accounts";
    }

@GetMapping("/account/edit")
public String editProfilePage(HttpSession session, Model model) {

    Object userId = session.getAttribute("user_id");

    if (userId == null) {
        return "redirect:/";
    }

    Map<String, Object> user = jdbcTemplate.queryForMap(
            "SELECT full_name, email FROM users WHERE id = ?",
            userId
    );

    model.addAttribute("user", user);

    return "edit_profile";
}

@PostMapping("/account/edit")
public String updateProfile(
        @RequestParam("full_name") String fullName,
        @RequestParam("email") String email,
        HttpSession session,
        Model model) {

    Object userId = session.getAttribute("user_id");

    if (userId == null) {
        return "redirect:/";
    }

    fullName = fullName.trim();
    email = email.trim().toLowerCase();

    Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM users WHERE email = ? AND id <> ?",
            Integer.class,
            email,
            userId
    );

    if (count != null && count > 0) {
        model.addAttribute("message", "Email is already used by another account.");

        Map<String, Object> user = jdbcTemplate.queryForMap(
                "SELECT full_name, email FROM users WHERE id = ?",
                userId
        );

        model.addAttribute("user", user);

        return "edit_profile";
    }

    jdbcTemplate.update(
            "UPDATE users SET full_name = ?, email = ? WHERE id = ?",
            fullName,
            email,
            userId
    );

    session.setAttribute("full_name", fullName);

    return "redirect:/accounts";
}

@GetMapping("/account/password")
public String changePasswordPage(HttpSession session) {

    if (session.getAttribute("user_id") == null) {
        return "redirect:/";
    }

    return "change_password";
}

@PostMapping("/account/password")
public String changePassword(
        @RequestParam("current_password") String currentPassword,
        @RequestParam("new_password") String newPassword,
        @RequestParam("confirm_password") String confirmPassword,
        HttpSession session,
        Model model) {

    Object userId = session.getAttribute("user_id");

    if (userId == null) {
        return "redirect:/";
    }

    String savedPassword = jdbcTemplate.queryForObject(
            "SELECT password FROM users WHERE id = ?",
            String.class,
            userId
    );

    if (!passwordEncoder.matches(currentPassword, savedPassword)) {
        model.addAttribute("message", "Current password is incorrect.");
        return "change_password";
    }

    if (newPassword.length() < 8) {
        model.addAttribute("message", "New password must be at least 8 characters.");
        return "change_password";
    }

    if (!newPassword.equals(confirmPassword)) {
        model.addAttribute("message", "New passwords do not match.");
        return "change_password";
    }

    if (passwordEncoder.matches(newPassword, savedPassword)) {
        model.addAttribute("message", "Please choose a different password.");
        return "change_password";
    }

    jdbcTemplate.update(
            "UPDATE users SET password = ? WHERE id = ?",
            passwordEncoder.encode(newPassword),
            userId
    );

    model.addAttribute("success", "Password successfully changed!");

    return "change_password";
}


}
