package com.financeflow.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.math.BigDecimal;

public class DashboardPage extends BasePage {

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    public boolean isLoaded() {
        wait.until(ExpectedConditions.urlContains("/dashboard"));
        return visible(tid("welcome")).isDisplayed();
    }

    public String welcomeText() {
        return text(tid("welcome"));
    }

    // wait until the "-" placeholder is replaced by real numbers
    private BigDecimal money(String testId) {
        wait.until(d -> !d.findElement(tid(testId)).getText().trim().equals("-"));
        String raw = text(tid(testId)).replace(",", "");
        return new BigDecimal(raw);
    }

    public BigDecimal totalIncome()  { return money("total-income"); }
    public BigDecimal totalExpense() { return money("total-expense"); }
    public BigDecimal balance()      { return money("balance"); }

    public LoginPage logout() {
        click(tid("logout-btn"));
        wait.until(ExpectedConditions.urlContains("/login"));
        return new LoginPage(driver);
    }

    public TransactionsPage openTransactions() {
        driver.get(driver.getCurrentUrl().replace("/dashboard", "/transactions"));
        return new TransactionsPage(driver);
    }

    public BudgetsPage openBudgets() {
        driver.get(driver.getCurrentUrl().replace("/dashboard", "/budgets"));
        return new BudgetsPage(driver);
    }
}
