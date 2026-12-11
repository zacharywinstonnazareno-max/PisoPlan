
package com.pisoplan;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WeeklyAllowanceService {

    private final JdbcTemplate jdbcTemplate;

    public WeeklyAllowanceService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public void generateDueRequests(Object userId) {

        List<LocalDate> dueDates = jdbcTemplate.query(
                "SELECT next_due_date FROM weekly_allowance_settings " +
                "WHERE user_id = ? AND active = 1 FOR UPDATE",
                (rs, rowNum) -> rs.getDate("next_due_date").toLocalDate(),
                userId
        );

        if (dueDates.isEmpty()) {
            return;
        }

        LocalDate nextDueDate = dueDates.get(0);
        LocalDate today = LocalDate.now();

        while (!nextDueDate.isAfter(today)) {

            jdbcTemplate.update(
                    "INSERT IGNORE INTO weekly_allowance_requests " +
                    "(user_id, scheduled_date, amount, status) " +
                    "SELECT user_id, ?, weekly_amount, 'PENDING' " +
                    "FROM weekly_allowance_settings " +
                    "WHERE user_id = ? AND active = 1",
                    Date.valueOf(nextDueDate),
                    userId
            );

            nextDueDate = nextDueDate.plusWeeks(1);
        }

        jdbcTemplate.update(
                "UPDATE weekly_allowance_settings SET next_due_date = ? " +
                "WHERE user_id = ?",
                Date.valueOf(nextDueDate),
                userId
        );
    }

    @Transactional
    public boolean acceptRequest(int requestId, Object userId) {

        List<Map<String, Object>> requests = jdbcTemplate.queryForList(
                "SELECT id, amount, scheduled_date, status " +
                "FROM weekly_allowance_requests " +
                "WHERE id = ? AND user_id = ? FOR UPDATE",
                requestId, userId
        );

        if (requests.isEmpty()) {
            return false;
        }

        Map<String, Object> request = requests.get(0);

        if (!"PENDING".equals(request.get("status"))) {
            return false;
        }

        BigDecimal amount = (BigDecimal) request.get("amount");
        LocalDate scheduledDate =
                ((Date) request.get("scheduled_date")).toLocalDate();

        jdbcTemplate.update(
                "INSERT INTO allowances " +
                "(user_id, amount, allowance_type, date_received) " +
                "VALUES (?, ?, 'Weekly', ?)",
                userId, amount, scheduledDate
        );

        Integer allowanceId = jdbcTemplate.queryForObject(
                "SELECT LAST_INSERT_ID()",
                Integer.class
        );

        jdbcTemplate.update(
                "UPDATE weekly_allowance_requests " +
                "SET status = 'ACCEPTED', allowance_id = ?, decided_at = CURRENT_TIMESTAMP " +
                "WHERE id = ? AND user_id = ? AND status = 'PENDING'",
                allowanceId, requestId, userId
        );

        return true;
    }

    @Transactional
    public boolean skipRequest(int requestId, Object userId) {

        int updated = jdbcTemplate.update(
                "UPDATE weekly_allowance_requests " +
                "SET status = 'SKIPPED', decided_at = CURRENT_TIMESTAMP " +
                "WHERE id = ? AND user_id = ? AND status = 'PENDING'",
                requestId, userId
        );

        return updated > 0;
    }
}
