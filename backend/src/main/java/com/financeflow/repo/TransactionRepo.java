package com.financeflow.repo;

import com.financeflow.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface TransactionRepo extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUserIdOrderByTxnDateDescIdDesc(Long userId);

    @Query("select coalesce(sum(t.amount),0) from Transaction t where t.userId = ?1 and t.type = ?2 and t.txnDate between ?3 and ?4")
    BigDecimal sumByType(Long userId, String type, LocalDate from, LocalDate to);

    @Query("select coalesce(sum(t.amount),0) from Transaction t where t.userId = ?1 and t.type = 'EXPENSE' and t.category = ?2 and t.txnDate between ?3 and ?4")
    BigDecimal spentInCategory(Long userId, String category, LocalDate from, LocalDate to);
}
