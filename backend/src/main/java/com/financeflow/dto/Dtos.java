package com.financeflow.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class Dtos {
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record RegisterRequest(@NotBlank String name, @NotBlank @Email String email,
                                  @NotBlank @Size(min = 8) String password) {}
    public record AuthResponse(String token, String name, String email) {}

    public record TransactionRequest(
            @NotNull @DecimalMin(value = "0.01") @Digits(integer = 10, fraction = 2) BigDecimal amount,
            @NotBlank @Pattern(regexp = "INCOME|EXPENSE") String type,
            @NotBlank String category,
            @Size(max = 200) String description,
            @NotNull LocalDate txnDate) {}

    public record BudgetRequest(@NotBlank String category,
                                @NotBlank @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])") String month,
                                @NotNull @DecimalMin("0.01") BigDecimal limitAmount) {}

    public record BudgetStatus(Long id, String category, String month, BigDecimal limitAmount,
                               BigDecimal spent, BigDecimal remaining, boolean exceeded) {}

    public record Summary(LocalDate from, LocalDate to, BigDecimal totalIncome,
                          BigDecimal totalExpense, BigDecimal balance) {}
}
