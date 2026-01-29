package com.amazon.framework.pages;

import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {
    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage searchFor(String query) {
        acceptCookiesIfPresent();
        type("home.searchBox", query);
        click("home.searchButton");
        return this;
    }
}
