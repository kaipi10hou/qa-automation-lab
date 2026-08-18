package com.qaautomation.steps;

import com.qaautomation.config.TestConfig;
import com.qaautomation.driver.DriverManager;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.net.MalformedURLException;
import java.net.URI;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SearchSteps {

    private final DriverManager driverManager;

    public SearchSteps(DriverManager driverManager) {
        this.driverManager = driverManager;
    }

    @Given("사용자가 검색 페이지에 접속한다")
    public void openSearchPage() throws MalformedURLException {

        System.out.println(
                "START | " + Thread.currentThread().getName()
        );

        WebDriver driver = driverManager.createDriver();
        driver.get(searchPageUrl());
    }

    @When("사용자가 검색어 {string}을 입력한다")
    public void search(String keyword) {

        WebDriver driver = driverManager.getDriver();

        WebElement searchInput =
                driver.findElement(By.id("searchInput"));

        WebElement searchButton =
                driver.findElement(By.id("searchButton"));

        searchInput.sendKeys(keyword);
        searchButton.click();
    }

    @Then("{string} 검색 결과가 표시된다")
    public void verifySearchResult(String keyword) {

        WebDriver driver = driverManager.getDriver();

        WebElement result =
                driver.findElement(By.id("result"));

        assertEquals(
                keyword + " 검색 결과",
                result.getText()
        );

        assertEquals(
                keyword + " - 검색 결과",
                driver.getTitle()
        );
    }

    @After
    public void tearDown() {

        System.out.println(
                "END | " + Thread.currentThread().getName()
        );

        driverManager.quitDriver();
    }

    private String searchPageUrl() {
        String baseUrl = TestConfig.getBaseUrl();
        String normalizedBaseUrl = baseUrl.endsWith("/")
                ? baseUrl
                : baseUrl + "/";

        return URI.create(normalizedBaseUrl)
                .resolve("search.html")
                .toString();
    }
}
