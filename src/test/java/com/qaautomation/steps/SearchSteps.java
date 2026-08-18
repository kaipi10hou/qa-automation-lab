package com.qaautomation.steps;

import com.qaautomation.driver.DriverManager;
import com.qaautomation.pages.SearchPage;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.net.MalformedURLException;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SearchSteps {

    private final DriverManager driverManager;
    private SearchPage searchPage;

    public SearchSteps(DriverManager driverManager) {
        this.driverManager = driverManager;
    }

    @Given("사용자가 검색 페이지에 접속한다")
    public void openSearchPage() throws MalformedURLException {

        System.out.println(
                "START | " + Thread.currentThread().getName()
        );

        searchPage = new SearchPage(driverManager.createDriver());
        searchPage.open();
    }

    @When("사용자가 검색어 {string}을 입력한다")
    public void search(String keyword) {
        getSearchPage().search(keyword);
    }

    @Then("{string} 검색 결과가 표시된다")
    public void verifySearchResult(String keyword) {

        assertEquals(
                keyword + " 검색 결과",
                getSearchPage().getResultText()
        );

        assertEquals(
                keyword + " - 검색 결과",
                getSearchPage().getTitle()
        );
    }

    @After
    public void tearDown() {

        System.out.println(
                "END | " + Thread.currentThread().getName()
        );

        driverManager.quitDriver();
    }

    private SearchPage getSearchPage() {
        if (searchPage == null) {
            throw new IllegalStateException(
                    "검색 페이지가 열리지 않았습니다. Given 단계를 먼저 실행하세요."
            );
        }

        return searchPage;
    }
}
