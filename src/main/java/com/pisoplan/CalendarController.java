
package com.pisoplan;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

@Controller
public class CalendarController {

    private final JdbcTemplate jdbcTemplate;

    public CalendarController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/calendar")
    public String calendar(
            @RequestParam(required = false) String month,
            @RequestParam(required = false) String date,
            HttpSession session,
            Model model) {

        Object userId = session.getAttribute("user_id");

        if (userId == null) {
            return "redirect:/";
        }

        YearMonth selectedMonth;

        try {
            selectedMonth = month == null
                    ? YearMonth.now()
                    : YearMonth.parse(month);
        } catch (Exception e) {
            selectedMonth = YearMonth.now();
        }

        LocalDate selectedDate;

        try {
            selectedDate = date == null
                    ? selectedMonth.atDay(1)
                    : LocalDate.parse(date);
        } catch (Exception e) {
            selectedDate = selectedMonth.atDay(1);
        }

        if (!YearMonth.from(selectedDate).equals(selectedMonth)) {
            selectedDate = selectedMonth.atDay(1);
        }

        LocalDate startDate = selectedMonth.atDay(1);
        LocalDate endDate = selectedMonth.plusMonths(1).atDay(1);

        BigDecimal monthlyTotal = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(amount), 0) FROM expenses " +
                "WHERE user_id = ? AND expense_date >= ? AND expense_date < ?",
                BigDecimal.class,
                userId,
                startDate,
                endDate
        );

        List<Map<String, Object>> monthlyBudgets = jdbcTemplate.queryForList(
                "SELECT id, category, budget_amount, budget_month " +
                "FROM budgets WHERE user_id = ? " +
                "AND budget_month >= ? AND budget_month < ? " +
                "ORDER BY category ASC",
                userId,
                startDate,
                endDate
        );

        List<Integer> expenseDays = jdbcTemplate.queryForList(
                "SELECT DISTINCT DAY(expense_date) FROM expenses " +
                "WHERE user_id = ? AND expense_date >= ? AND expense_date < ?",
                Integer.class,
                userId,
                startDate,
                endDate
        );

        List<Map<String, Object>> expenses = jdbcTemplate.queryForList(
                "SELECT expense_name, amount, category, expense_date, payment_method " +
                "FROM expenses WHERE user_id = ? AND expense_date = ? " +
                "ORDER BY id DESC",
                userId,
                selectedDate
        );

        model.addAttribute("month", selectedMonth.toString());
        model.addAttribute("monthName", selectedMonth.getMonth().toString());
        model.addAttribute("year", selectedMonth.getYear());
        model.addAttribute("selectedDate", selectedDate);
        model.addAttribute("monthlyTotal", monthlyTotal);
        model.addAttribute("monthlyBudgets", monthlyBudgets);
        model.addAttribute("hasBudget", !monthlyBudgets.isEmpty());
        model.addAttribute("expenses", expenses);
        model.addAttribute("expenseDays", expenseDays);
        model.addAttribute("previousMonth", selectedMonth.minusMonths(1));
        model.addAttribute("nextMonth", selectedMonth.plusMonths(1));

        return "calendar";
    }
}
