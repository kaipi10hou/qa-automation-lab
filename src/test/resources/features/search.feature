Feature: 검색 기능

  Scenario: Selenium 검색
    Given 사용자가 검색 페이지에 접속한다
    When 사용자가 "Selenium"을 검색한다
    Then 검색 결과 페이지가 표시된다