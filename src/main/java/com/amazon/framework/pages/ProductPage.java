package com.amazon.framework.pages;

import org.openqa.selenium.WebDriver;

public class ProductPage extends BasePage {
    public ProductPage(WebDriver driver) {
        super(driver);
    }

    public ProductPage addToCart() {
        click("product.addToCart");
        return this;
    }

    public CartPage goToCart() {
        click("cart.viewCart");
        return new CartPage(driver);
    }
}
