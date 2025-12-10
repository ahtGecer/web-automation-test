package com.insider.tests;

import com.insider.core.BaseTest;
import com.insider.pages.CareersPage;
import com.insider.pages.HomePage;
import com.insider.pages.LeverPage;
import com.insider.pages.QACareersPage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

public class InsiderCareersTest extends BaseTest {

    @Test
    @DisplayName("End to end QA jobs flow")
    public void insiderQaJobsFlow() {
        HomePage homePage = new HomePage(driver).open();
        Assertions.assertTrue(homePage.isLoaded(), "Insider homepage should be opened.");

        CareersPage careersPage = homePage.goToCareersFromMenu();
        Assertions.assertTrue(careersPage.isLocationsVisible(), "Locations block should be visible.");
        Assertions.assertTrue(careersPage.isTeamsVisible(), "Teams block should be visible.");
        Assertions.assertTrue(careersPage.isLifeAtInsiderVisible(), "Life at Insider block should be visible.");

        QACareersPage qaPage = careersPage.openQualityAssurancePage();
        qaPage.clickSeeAllQaJobs()
                .filterByLocation("Istanbul, Turkey");

        Assertions.assertTrue(qaPage.isJobListPresent(), "QA job list should be present after filtering.");

        List<QACareersPage.JobCard> cards = qaPage.getJobCards();
        Assertions.assertFalse(cards.isEmpty(), "Filtered QA job cards should not be empty.");

        LeverPage leverPage = qaPage.clickFirstViewRole();
        Assertions.assertTrue(leverPage.isLeverApplicationLoaded(), "User should be redirected to Lever application form page.");
    }
}
