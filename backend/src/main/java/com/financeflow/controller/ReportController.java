package com.financeflow.controller;

import com.financeflow.config.AuthStore;
import com.financeflow.dto.Dtos.Summary;
import com.financeflow.repo.TransactionRepo;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final TransactionRepo txns;
    private final AuthStore auth;

    public ReportController(TransactionRepo txns, AuthStore auth) {
        this.txns = txns;
        this.auth = auth;
    }

    @GetMapping("/summary")
    public ResponseEntity<Object> summary(@RequestHeader(value = "Authorization", required = false) String h,
                                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        Long uid = auth.userIdFor(h);
        if (uid == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        if (to.isBefore(from)) return ResponseEntity.badRequest().body(Map.of("error", "'to' must not be before 'from'"));
        BigDecimal income = txns.sumByType(uid, "INCOME", from, to);
        BigDecimal expense = txns.sumByType(uid, "EXPENSE", from, to);
        return ResponseEntity.ok(new Summary(from, to, income, expense, income.subtract(expense)));
    }
}
