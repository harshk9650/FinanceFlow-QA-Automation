package com.financeflow.controller;

import com.financeflow.config.AuthStore;
import com.financeflow.dto.Dtos.*;
import com.financeflow.model.Budget;
import com.financeflow.repo.BudgetRepo;
import com.financeflow.repo.TransactionRepo;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Map;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {
    private final BudgetRepo budgets;
    private final TransactionRepo txns;
    private final AuthStore auth;

    public BudgetController(BudgetRepo budgets, TransactionRepo txns, AuthStore auth) {
        this.budgets = budgets;
        this.txns = txns;
        this.auth = auth;
    }

    private static ResponseEntity<Object> err(HttpStatus status, String msg) {
        return ResponseEntity.status(status).body(Map.of("error", msg));
    }

    @GetMapping
    public ResponseEntity<Object> list(@RequestHeader(value = "Authorization", required = false) String h,
                                       @RequestParam String month) {
        Long uid = auth.userIdFor(h);
        if (uid == null) return err(HttpStatus.UNAUTHORIZED, "Unauthorized");
        YearMonth ym;
        try { ym = YearMonth.parse(month); } catch (Exception e) { return err(HttpStatus.BAD_REQUEST, "month must be yyyy-MM"); }
        LocalDate from = ym.atDay(1), to = ym.atEndOfMonth();
        var result = budgets.findByUserIdAndMonth(uid, month).stream().map(b -> {
            var spent = txns.spentInCategory(uid, b.getCategory(), from, to);
            var remaining = b.getLimitAmount().subtract(spent);
            return new BudgetStatus(b.getId(), b.getCategory(), b.getMonth(), b.getLimitAmount(),
                    spent, remaining, remaining.signum() < 0);
        }).toList();
        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<Object> create(@RequestHeader(value = "Authorization", required = false) String h,
                                         @Valid @RequestBody BudgetRequest req) {
        Long uid = auth.userIdFor(h);
        if (uid == null) return err(HttpStatus.UNAUTHORIZED, "Unauthorized");
        if (budgets.findByUserIdAndCategoryAndMonth(uid, req.category(), req.month()).isPresent()) {
            return err(HttpStatus.CONFLICT, "Budget already exists for this category and month");
        }
        Budget b = new Budget();
        b.setUserId(uid);
        b.setCategory(req.category());
        b.setMonth(req.month());
        b.setLimitAmount(req.limitAmount());
        return ResponseEntity.status(HttpStatus.CREATED).body(budgets.save(b));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> delete(@RequestHeader(value = "Authorization", required = false) String h,
                                         @PathVariable Long id) {
        Long uid = auth.userIdFor(h);
        if (uid == null) return err(HttpStatus.UNAUTHORIZED, "Unauthorized");
        var found = budgets.findById(id);
        if (found.isEmpty()) return err(HttpStatus.NOT_FOUND, "Not found");
        if (!found.get().getUserId().equals(uid)) return err(HttpStatus.FORBIDDEN, "Forbidden");
        budgets.delete(found.get());
        return ResponseEntity.noContent().build();
    }
}
