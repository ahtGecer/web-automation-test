package com.insider.pages;

import com.insider.core.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {

    private static final String URL = "https://useinsider.com/";
    private final By insiderLogo = By.cssSelector("a.navbar-brand, a[href='/']");
    private final By companyMenu = By.xpath("//a[normalize-space()='Company' or contains(.,'Company')]");
    private final By careersLink = By.xpath("//a[contains(@href,'careers') and (normalize-space()='Careers' or contains(.,'Careers'))]");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        driver.get(URL);
        return this;
    }

    public boolean isLoaded() {
        return exists(insiderLogo);
    }

    public CareersPage goToCareersFromMenu() {
        safeClick(companyMenu);
        safeClick(careersLink);
        return new CareersPage(driver);
    }
}
