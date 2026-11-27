package com.financeflow.pages;

import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public DashboardPage loginAs(String email, String password) {
        enterCredentials(email, password);
        return new DashboardPage(driver);
    }

    public LoginPage enterCredentials(String email, String password) {
        type(tid("email"), email);
        type(tid("password"), password);
        click(tid("login-btn"));
        return this;
    }

    public String getError() {
        return text(tid("login-error"));
    }
}
