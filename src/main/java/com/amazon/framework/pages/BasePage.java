package com.amazon.framework.pages;

import com.amazon.framework.core.FrameworkConfig;
import com.amazon.framework.core.LocatorDefinition;
import com.amazon.framework.core.LocatorRepository;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(FrameworkConfig.getTimeoutSeconds()));
    }

    protected WebElement find(String key) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(getBy(key)));
    }

    protected void click(String key) {
        wait.until(ExpectedConditions.elementToBeClickable(getBy(key))).click();
    }

    protected void type(String key, String value) {
        WebElement element = find(key);
        element.clear();
        element.sendKeys(value);
    }

    protected By getBy(String key) {
        LocatorDefinition definition = LocatorRepository.get(key);
        String by = definition.getBy();
        String value = definition.getValue();
        switch (by.toLowerCase()) {
            case "id":
                return By.id(value);
            case "css":
                return By.cssSelector(value);
            case "xpath":
                return By.xpath(value);
            case "name":
                return By.name(value);
            case "class":
                return By.className(value);
            default:
                throw new IllegalArgumentException("Unsupported locator strategy: " + by);
        }
    }

    protected void acceptCookiesIfPresent() {
        By acceptSelector = By.cssSelector(
                "input#sp-cc-accept, input#sp-cc-accept-all, " +
                        "button#sp-cc-accept, button#sp-cc-accept-all, " +
                        "button[name='accept'], input[name='accept']"
        );
        if (clickFirstIfPresent(acceptSelector)) {
            return;
        }
        List<WebElement> iframes = driver.findElements(By.tagName("iframe"));
        for (WebElement iframe : iframes) {
            try {
                driver.switchTo().frame(iframe);
                if (clickFirstIfPresent(acceptSelector)) {
                    driver.switchTo().defaultContent();
                    return;
                }
            } catch (Exception ignored) {
                // Ignore frames we cannot access.
            } finally {
                driver.switchTo().defaultContent();
            }
        }
    }

    private boolean clickFirstIfPresent(By selector) {
        List<WebElement> candidates = driver.findElements(selector);
        if (candidates.isEmpty()) {
            return false;
        }
        try {
            wait.until(ExpectedConditions.elementToBeClickable(candidates.get(0))).click();
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }
}
