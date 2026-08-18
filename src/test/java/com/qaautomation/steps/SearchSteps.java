package com.qaautomation.steps;

import com.qaautomation.config.TestConfig;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URI;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SearchSteps {

    private WebDriver driver;

    @Given("사용자가 검색 페이지에 접속한다")
    public void openSearchPage() throws MalformedURLException {

        System.out.println(
                "START | " + Thread.currentThread().getName()
        );

        ChromeOptions options = createChromeOptions();

        driver = new RemoteWebDriver(
                URI.create(TestConfig.getSeleniumUrl()).toURL(),
                options
        );

        driver.get(searchPageUrl());
    }

    @When("사용자가 검색어 {string}을 입력한다")
    public void search(String keyword) {

        WebElement searchInput =
                driver.findElement(By.id("searchInput"));

        WebElement searchButton =
                driver.findElement(By.id("searchButton"));

        searchInput.sendKeys(keyword);
        searchButton.click();
    }

    @Then("{string} 검색 결과가 표시된다")
    public void verifySearchResult(String keyword) {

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

        if (driver != null) {
            driver.quit();
        }
    }

    private ChromeOptions createChromeOptions() {
        String browser = TestConfig.getBrowser();

        if (!"chrome".equalsIgnoreCase(browser)) {
            throw new IllegalArgumentException(
                    "지원하지 않는 브라우저입니다: " + browser
            );
        }

        return new ChromeOptions();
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
