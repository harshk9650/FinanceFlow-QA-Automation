package com.financeflow.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

public class TransactionsPage extends BasePage {

    public TransactionsPage(WebDriver driver) {
        super(driver);
    }

    public TransactionsPage addTransaction(String amount, String type, String category, String description, String date) {
        type(tid("txn-amount"), amount);
        new Select(visible(tid("txn-type"))).selectByValue(type);
        new Select(visible(tid("txn-category"))).selectByVisibleText(category);
        type(tid("txn-description"), description);
        // date inputs behave differently across browsers, so set the value through JS
        WebElement dateInput = visible(tid("txn-date"));
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "const el = arguments[0];" +
                "const setter = Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, \"value\").set;" +
                "setter.call(el, arguments[1]);" +
                "el.dispatchEvent(new Event(\"input\", { bubbles: true }));", dateInput, date);
        click(tid("txn-add-btn"));
        return this;
    }

    public boolean hasRowWithDescription(String description) {
        try {
            wait.until(d -> rows().stream().anyMatch(r -> r.getText().contains(description)));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String errorMessage() {
        return text(tid("txn-error"));
    }

    public int rowCount() {
        return rows().size();
    }

    public void deleteRowWithDescription(String description) {
        for (WebElement row : rows()) {
            if (row.getText().contains(description)) {
                row.findElement(By.cssSelector("[data-testid=\"txn-delete-btn\"]")).click();
                wait.until(d -> rows().stream().noneMatch(r -> r.getText().contains(description)));
                return;
            }
        }
        throw new IllegalStateException("No row found with description " + description);
    }

    private List<WebElement> rows() {
        return driver.findElements(tid("txn-row"));
    }
}
