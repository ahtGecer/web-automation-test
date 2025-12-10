package com.insider.core;

import com.insider.utils.Waits;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public abstract class BasePage {

    protected final WebDriver driver;
    protected final Waits waits;
    protected final Actions actions;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.waits = new Waits(driver, 20);
        this.actions = new Actions(driver);
    }

    protected WebElement $(By locator) {
        return waits.visible(locator);
    }

    protected WebElement clickable(By locator) {
        return waits.clickable(locator);
    }

    protected boolean exists(By locator) {
        return waits.presence(locator);
    }

    protected void waitForPageToSettle(Duration timeout, Duration quietPeriod) {
        waitForDocumentReady(10);
        waitForNetworkQuiet(timeout, quietPeriod);
    }

    protected void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    protected void safeClick(By locator) {
        scrollIntoView(locator);

        try {
            clickable(locator).click();
            return;
        } catch (StaleElementReferenceException e) {
        } catch (ElementNotInteractableException e) {
        }

        try {
            WebElement el = clickable(locator);
            actions.moveToElement(el)
                    .pause(Duration.ofMillis(120))
                    .click()
                    .perform();
            return;
        } catch (Exception ignored) {}

        try {
            WebElement el = driver.findElement(locator);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        } catch (Exception ignored) {}
    }

    protected void scrollIntoView(By locator) {
        try {
            WebElement el = driver.findElement(locator);
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block:'center', inline:'nearest'});", el
            );
        } catch (Exception ignored) {}
    }

    protected void scrollBy(int pixels) {
        try {
            ((JavascriptExecutor) driver).executeScript("window.scrollBy(0, arguments[0]);", pixels);
        } catch (Exception ignored) {}
    }

    protected void waitForDocumentReady(int timeoutSec) {
        new WebDriverWait(driver, Duration.ofSeconds(timeoutSec))
                .until(d -> {
                    try {
                        Object state = ((JavascriptExecutor) d)
                                .executeScript("return document.readyState");
                        return "complete".equals(state);
                    } catch (Exception e) {
                        return true; // çok nadir edge case
                    }
                });
    }

    private long getResourceCount() {
        try {
            Object r = ((JavascriptExecutor) driver).executeScript(
                    "return (window.performance && performance.getEntriesByType) " +
                            "? performance.getEntriesByType('resource').length : 0;"
            );
            if (r instanceof Long) return (Long) r;
            if (r instanceof Number) return ((Number) r).longValue();
        } catch (Exception ignored) {}
        return 0;
    }

    protected void waitForNetworkQuiet(Duration timeout, Duration quietPeriod) {
        long end = System.currentTimeMillis() + timeout.toMillis();

        long lastCount = getResourceCount();
        long lastChange = System.currentTimeMillis();

        while (System.currentTimeMillis() < end) {
            long nowCount = getResourceCount();

            if (nowCount != lastCount) {
                lastCount = nowCount;
                lastChange = System.currentTimeMillis();
            }

            if (System.currentTimeMillis() - lastChange >= quietPeriod.toMillis()) {
                return;
            }

            pause(200);
        }
    }

    protected void waitForPageToSettle() {
        waitForDocumentReady(10);
        waitForNetworkQuiet(Duration.ofSeconds(10), Duration.ofMillis(900));
    }
}
