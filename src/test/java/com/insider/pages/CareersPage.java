package com.insider.pages;

import com.insider.core.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CareersPage extends BasePage {

    private final By locationsBlock = By.xpath("//*[self::h2 or self::h3][contains(normalize-space(.),'Locations')]");
    private final By teamsBlock = By.xpath("//*[self::h2 or self::h3][contains(normalize-space(.),'Find your calling')]");
    private final By lifeAtInsiderBlock = By.xpath("//*[self::h2 or self::h3][contains(normalize-space(.),'Life at Insider')]");

    public CareersPage(WebDriver driver) {
        super(driver);
    }

    private boolean isBlockVisible(By locator) {
        try {
            scrollIntoView(locator);
            return $(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isLocationsVisible() {
        return isBlockVisible(locationsBlock);
    }

    public boolean isTeamsVisible() {
        return isBlockVisible(teamsBlock);
    }

    public boolean isLifeAtInsiderVisible() {
        return isBlockVisible(lifeAtInsiderBlock);
    }

    public QACareersPage openQualityAssurancePage() {
        driver.get("https://useinsider.com/careers/quality-assurance/");
        return new QACareersPage(driver);
    }
}
