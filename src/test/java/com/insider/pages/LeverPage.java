package com.insider.pages;

import com.insider.core.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LeverPage extends BasePage {

    private final By leverBrand = By.xpath("//*[contains(.,'Lever') or contains(.,'lever')]");

    public LeverPage(WebDriver driver) {
        super(driver);
    }

    public boolean isLeverApplicationLoaded() {
        boolean urlOk = driver.getCurrentUrl().contains("lever.co");
        boolean brandOk = exists(leverBrand);
        return urlOk || brandOk;
    }
}
