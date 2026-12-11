
package com.pisoplan;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

@Controller
public class WeeklyAllowanceController {

    private final JdbcTemplate jdbcTemplate;
    private final WeeklyAllowanceService weeklyAllowanceService;

    public WeeklyAllowanceController(
            JdbcTemplate jdbcTemplate,
            WeeklyAllowanceService weeklyAllowanceService) {
        this.jdbcTemplate = jdbcTemplate;
        this.weeklyAllowanceService = weeklyAllowanceService;
    }

    @GetMapping("/weekly-allowance")
    public String weeklyAllowancePage(HttpSession session, Model model) {

        Object userId = session.getAttribute("user_id");

        if (userId == null) {
            return "redirect:/";
        }

        weeklyAllowanceService.generateDueRequests(userId);

        var settings = jdbcTemplate.query(
                "SELECT weekly_amount, allowance_day, active, next_due_date " +
                "FROM weekly_allowance_settings WHERE user_id = ?",
                (rs, rowNum) -> Map.of(
                        "weekly_amount", rs.getBigDecimal("weekly_amount"),
                        "allowance_day", rs.getInt("allowance_day"),
                        "active", rs.getBoolean("active"),
                        "next_due_date", rs.getDate("next_due_date").toLocalDate()
                ),
                userId
        );

        List<Map<String, Object>> requests = jdbcTemplate.queryForList(
                "SELECT id, scheduled_date, amount, status " +
                "FROM weekly_allowance_requests WHERE user_id = ? " +
                "ORDER BY scheduled_date DESC",
                userId
        );

        model.addAttribute("requests", requests);

        if (!settings.isEmpty()) {
            model.addAttribute("settings", settings.get(0));
            model.addAttribute("hasSettings", true);
        } else {
            model.addAttribute("hasSettings", false);
        }

        return "weekly_allowance";
    }

    @PostMapping("/weekly-allowance/save")
    public String saveWeeklyAllowance(
            @RequestParam("weekly_amount") BigDecimal weeklyAmount,
            @RequestParam("allowance_day") int allowanceDay,
            HttpSession session,
            Model model) {

        Object userId = session.getAttribute("user_id");

        if (userId == null) {
            return "redirect:/";
        }

        if (weeklyAmount.compareTo(BigDecimal.ZERO) <= 0 ||
                allowanceDay < 1 || allowanceDay > 7) {
            model.addAttribute("message", "Please enter a valid amount and day.");
            return "weekly_allowance";
        }

        weeklyAllowanceService.generateDueRequests(userId);

        LocalDate today = LocalDate.now();
        DayOfWeek selectedDay = DayOfWeek.of(allowanceDay);

        LocalDate nextDueDate = today.with(
                TemporalAdjusters.nextOrSame(selectedDay)
        );

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM weekly_allowance_settings WHERE user_id = ?",
                Integer.class,
                userId
        );

        if (count != null && count > 0) {
            jdbcTemplate.update(
                    "UPDATE weekly_allowance_settings " +
                    "SET weekly_amount = ?, allowance_day = ?, active = 1, next_due_date = ? " +
                    "WHERE user_id = ?",
                    weeklyAmount, allowanceDay, nextDueDate, userId
            );
        } else {
            jdbcTemplate.update(
                    "INSERT INTO weekly_allowance_settings " +
                    "(user_id, weekly_amount, allowance_day, next_due_date) " +
                    "VALUES (?, ?, ?, ?)",
                    userId, weeklyAmount, allowanceDay, nextDueDate
            );
        }

        return "redirect:/weekly-allowance";
    }
    
@PostMapping("/weekly-allowance/{id}/accept")
public String acceptWeeklyAllowance(
        @org.springframework.web.bind.annotation.PathVariable("id") int id,
        HttpSession session) {

    Object userId = session.getAttribute("user_id");

    if (userId == null) {
        return "redirect:/";
    }

    weeklyAllowanceService.acceptRequest(id, userId);

    return "redirect:/weekly-allowance";
}

@PostMapping("/weekly-allowance/{id}/skip")
public String skipWeeklyAllowance(
        @org.springframework.web.bind.annotation.PathVariable("id") int id,
        HttpSession session) {

    Object userId = session.getAttribute("user_id");

    if (userId == null) {
        return "redirect:/";
    }

    weeklyAllowanceService.skipRequest(id, userId);

    return "redirect:/weekly-allowance";
}

}
