
package com.pisoplan;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

@Controller
public class AllowanceController {

    private final JdbcTemplate jdbcTemplate;

    public AllowanceController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/allowance/add")
    public String addAllowancePage(HttpSession session) {
        if (session.getAttribute("user_id") == null) {
            return "redirect:/";
        }

        return "add_allowance";
    }

    @PostMapping("/allowance/add")
    public String addAllowance(
            @RequestParam("amount") BigDecimal amount,
            @RequestParam("allowance_type") String allowanceType,
            @RequestParam("date_received") String dateReceived,
            HttpSession session,
            Model model) {

        Object userId = session.getAttribute("user_id");

        if (userId == null) {
            return "redirect:/";
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            model.addAttribute("message", "Please enter a valid allowance amount.");
            return "add_allowance";
        }

        jdbcTemplate.update(
                "INSERT INTO allowances (user_id, amount, allowance_type, date_received) VALUES (?, ?, ?, ?)",
                userId,
                amount,
                allowanceType,
                LocalDate.parse(dateReceived)
        );

        return "redirect:/dashboard";
    }
    @GetMapping("/allowances")
public String allowanceHistory(HttpSession session, Model model) {

    Object userId = session.getAttribute("user_id");

    if (userId == null) {
        return "redirect:/";
    }

    var allowances = jdbcTemplate.queryForList(
            "SELECT id, amount, allowance_type, date_received " +
            "FROM allowances WHERE user_id = ? " +
            "ORDER BY date_received DESC, id DESC",
            userId
    );

    model.addAttribute("allowances", allowances);

    return "allowances";
}
@GetMapping("/allowance/edit/{id}")
public String editAllowancePage(
        @PathVariable int id,
        HttpSession session,
        Model model) {

    Object userId = session.getAttribute("user_id");

    if (userId == null) {
        return "redirect:/";
    }

    try {
        var allowance = jdbcTemplate.queryForMap(
                "SELECT * FROM allowances WHERE id = ? AND user_id = ?",
                id, userId
        );

        model.addAttribute("allowance", allowance);
        return "edit_allowance";

    } catch (org.springframework.dao.EmptyResultDataAccessException e) {
        return "redirect:/allowances";
    }
}

@PostMapping("/allowance/edit/{id}")
public String updateAllowance(
        @PathVariable int id,
        @RequestParam("amount") BigDecimal amount,
        @RequestParam("allowance_type") String allowanceType,
        @RequestParam("date_received") String dateReceived,
        HttpSession session) {

    Object userId = session.getAttribute("user_id");

    if (userId == null) {
        return "redirect:/";
    }

    if (amount.compareTo(BigDecimal.ZERO) <= 0) {
        return "redirect:/allowance/edit/" + id;
    }

    jdbcTemplate.update(
            "UPDATE allowances SET amount = ?, allowance_type = ?, date_received = ? WHERE id = ? AND user_id = ?",
            amount,
            allowanceType,
            LocalDate.parse(dateReceived),
            id,
            userId
    );

    return "redirect:/allowances";
}
@PostMapping("/allowance/delete/{id}")
public String deleteAllowance(
        @PathVariable int id,
        HttpSession session) {

    Object userId = session.getAttribute("user_id");

    if (userId == null) {
        return "redirect:/";
    }

    jdbcTemplate.update(
            "DELETE FROM allowances WHERE id = ? AND user_id = ?",
            id,
            userId
    );

    return "redirect:/allowances";
}
}
