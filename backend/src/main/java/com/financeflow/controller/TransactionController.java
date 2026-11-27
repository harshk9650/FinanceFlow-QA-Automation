package com.financeflow.controller;

import com.financeflow.config.AuthStore;
import com.financeflow.dto.Dtos.TransactionRequest;
import com.financeflow.model.Transaction;
import com.financeflow.repo.TransactionRepo;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private final TransactionRepo repo;
    private final AuthStore auth;

    public TransactionController(TransactionRepo repo, AuthStore auth) {
        this.repo = repo;
        this.auth = auth;
    }

    private static ResponseEntity<Object> err(HttpStatus status, String msg) {
        return ResponseEntity.status(status).body(Map.of("error", msg));
    }

    @GetMapping
    public ResponseEntity<Object> list(@RequestHeader(value = "Authorization", required = false) String h) {
        Long uid = auth.userIdFor(h);
        if (uid == null) return err(HttpStatus.UNAUTHORIZED, "Unauthorized");
        return ResponseEntity.ok(repo.findByUserIdOrderByTxnDateDescIdDesc(uid));
    }

    @PostMapping
    public ResponseEntity<Object> create(@RequestHeader(value = "Authorization", required = false) String h,
                                         @Valid @RequestBody TransactionRequest req) {
        Long uid = auth.userIdFor(h);
        if (uid == null) return err(HttpStatus.UNAUTHORIZED, "Unauthorized");
        Transaction t = new Transaction();
        t.setUserId(uid);
        apply(t, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(t));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Object> update(@RequestHeader(value = "Authorization", required = false) String h,
                                         @PathVariable Long id, @Valid @RequestBody TransactionRequest req) {
        Long uid = auth.userIdFor(h);
        if (uid == null) return err(HttpStatus.UNAUTHORIZED, "Unauthorized");
        var found = repo.findById(id);
        if (found.isEmpty()) return err(HttpStatus.NOT_FOUND, "Not found");
        Transaction t = found.get();
        if (!t.getUserId().equals(uid)) return err(HttpStatus.FORBIDDEN, "Forbidden");
        apply(t, req);
        return ResponseEntity.ok(repo.save(t));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> delete(@RequestHeader(value = "Authorization", required = false) String h,
                                         @PathVariable Long id) {
        Long uid = auth.userIdFor(h);
        if (uid == null) return err(HttpStatus.UNAUTHORIZED, "Unauthorized");
        var found = repo.findById(id);
        if (found.isEmpty()) return err(HttpStatus.NOT_FOUND, "Not found");
        if (!found.get().getUserId().equals(uid)) return err(HttpStatus.FORBIDDEN, "Forbidden");
        repo.delete(found.get());
        return ResponseEntity.noContent().build();
    }

    private void apply(Transaction t, TransactionRequest r) {
        t.setAmount(r.amount());
        t.setType(r.type());
        t.setCategory(r.category());
        t.setDescription(r.description());
        t.setTxnDate(r.txnDate());
    }
}
