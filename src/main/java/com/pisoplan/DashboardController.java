
package com.pisoplan;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;

@Controller
public class DashboardController {

    private final JdbcTemplate jdbcTemplate;

    public DashboardController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {

        Object userId = session.getAttribute("user_id");

        if (userId == null) {
            return "redirect:/";
        }

        String fullName = (String) session.getAttribute("full_name");

        BigDecimal totalAllowance = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(amount), 0) FROM allowances WHERE user_id = ?",
                BigDecimal.class,
                userId
        );

        BigDecimal totalExpenses = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(amount), 0) FROM expenses WHERE user_id = ?",
                BigDecimal.class,
                userId
        );

        BigDecimal remainingBalance = totalAllowance.subtract(totalExpenses);

        List<Map<String, Object>> recentExpenses = jdbcTemplate.queryForList(
                "SELECT expense_name, amount, category, expense_date, payment_method " +
                "FROM expenses WHERE user_id = ? " +
                "ORDER BY expense_date DESC, id DESC LIMIT 5",
                userId
        );

        model.addAttribute("fullName", fullName);
        model.addAttribute("totalAllowance", totalAllowance);
        model.addAttribute("totalExpenses", totalExpenses);
        model.addAttribute("remainingBalance", remainingBalance);
        model.addAttribute("recentExpenses", recentExpenses);

        return "dashboard";
    }
}
