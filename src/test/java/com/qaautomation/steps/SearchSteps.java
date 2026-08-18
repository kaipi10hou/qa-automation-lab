package com.qaautomation.steps;

import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SearchSteps {

    private WebDriver driver;

    @Given("사용자가 검색 페이지에 접속한다")
    public void openSearchPage() {
        driver = new ChromeDriver();
        String path = System.getProperty("user.dir")
                + "/src/test/resources/test-pages/search.html";
        driver.get("file://" + path);

    }

    @When("사용자가 {string}을 검색한다")
    public void search(String keyword) {
        driver.findElement(By.id("searchInput"))
                .sendKeys(keyword);

        driver.findElement(By.id("searchButton"))
                .click();
    }

    @Then("검색 결과 페이지가 표시된다")
    public void verifySearchResult() {
        String title = driver.getTitle();

        assertEquals(
                "Selenium - 검색 결과",
                title
        );
    }

    @After
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}