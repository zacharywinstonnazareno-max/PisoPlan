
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
public class ExpenseController {

    private final JdbcTemplate jdbcTemplate;

    public ExpenseController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/expenses/add")
    public String addExpensePage(HttpSession session) {
        if (session.getAttribute("user_id") == null) {
            return "redirect:/";
        }

        return "add_expense";
    }

    @PostMapping("/expenses/add")
    public String addExpense(
            @RequestParam("expense_name") String expenseName,
            @RequestParam("amount") BigDecimal amount,
            @RequestParam("category") String category,
            @RequestParam("expense_date") String expenseDate,
            @RequestParam("payment_method") String paymentMethod,
            HttpSession session,
            Model model) {

        Object userId = session.getAttribute("user_id");

        if (userId == null) {
            return "redirect:/";
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            model.addAttribute("message", "Please enter a valid expense amount.");
            return "add_expense";
            
        }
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

if (amount.compareTo(remainingBalance) > 0) {
    model.addAttribute("message", "Not enough balance! Your remaining balance is ₱"
            + remainingBalance.toPlainString());
    return "add_expense";
}
        jdbcTemplate.update(
                "INSERT INTO expenses (user_id, expense_name, amount, category, expense_date, payment_method) VALUES (?, ?, ?, ?, ?, ?)",
                userId,
                expenseName.trim(),
                amount,
                category,
                LocalDate.parse(expenseDate),
                paymentMethod
        );

        return "redirect:/dashboard";

        
    }


@GetMapping("/expenses")
public String expenseHistory(HttpSession session, Model model) {

    Object userId = session.getAttribute("user_id");

    if (userId == null) {
        return "redirect:/";
    }

    var expenses = jdbcTemplate.queryForList(
            "SELECT id, expense_name, amount, category, expense_date, payment_method " +
            "FROM expenses WHERE user_id = ? " +
            "ORDER BY expense_date DESC, id DESC",
            userId
    );

    BigDecimal totalExpenses = jdbcTemplate.queryForObject(
            "SELECT COALESCE(SUM(amount), 0) FROM expenses WHERE user_id = ?",
            BigDecimal.class,
            userId
    );

    model.addAttribute("expenses", expenses);
    model.addAttribute("totalExpenses", totalExpenses);

    return "expenses";
}

@GetMapping("/expenses/edit/{id}")
public String editExpensePage(
        @PathVariable int id,
        HttpSession session,
        Model model) {
            

    Object userId = session.getAttribute("user_id");

    if (userId == null) {
        return "redirect:/";
    }

    try {
        var expense = jdbcTemplate.queryForMap(
                "SELECT * FROM expenses WHERE id = ? AND user_id = ?",
                id, userId
        );

        model.addAttribute("expense", expense);
        return "edit_expense";

    } catch (org.springframework.dao.EmptyResultDataAccessException e) {
        return "redirect:/expenses";
    }
}

@PostMapping("/expenses/edit/{id}")
public String updateExpense(
        @PathVariable int id,
        @RequestParam("expense_name") String expenseName,
        @RequestParam("amount") BigDecimal amount,
        @RequestParam("category") String category,
        @RequestParam("expense_date") String expenseDate,
        @RequestParam("payment_method") String paymentMethod,
        HttpSession session) {

    Object userId = session.getAttribute("user_id");

    if (userId == null) {
        return "redirect:/";
    }

    if (amount.compareTo(BigDecimal.ZERO) <= 0) {
        return "redirect:/expenses/edit/" + id;
    }

    jdbcTemplate.update(
            "UPDATE expenses SET expense_name = ?, amount = ?, category = ?, expense_date = ?, payment_method = ? WHERE id = ? AND user_id = ?",
            expenseName.trim(),
            amount,
            category,
            LocalDate.parse(expenseDate),
            paymentMethod,
            id,
            userId
    );

    return "redirect:/expenses";
}

@PostMapping("/expenses/delete/{id}")
public String deleteExpense(
        @PathVariable int id,
        HttpSession session) {

    Object userId = session.getAttribute("user_id");

    if (userId == null) {
        return "redirect:/";
    }

    jdbcTemplate.update(
            "DELETE FROM expenses WHERE id = ? AND user_id = ?",
            id,
            userId
    );

    return "redirect:/expenses";
}
}

