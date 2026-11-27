package com.financeflow.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

public class BudgetsPage extends BasePage {

    public BudgetsPage(WebDriver driver) {
        super(driver);
    }

    public BudgetsPage setBudget(String category, String limit) {
        new Select(visible(tid("budget-category"))).selectByVisibleText(category);
        type(tid("budget-limit"), limit);
        click(tid("budget-add-btn"));
        return this;
    }

    public String error() {
        return text(tid("budget-error"));
    }

    public List<WebElement> rows() {
        return driver.findElements(tid("budget-row"));
    }
}
