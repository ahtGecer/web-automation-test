package com.insider.pages;

import com.insider.core.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class QACareersPage extends BasePage {

    private final By seeAllQaJobsButton = By.xpath(
            "//a[contains(.,'See all QA jobs') or contains(.,'See All QA jobs') or contains(.,'See All QA Jobs')]"
    );

    private final By locationFilterSelect2 = By.cssSelector(
            "span.select2-selection--single[aria-labelledby='select2-filter-by-location-container']"
    );

    private final By locationNativeOptions = By.cssSelector("select#filter-by-location option");

    private final By filterByLocationLabel = By.xpath("//*[normalize-space()='Filter by Location']");

    private final By jobListItems = By.cssSelector(
            ".position-list-item, .job-list-item, .position-list-item-wrapper"
    );
    private final By viewRoleButtons = By.xpath(
            "//a[contains(normalize-space(.),'View Role')] | //button[contains(normalize-space(.),'View Role')]"
    );

    public QACareersPage(WebDriver driver) {
        super(driver);
    }

    public QACareersPage clickSeeAllQaJobs() {
        safeClick(seeAllQaJobsButton);
        waits.untilUrlContains("open-positions");

        waitForPageToSettle();

        return this;
    }

    private void scrollToFiltersArea() {
        if (exists(filterByLocationLabel)) {
            scrollIntoView(filterByLocationLabel);
        } else {
            scrollBy(500);
        }
    }

    private void scrollToJobsArea() {
        if (!driver.findElements(jobListItems).isEmpty()) {
            scrollIntoView(jobListItems);
        } else {
            scrollBy(900);
        }
    }

    private void waitForLocationOptionsLoaded() {
        WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(10));
        w.until(d -> {
            List<WebElement> opts = d.findElements(locationNativeOptions);
            if (opts.size() <= 1) return false;

            return opts.stream()
                    .map(o -> o.getText() == null ? "" : o.getText().trim())
                    .anyMatch(t -> !t.equalsIgnoreCase("All") && !t.isBlank());
        });
    }

    public QACareersPage filterByLocation(String location) {
        scrollToFiltersArea();

        waitForPageToSettle();
        waitForLocationOptionsLoaded();

        if (trySelectFromSelect2(locationFilterSelect2, location)) return this;
        waitForPageToSettle();
        waitForLocationOptionsLoaded();

        By fallback = By.xpath(
                "//*[contains(@id,'location') and " +
                        "(contains(@class,'filter') or contains(@class,'select') or contains(@class,'dropdown'))]"
        );
        trySelectFromOpenPositionsDropdown(fallback, location);

        return this;
    }

    private boolean trySelectFromSelect2(By selectionLocator, String optionText) {
        try {
            if (!exists(selectionLocator)) return false;

            safeClick(selectionLocator);

            String cityOnly = optionText.contains(",")
                    ? optionText.split(",")[0].trim()
                    : optionText.trim();


            String turkiyeVariant = optionText.replace("Turkey", "Turkiye");

            List<By> candidates = new ArrayList<>();

            candidates.add(By.xpath("//li[contains(@class,'select2-results__option') and normalize-space()='" + optionText + "']"));
            candidates.add(By.xpath("//li[contains(@class,'select2-results__option') and contains(normalize-space(),'" + optionText + "')]"));

            if (!turkiyeVariant.equals(optionText)) {
                candidates.add(By.xpath("//li[contains(@class,'select2-results__option') and normalize-space()='" + turkiyeVariant + "']"));
                candidates.add(By.xpath("//li[contains(@class,'select2-results__option') and contains(normalize-space(),'" + turkiyeVariant + "')]"));
            }

            if (!cityOnly.equals(optionText)) {
                candidates.add(By.xpath("//li[contains(@class,'select2-results__option') and normalize-space()='" + cityOnly + "']"));
                candidates.add(By.xpath("//li[contains(@class,'select2-results__option') and contains(normalize-space(),'" + cityOnly + "')]"));
            }

            for (By candidate : candidates) {
                if (!driver.findElements(candidate).isEmpty()) {
                    safeClick(candidate);
                    return true;
                }
            }

            return false;

        } catch (Exception e) {
            return false;
        }
    }

    private boolean trySelectFromOpenPositionsDropdown(By dropdown, String optionText) {
        try {
            if (!exists(dropdown)) return false;

            safeClick(dropdown);

            By optionExact = By.xpath(
                    "//*[self::li or self::div or self::span][normalize-space()='" + optionText + "']"
            );
            By optionContains = By.xpath(
                    "//*[self::li or self::div or self::span][contains(normalize-space(),'" + optionText + "')]"
            );

            if (!driver.findElements(optionExact).isEmpty()) {
                safeClick(optionExact);
                return true;
            }
            if (!driver.findElements(optionContains).isEmpty()) {
                safeClick(optionContains);
                return true;
            }

            return false;

        } catch (Exception e) {
            return false;
        }
    }

    public boolean isJobListPresent() {
        scrollToJobsArea();
        return !driver.findElements(jobListItems).isEmpty();
    }

    public List<JobCard> getJobCards() {
        scrollToJobsArea();
        List<WebElement> elements = driver.findElements(jobListItems);

        List<JobCard> cards = new ArrayList<>();
        for (WebElement el : elements) {
            cards.add(JobCard.fromElement(el));
        }
        return cards;
    }

    public LeverPage clickFirstViewRole() {
        scrollToJobsArea();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        wait.until(d -> !d.findElements(jobListItems).isEmpty());

        List<WebElement> items = driver.findElements(jobListItems);
        WebElement first = items.get(0);

        By viewRoleLocator = By.xpath(
                ".//a[contains(.,'View Role')] | .//button[contains(.,'View Role')]"
        );

        try {
            WebElement viewRole = first.findElement(viewRoleLocator);

            wait.until(ExpectedConditions.elementToBeClickable(viewRole));

            pause(300);

            viewRole.click();

            waitForPageToSettle(Duration.ofSeconds(10), Duration.ofMillis(900));

            return new LeverPage(driver);
        } catch (Exception ignored) {
        }

        return new LeverPage(driver);
    }


    public static class JobCard {
        public final String rawText;

        private JobCard(String rawText) {
            this.rawText = rawText == null ? "" : rawText;
        }

        public static JobCard fromElement(WebElement element) {
            return new JobCard(element.getText());
        }
    }
}
