package com.qaautomation.pages;

import com.qaautomation.config.TestConfig;
import com.qaautomation.driver.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.net.URI;
import java.util.Objects;

public final class SearchPage {

    private static final String PAGE_PATH = "search.html";
    private static final By SEARCH_INPUT = By.id("searchInput");
    private static final By SEARCH_BUTTON = By.id("searchButton");
    private static final By SEARCH_RESULT = By.id("result");

    private final DriverManager driverManager;

    public SearchPage(DriverManager driverManager) {
        this.driverManager = Objects.requireNonNull(driverManager);
    }

    public void open() {
        driver().get(searchPageUrl());
    }

    public void search(String keyword) {
        WebDriver driver = driver();
        WebElement searchInput = driver.findElement(SEARCH_INPUT);
        WebElement searchButton = driver.findElement(SEARCH_BUTTON);

        searchInput.clear();
        searchInput.sendKeys(keyword);
        searchButton.click();
    }

    public String getResultText() {
        return driver().findElement(SEARCH_RESULT).getText();
    }

    public String getTitle() {
        return driver().getTitle();
    }

    private WebDriver driver() {
        return driverManager.getDriver();
    }

    private String searchPageUrl() {
        String baseUrl = TestConfig.getBaseUrl();
        String normalizedBaseUrl = baseUrl.endsWith("/")
                ? baseUrl
                : baseUrl + "/";

        return URI.create(normalizedBaseUrl)
                .resolve(PAGE_PATH)
                .toString();
    }
}
