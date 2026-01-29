package com.amazon.framework.pages;

import org.openqa.selenium.WebDriver;

public class CartPage extends BasePage {
    public CartPage(WebDriver driver) {
        super(driver);
    }

    public String getSubtotal() {
        return find("cart.subtotal").getText();
    }
}
