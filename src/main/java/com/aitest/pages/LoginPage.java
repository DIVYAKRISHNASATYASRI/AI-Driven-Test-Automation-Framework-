package com.aitest.pages;

import com.aitest.config.ConfigManager;
import org.openqa.selenium.By;

/**
 * SauceDemo login page — classic POM example for interviews.
 */
public class LoginPage extends BasePage {

    private final By username = By.id("user-name");
    private final By password = By.id("password");
    private final By loginButton = By.id("login-button");
    private final By errorBanner = By.cssSelector("[data-test='error']");

    public LoginPage open() {
        driver.get(ConfigManager.get("ui.base.url"));
        waitVisible(loginButton);
        return this;
    }

    public InventoryPage loginAs(String user, String pass) {
        type(username, user);
        type(password, pass);
        click(loginButton);
        return new InventoryPage();
    }

    public LoginPage loginExpectingFailure(String user, String pass) {
        type(username, user);
        type(password, pass);
        click(loginButton);
        return this;
    }

    public String getErrorMessage() {
        return textOf(errorBanner);
    }

    public boolean isLoaded() {
        return waitVisible(loginButton).isDisplayed();
    }
}
