package com.amazon.framework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WebDriver;

import java.util.List;
import java.util.Optional;

public class SearchResultsPage extends BasePage {
    public SearchResultsPage(WebDriver driver) {
        super(driver);
    }

    public SearchResultsPage filterPriceRange(String min, String max) {
        acceptCookiesIfPresent();
        waitForResults();
        acceptCookiesIfPresent();
        if (tryCustomPriceInputs(min, max)) {
            return this;
        }
        if (tryDynamicPriceBuckets(min, max)) {
            return this;
        }
        throw new IllegalStateException("Price filter inputs not found; page may be blocked by consent or layout changed.");
    }

    public SearchResultsPage openFirstProduct() {
        acceptCookiesIfPresent();
        waitForResults();
        acceptCookiesIfPresent();
        Optional<WebElement> productLink = firstVisible(List.of(
                By.cssSelector("div.s-main-slot [data-component-type='s-search-result'] h2 a"),
                By.cssSelector("div.s-main-slot [data-component-type='s-search-result'] a.a-link-normal.s-no-outline"),
                By.cssSelector("div.s-main-slot [data-component-type='s-search-result'] a.a-link-normal.s-underline-text")
        ));
        if (productLink.isPresent()) {
            productLink.get().click();
            return this;
        }
        throw new IllegalStateException("No product link found in search results; page may be blocked or layout changed.");
        return this;
    }

    private void waitForResults() {
        wait.until(driver -> !driver.findElements(By.cssSelector("div.s-main-slot")).isEmpty());
    }

    private boolean tryCustomPriceInputs(String min, String max) {
        List<By> minSelectors = List.of(
                By.id("low-price"),
                By.name("low-price"),
                By.cssSelector("input[name='low-price']"),
                By.cssSelector("input#low-price")
        );
        List<By> maxSelectors = List.of(
                By.id("high-price"),
                By.name("high-price"),
                By.cssSelector("input[name='high-price']"),
                By.cssSelector("input#high-price")
        );
        Optional<WebElement> minInput = firstVisible(minSelectors);
        Optional<WebElement> maxInput = firstVisible(maxSelectors);
        if (minInput.isEmpty() || maxInput.isEmpty()) {
            return false;
        }
        minInput.get().clear();
        minInput.get().sendKeys(min);
        maxInput.get().clear();
        maxInput.get().sendKeys(max);
        maxInput.get().sendKeys(Keys.ENTER);
        return true;
    }

    private boolean tryDynamicPriceBuckets(String min, String max) {
        List<WebElement> buckets = driver.findElements(By.cssSelector("#filter-p_36 a.s-navigation-item"));
        if (buckets.isEmpty()) {
            return false;
        }
        int minValue = safeParseInt(min);
        int maxValue = safeParseInt(max);
        Optional<WebElement> exactMatch = buckets.stream()
                .filter(bucket -> rangeFromHref(bucket).map(range -> range.contains(minValue, maxValue)).orElse(false))
                .findFirst();
        if (exactMatch.isPresent()) {
            exactMatch.get().click();
            return true;
        }
        Optional<WebElement> containsMax = buckets.stream()
                .filter(bucket -> rangeFromHref(bucket).map(range -> range.containsValue(maxValue)).orElse(false))
                .findFirst();
        if (containsMax.isPresent()) {
            containsMax.get().click();
            return true;
        }
        buckets.get(0).click();
        return true;
    }

    private Optional<WebElement> firstVisible(List<By> selectors) {
        for (By selector : selectors) {
            for (WebElement element : driver.findElements(selector)) {
                if (element.isDisplayed()) {
                    return Optional.of(element);
                }
            }
        }
        return Optional.empty();
    }

    private Optional<PriceRange> rangeFromHref(WebElement element) {
        String href = element.getAttribute("href");
        if (href == null) {
            return Optional.empty();
        }
        int marker = href.indexOf("p_36%3A");
        if (marker < 0) {
            return Optional.empty();
        }
        int start = marker + "p_36%3A".length();
        int end = href.indexOf("&", start);
        if (end < 0) {
            end = href.length();
        }
        String value = href.substring(start, end);
        String[] parts = value.split("-", -1);
        String minPart = parts.length > 0 ? parts[0] : "";
        String maxPart = parts.length > 1 ? parts[1] : "";
        Integer min = minPart.isEmpty() ? null : Integer.parseInt(minPart) / 100;
        Integer max = maxPart.isEmpty() ? null : Integer.parseInt(maxPart) / 100;
        return Optional.of(new PriceRange(min, max));
    }

    private int safeParseInt(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException exception) {
            return 0;
        }
    }

    private static final class PriceRange {
        private final Integer min;
        private final Integer max;

        private PriceRange(Integer min, Integer max) {
            this.min = min;
            this.max = max;
        }

        private boolean contains(int minValue, int maxValue) {
            return containsValue(minValue) && containsValue(maxValue);
        }

        private boolean containsValue(int value) {
            if (min != null && value < min) {
                return false;
            }
            if (max != null && value > max) {
                return false;
            }
            return true;
        }
    }
}
