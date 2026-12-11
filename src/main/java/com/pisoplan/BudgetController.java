
package com.pisoplan;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

@Controller
public class BudgetController {

    private final JdbcTemplate jdbcTemplate;

    public BudgetController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/budget")
    public String budgetPage(HttpSession session, Model model) {

        Object userId = session.getAttribute("user_id");

        if (userId == null) {
            return "redirect:/";
        }

        List<Map<String, Object>> budgets = jdbcTemplate.queryForList(
                "SELECT id, category, budget_amount, budget_month " +
                "FROM budgets WHERE user_id = ? " +
                "ORDER BY budget_month DESC, category ASC",
                userId
        );

        model.addAttribute("budgets", budgets);

        return "budget";
    }

    @GetMapping("/budget/set")
    public String setBudgetPage(HttpSession session) {

        if (session.getAttribute("user_id") == null) {
            return "redirect:/";
        }

        return "set_budget";
    }

    @PostMapping("/budget/set")
    public String saveBudget(
            @RequestParam("category") String category,
            @RequestParam("budget_amount") BigDecimal budgetAmount,
            @RequestParam("budget_month") String budgetMonth,
            HttpSession session,
            Model model) {

        Object userId = session.getAttribute("user_id");

        if (userId == null) {
            return "redirect:/";
        }

        if (budgetAmount.compareTo(BigDecimal.ZERO) <= 0) {
            model.addAttribute("message", "Please enter a valid budget amount.");
            return "set_budget";
        }

        jdbcTemplate.update(
                "INSERT INTO budgets (user_id, category, budget_amount, budget_month) VALUES (?, ?, ?, ?)",
                userId,
                category,
                budgetAmount,
                YearMonth.parse(budgetMonth).atDay(1)
        );

        return "redirect:/budget";
    }

    @GetMapping("/budget/edit/{id}")
    public String editBudgetPage(
            @PathVariable int id,
            HttpSession session,
            Model model) {

        Object userId = session.getAttribute("user_id");

        if (userId == null) {
            return "redirect:/";
        }

        try {
            Map<String, Object> budget = jdbcTemplate.queryForMap(
                    "SELECT id, category, budget_amount, budget_month " +
                    "FROM budgets WHERE id = ? AND user_id = ?",
                    id,
                    userId
            );

            Object monthValue = budget.get("budget_month");
            String budgetMonth = monthValue.toString().substring(0, 7);

            model.addAttribute("budget", budget);
            model.addAttribute("budgetMonth", budgetMonth);

            return "edit_budget";

        } catch (org.springframework.dao.EmptyResultDataAccessException e) {
            return "redirect:/budget";
        }
    }

    @PostMapping("/budget/edit/{id}")
    public String updateBudget(
            @PathVariable int id,
            @RequestParam("category") String category,
            @RequestParam("budget_amount") BigDecimal budgetAmount,
            @RequestParam("budget_month") String budgetMonth,
            HttpSession session,
            Model model) {

        Object userId = session.getAttribute("user_id");

        if (userId == null) {
            return "redirect:/";
        }

        if (budgetAmount.compareTo(BigDecimal.ZERO) <= 0) {
            model.addAttribute("message", "Please enter a valid budget amount.");
            return "redirect:/budget/edit/" + id;
        }

        jdbcTemplate.update(
                "UPDATE budgets SET category = ?, budget_amount = ?, budget_month = ? " +
                "WHERE id = ? AND user_id = ?",
                category,
                budgetAmount,
                YearMonth.parse(budgetMonth).atDay(1),
                id,
                userId
        );

        return "redirect:/budget";
    }

    @PostMapping("/budget/delete/{id}")
    public String deleteBudget(
            @PathVariable int id,
            HttpSession session) {

        Object userId = session.getAttribute("user_id");

        if (userId == null) {
            return "redirect:/";
        }

        jdbcTemplate.update(
                "DELETE FROM budgets WHERE id = ? AND user_id = ?",
                id,
                userId
        );

        return "redirect:/budget";
    }
}
