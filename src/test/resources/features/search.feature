Feature: 검색 기능

  Scenario: Selenium 검색
    Given 사용자가 검색 페이지에 접속한다
    When 사용자가 검색어 "Selenium"을 입력한다
    Then "Selenium" 검색 결과가 표시된다

  Scenario: Cucumber 검색
    Given 사용자가 검색 페이지에 접속한다
    When 사용자가 검색어 "Cucumber"을 입력한다
    Then "Cucumber" 검색 결과가 표시된다

  Scenario: JUnit 검색
    Given 사용자가 검색 페이지에 접속한다
    When 사용자가 검색어 "JUnit"을 입력한다
    Then "JUnit" 검색 결과가 표시된다

  Scenario: Maven 검색
    Given 사용자가 검색 페이지에 접속한다
    When 사용자가 검색어 "Maven"을 입력한다
    Then "Maven" 검색 결과가 표시된다

  Scenario: 실패 스크린샷 확인
    Given 사용자가 검색 페이지에 접속한다
    When 사용자가 검색어 "검색실패"을 입력한다
    Then "Fail되어야함." 검색 결과가 표시된다
