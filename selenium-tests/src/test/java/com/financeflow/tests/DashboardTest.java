package com.financeflow.tests;

import com.financeflow.base.BaseTest;
import com.financeflow.pages.DashboardPage;
import com.financeflow.pages.LoginPage;
import com.financeflow.utils.ConfigReader;
import com.financeflow.utils.DbUtil;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

public class DashboardTest extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "totals match DB for current month")
    public void dashboardTotalsMatchDatabase() {
        String email = ConfigReader.get("valid.email");
        DashboardPage dash = new LoginPage(driver).loginAs(email, ConfigReader.get("valid.password"));
        Assert.assertTrue(dash.isLoaded());

        YearMonth ym = YearMonth.from(LocalDate.now());
        String from = ym.atDay(1).toString();
        String to = ym.atEndOfMonth().toString();

        BigDecimal dbIncome = DbUtil.sumByType(email, "INCOME", from, to);
        BigDecimal dbExpense = DbUtil.sumByType(email, "EXPENSE", from, to);

        Assert.assertEquals(dash.totalIncome().compareTo(dbIncome), 0, "Income mismatch UI vs DB");
        Assert.assertEquals(dash.totalExpense().compareTo(dbExpense), 0, "Expense mismatch UI vs DB");
        Assert.assertEquals(dash.balance().compareTo(dbIncome.subtract(dbExpense)), 0, "Balance mismatch");
    }
}
