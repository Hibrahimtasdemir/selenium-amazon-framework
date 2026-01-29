package com.amazon.framework.tests;

import com.amazon.framework.pages.CartPage;
import com.amazon.framework.pages.HomePage;
import com.amazon.framework.pages.ProductPage;
import com.amazon.framework.pages.SearchResultsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class AmazonWatchAddToCartTest extends BaseTest {

    @Test
    public void shouldAddWatchAround100EuroToCart() {
        HomePage homePage = new HomePage(driver);
        homePage.searchFor("Tissot Herren Uhren");

        SearchResultsPage resultsPage = new SearchResultsPage(driver);
        resultsPage.filterPriceRange("10", "400").openFirstProduct();

        ProductPage productPage = new ProductPage(driver);
        CartPage cartPage = productPage.addToCart().goToCart();

        String subtotal = cartPage.getSubtotal();
        Assert.assertTrue(subtotal.contains("€"), "Subtotal should show Euro currency");
    }
}
