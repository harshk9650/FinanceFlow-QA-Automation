package com.financeflow.tests;

import com.financeflow.base.BaseTest;
import com.financeflow.pages.DashboardPage;
import com.financeflow.pages.LoginPage;
import com.financeflow.pages.TransactionsPage;
import com.financeflow.utils.ConfigReader;
import com.financeflow.utils.DbUtil;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import java.time.LocalDate;

public class TransactionTest extends BaseTest {
    private static final String PREFIX = "AUTO_";
    private final String email = ConfigReader.get("valid.email");

    private TransactionsPage openTransactions() {
        DashboardPage dash = new LoginPage(driver).loginAs(email, ConfigReader.get("valid.password"));
        dash.isLoaded();
        return dash.openTransactions();
    }

    @AfterClass(alwaysRun = true)
    public void cleanUp() {
        DbUtil.deleteByDescriptionPrefix(PREFIX);
    }

    @Test(groups = {"smoke", "regression"}, description = "add expense and verify in UI + DB")
    public void addExpenseAppearsInUiAndDb() {
        String desc = PREFIX + "expense_" + System.currentTimeMillis();
        TransactionsPage page = openTransactions();
        page.addTransaction("1250.75", "EXPENSE", "Food", desc, LocalDate.now().toString());

        Assert.assertTrue(page.hasRowWithDescription(desc), "Row should show in the table");
        Assert.assertEquals(DbUtil.countByDescription(email, desc), 1, "Exactly one DB row expected");
    }

    @Test(groups = {"regression"}, description = "zero amount rejected")
    public void zeroAmountIsRejected() {
        TransactionsPage page = openTransactions();
        page.addTransaction("0", "EXPENSE", "Food", PREFIX + "zero", LocalDate.now().toString());
        Assert.assertTrue(page.errorMessage().toLowerCase().contains("amount"));
    }

    @Test(groups = {"regression"}, description = "negative amount rejected")
    public void negativeAmountIsRejected() {
        TransactionsPage page = openTransactions();
        page.addTransaction("-50", "EXPENSE", "Food", PREFIX + "neg", LocalDate.now().toString());
        Assert.assertTrue(page.errorMessage().toLowerCase().contains("amount"));
    }

    @Test(groups = {"regression"}, description = "more than 2 decimals rejected")
    public void threeDecimalPlacesAreRejected() {
        TransactionsPage page = openTransactions();
        page.addTransaction("10.555", "EXPENSE", "Food", PREFIX + "round", LocalDate.now().toString());
        Assert.assertTrue(page.errorMessage().toLowerCase().contains("amount"));
    }

    @Test(groups = {"regression"}, description = "delete transaction")
    public void deleteTransactionRemovesRow() {
        String desc = PREFIX + "delete_" + System.currentTimeMillis();
        TransactionsPage page = openTransactions();
        page.addTransaction("99.99", "EXPENSE", "Misc", desc, LocalDate.now().toString());
        Assert.assertTrue(page.hasRowWithDescription(desc));

        page.deleteRowWithDescription(desc);
        Assert.assertEquals(DbUtil.countByDescription(email, desc), 0);
    }
}
