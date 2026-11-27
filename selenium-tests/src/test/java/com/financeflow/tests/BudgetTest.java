package com.financeflow.tests;

import com.financeflow.base.BaseTest;
import com.financeflow.pages.BudgetsPage;
import com.financeflow.pages.DashboardPage;
import com.financeflow.pages.LoginPage;
import com.financeflow.utils.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.Test;

public class BudgetTest extends BaseTest {

    private BudgetsPage openBudgets() {
        DashboardPage dash = new LoginPage(driver)
                .loginAs(ConfigReader.get("valid.email"), ConfigReader.get("valid.password"));
        dash.isLoaded();
        return dash.openBudgets();
    }

    @Test(groups = {"regression"}, description = "zero limit rejected")
    public void zeroBudgetLimitIsRejected() {
        BudgetsPage page = openBudgets();
        page.setBudget("Shopping", "0");
        Assert.assertTrue(page.error().toLowerCase().contains("limit"));
    }

    @Test(groups = {"regression"}, description = "duplicate budget rejected")
    public void duplicateBudgetIsRejected() {
        BudgetsPage page = openBudgets();
        page.setBudget("Misc", "1500");
        // first call may already exist from an earlier run, so the second must always conflict
        page.setBudget("Misc", "1500");
        Assert.assertTrue(page.error().contains("already exists"));
    }
}
