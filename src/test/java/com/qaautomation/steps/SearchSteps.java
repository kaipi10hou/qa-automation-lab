package com.qaautomation.steps;

import com.qaautomation.pages.SearchPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SearchSteps {

    private final SearchPage searchPage;

    public SearchSteps(SearchPage searchPage) {
        this.searchPage = searchPage;
    }

    @Given("사용자가 검색 페이지에 접속한다")
    public void openSearchPage() {
        searchPage.open();
    }

    @When("사용자가 검색어 {string}을 입력한다")
    public void search(String keyword) {
        searchPage.search(keyword);
    }

    @Then("{string} 검색 결과가 표시된다")
    public void verifySearchResult(String keyword) {

        assertEquals(
                keyword + " 검색 결과",
                searchPage.getResultText()
        );

        assertEquals(
                keyword + " - 검색 결과",
                searchPage.getTitle()
        );
    }
}
