# QA Automation Lab

QA 자동화 직군 지원을 준비하면서, 지원 요건에서 부족한 경험을 직접 구현해 보기 위해 만든 학습 프로젝트입니다.

Cucumber와 Selenium을 이용한 기본 UI 테스트에서 시작해 병렬 실행, `RemoteWebDriver`, 테스트 구조 분리, 실패 증적, Docker Compose 환경까지 하나씩 추가했습니다. 완성된 프레임워크를 만드는 것보다, 각 기능이 왜 필요한지 직접 적용하면서 QA 자동화의 실행 구조를 이해하는 것을 목표로 했습니다.

## 실습 내용

- Cucumber + Selenium 기반 BDD UI 테스트
- JUnit Platform 기반 시나리오 병렬 실행
- Docker Selenium + `RemoteWebDriver` 원격 브라우저 실행
- 설정, WebDriver 생명주기, Page Object, Hooks 책임 분리
- 실패 Screenshot 및 Cucumber HTML·JSON Report 생성
- Docker Compose 기반 테스트 실행 환경 구성

## 기술 스택

| 구분 | 기술 | 적용 내용 |
| --- | --- | --- |
| Language | Java 25 | 테스트 코드 및 Step Definition 작성 |
| BDD | Cucumber 7 | Gherkin 시나리오와 테스트 단계 연결 |
| Test Platform | JUnit Platform 6 | Cucumber 엔진 실행 및 Suite 구성 |
| Browser Automation | Selenium 4 | 검색 입력, 클릭, 결과와 문서 제목 검증 |
| Build | Maven | 의존성 및 테스트 실행 관리 |
| Test Environment | Docker Selenium | Chrome 브라우저를 컨테이너 환경에서 원격 실행 |
| Container Orchestration | Docker Compose | Selenium과 테스트 페이지의 실행·상태 관리 |
| Reporting | Cucumber HTML·JSON | 실행 결과와 실패 Screenshot 확인 |

## 진행 과정

### 1. 로컬 HTML로 첫 Cucumber 테스트 구현

`f5b816c` · `learn: create first Cucumber test with local HTML`

- 외부 서비스 상태에 영향을 받지 않는 검색 테스트용 HTML 페이지 제작
- Given–When–Then 형식으로 사용자 행동과 기대 결과 정의
- Cucumber Runner, Step Definition, Selenium WebDriver 연결
- 검색 결과 페이지의 제목을 assertion으로 검증
- `@After` Hook에서 브라우저를 종료해 테스트 간 자원 정리

`Feature → Step Definition → 브라우저 조작 → 검증`으로 이어지는 BDD UI 테스트의 기본 실행 흐름을 구축했습니다.

### 2. Cucumber 시나리오 병렬 실행

`a5c1a28` · `learn: enable parallel execution for Cucumber scenarios`

- 하나였던 검색 시나리오를 Selenium, Cucumber, JUnit, Maven의 4개 데이터로 확장
- Step 표현식에 `{string}`을 사용해 하나의 구현을 여러 시나리오에서 재사용
- 검색 결과 텍스트와 브라우저 제목을 함께 검증해 assertion 범위 강화
- `junit-platform.properties`에 고정 병렬도 4 설정
- 실행 로그에 스레드 이름을 출력해 병렬 실행 여부를 관찰
- 각 시나리오가 독립된 WebDriver 인스턴스를 갖도록 구성해 상태 공유 방지

병렬화 과정에서는 설정뿐 아니라 **테스트 간 격리와 WebDriver 생명주기 관리가 병렬 실행의 전제**임을 확인했습니다.

### 3. Docker Selenium으로 브라우저 실행 환경 분리

`5f6b04c` · `learn: run cucumber scenarios in parallel with docker selenium`

- 로컬 `ChromeDriver`를 Selenium 서버의 `RemoteWebDriver`로 전환
- 테스트 코드는 `localhost:4444`의 Selenium 서버에 브라우저 세션 요청
- Docker 컨테이너의 Chrome은 `host.docker.internal:8080`을 통해 호스트의 테스트 페이지에 접근
- 시나리오별 원격 브라우저 세션 생성 및 종료 유지

개발 PC의 브라우저 드라이버에 직접 의존하던 구조를 분리하고, **재현 가능한 브라우저 실행 환경으로 확장하는 원리**를 학습했습니다.

### 4. 테스트 환경 설정 분리

`d4ba45f` · `learn: separate test environment configuration`

- `test.properties`로 Selenium 주소, 테스트 대상 주소, 브라우저 설정 이동
- `TestConfig`가 클래스패스의 설정 파일을 한 번 로드하고 필수값 검증
- Step Definition에 하드코딩돼 있던 `localhost:4444`, `host.docker.internal:8080` 제거
- Maven 실행 시 `-Dselenium.url`, `-Dbase.url`, `-Dbrowser`로 환경별 값 재정의 가능
- 기본값 로드와 시스템 프로퍼티 우선순위를 단위 테스트로 검증

테스트 행동을 수정하지 않고 실행 환경만 교체할 수 있게 하여, **환경 정보와 테스트 로직의 책임을 분리**했습니다.

### 5. DriverManager로 브라우저 생명주기 분리

`62487da` · `learn: centralize webdriver lifecycle with driver manager`

- `RemoteWebDriver` 생성과 브라우저 옵션 결정을 `DriverManager`로 이동
- Cucumber PicoContainer의 생성자 주입으로 Step과 `DriverManager` 연결
- 시나리오마다 독립된 `DriverManager`와 WebDriver를 사용해 병렬 실행 격리 유지
- Driver 생성 전 접근과 중복 생성을 명시적인 예외로 방어
- 종료 시 내부 참조를 먼저 제거해 다음 상태가 남지 않도록 처리
- Driver 조회·종료 생명주기를 단위 테스트로 검증

Step Definition은 브라우저 생성 방식에서 분리하고, **Driver 생성 정책과 생명주기 관리 책임은 `DriverManager`가 전담**하도록 개선했습니다.

### 6. Page Object Model 적용

`43df2c8` · `learn: separate ui interactions with page object model`

- 검색 페이지의 URL, Element Locator, Selenium 조작을 `SearchPage`로 이동
- Step Definition에서 `By`, `WebElement`, `WebDriver` 의존성 제거
- `search()`, `getResultText()`, `getTitle()`처럼 화면 행동과 상태를 의미 있는 메서드로 표현
- 검증 assertion은 Step에 유지해 화면 조작과 테스트 기대 결과의 책임 구분
- 기존 병렬 Cucumber 시나리오로 리팩터링 전후 동작이 동일함을 회귀 검증

UI의 ID나 조작 방식이 바뀌면 Page Object만 수정하도록 변경해, **테스트의 의도와 화면 구현 세부사항을 분리**했습니다.

### 7. Cucumber Hooks로 공통 준비·정리 분리

`516cf0e` · `learn: manage scenario lifecycle with cucumber hooks`

- `@Before`에서 시나리오별 WebDriver를 자동 생성
- `@After`에서 성공·실패 여부와 관계없이 WebDriver 종료
- 시나리오명, 실행 스레드, 최종 상태를 공통 로그로 출력
- Runner의 glue 범위를 공통 루트 패키지로 확장해 Steps와 Hooks 함께 탐색
- `SearchSteps`에서 `DriverManager`, Driver 생성, 실행 로그, 종료 코드 제거
- `TestHooks`, `SearchPage`가 PicoContainer의 시나리오별 `DriverManager`를 공유
- 기존 4개 시나리오를 병렬 실행해 Driver 격리와 Hook 실행 순서 검증

모든 시나리오에 반복되는 환경 준비와 자원 정리를 Hook으로 옮겨, **Step Definition은 테스트 행동과 검증에만 집중**하도록 개선했습니다.

### 8. 실패 Screenshot 및 Cucumber Report 구축

`f0ab423` · `learn: capture failure screenshots and generate cucumber reports`

- 실패한 시나리오에서만 브라우저 Screenshot을 PNG 파일로 저장
- Screenshot을 Cucumber Scenario에 첨부해 HTML Report에서도 확인 가능
- 시나리오명, 밀리초 시각, UUID를 조합해 병렬 실행 중 파일명 충돌 방지
- Screenshot 처리 중 문제가 생겨도 `finally`에서 WebDriver가 항상 종료되도록 구성
- 실행마다 Cucumber HTML·JSON Report 자동 생성
- Screenshot 저장과 미지원 Driver 예외 처리를 단위 테스트로 검증
- 임시 실패 시나리오를 실행해 PNG 저장, Report 첨부, 실패 후 Driver 종료까지 확인

CI처럼 브라우저를 직접 볼 수 없는 환경에서도 실패 당시 화면과 Step 오류를 함께 확인할 수 있어, **테스트 실패 원인을 추적할 수 있는 증적 체계**를 마련했습니다.

### 9. Docker Compose로 실행 환경 표준화

`a1eef36` · `learn: standardize test infrastructure with docker compose`

- Selenium과 Nginx 테스트 페이지 서버를 `compose.yaml`로 통합
- 두 이미지의 digest를 고정해 같은 컨테이너 이미지 재사용
- Healthcheck와 `docker compose up --wait`로 준비 완료 후 테스트 실행
- Compose 내부 DNS인 `test-page`로 브라우저와 테스트 페이지 연결
- Selenium 최대 세션을 병렬도와 같은 4개로 설정
- 테스트 페이지 소스를 Nginx 컨테이너에 읽기 전용으로 마운트
- 환경변수로 4444, 8080, 7900 호스트 포트를 변경할 수 있게 구성
- Config 단위 테스트가 실행 시 URL 재정의 값을 저장·복원하도록 격리
- 기존 수동 환경과 다른 포트로 Compose를 기동해 병렬 E2E와 서비스 상태 검증

브라우저와 테스트 페이지를 각각 수동 실행하던 절차를 선언형 구성으로 바꿔, **로컬과 CI에서 동일한 테스트 인프라를 재현할 기반**을 마련했습니다.

## 실행 구조

```mermaid
flowchart LR
    A[Maven Test] --> B[JUnit Platform]
    B --> C[Cucumber Scenarios]
    C -->|4개 병렬 실행| K[TestHooks @Before]
    K -->|Driver 생성| I[DriverManager]
    K --> D[Step Definitions]
    D --> J[SearchPage]
    D --> L[TestHooks @After]
    L -->|실패 시| M[ScreenshotUtil]
    M --> N[PNG + Report 첨부]
    L -->|Driver 종료| I
    G[test.properties] --> H[TestConfig]
    H --> I
    H --> J
    I -->|RemoteWebDriver| E[Docker Selenium]
    J -->|UI 조작 및 상태 조회| E
    O[Docker Compose] --> E
    O --> F[Nginx Test Page]
    E -->|Chrome 접속<br/>http://test-page| F
```

각 시나리오는 PicoContainer가 생성한 별도의 `DriverManager`와 브라우저 세션을 사용합니다. `@Before` Hook이 세션을 만들고 `@After` Hook이 결과와 관계없이 해당 세션을 종료합니다.

## 테스트 시나리오

```gherkin
Scenario: Selenium 검색
  Given 사용자가 검색 페이지에 접속한다
  When 사용자가 검색어 "Selenium"을 입력한다
  Then "Selenium" 검색 결과가 표시된다
```

동일한 Step Definition을 재사용해 총 4개의 검색어를 검증합니다.

- Selenium
- Cucumber
- JUnit
- Maven

각 시나리오에서는 다음 두 결과를 확인합니다.

1. 화면의 검색 결과가 `{검색어} 검색 결과`인지
2. 브라우저 제목이 `{검색어} - 검색 결과`인지

## 검증 결과

| 검증 범위 | 확인 결과 |
| --- | --- |
| 병렬 E2E | Cucumber 검색 시나리오 4개 병렬 통과 |
| 단위 테스트 | 설정 2개, Driver 생명주기 4개, Screenshot 2개 통과 |
| 전체 테스트 | E2E와 단위 테스트를 합쳐 총 12개 통과 |
| 실패 증적 | 임시 실패 시나리오로 PNG 저장과 HTML Report 첨부 확인 |
| Compose 환경 | Selenium·테스트 페이지 Healthcheck와 최대 세션 4개 확인 |

## 실행 방법

### 사전 준비

- Java 25
- Maven
- Docker

### 1. 테스트 인프라 실행

프로젝트 루트에서 Selenium과 테스트 페이지를 함께 실행합니다.

```bash
docker compose up -d --wait
```

실행 후 다음 주소에서 상태를 확인할 수 있습니다.

- Selenium Grid: `http://localhost:4444`
- Chrome noVNC: `http://localhost:7900`
- 테스트 페이지: `http://localhost:8080/search.html`

### 2. 테스트 실행

Docker 내부의 Chrome이 Compose 서비스명으로 테스트 페이지에 접근하도록 `base.url`을 덮어씁니다.

```bash
mvn test -Dbase.url=http://test-page
```

실행 로그의 `START`, `END`, 스레드 이름으로 각 시나리오의 병렬 실행을 확인할 수 있습니다.

### 3. 테스트 인프라 종료

```bash
docker compose down
```

기본 포트를 이미 사용 중이라면 호스트에 공개되는 포트만 변경할 수 있습니다.

```bash
TEST_PAGE_PORT=8081 \
SELENIUM_PORT=4445 \
NOVNC_PORT=7901 \
docker compose up -d --wait
```

이 경우 테스트 코드가 접속하는 Selenium 주소도 함께 변경합니다.

```bash
mvn test \
  -Dselenium.url=http://localhost:4445 \
  -Dbase.url=http://test-page
```

### 실행 결과 확인

```text
target/
├── screenshots/                    # 실패 시나리오의 PNG
└── cucumber-reports/
    ├── cucumber.html               # 사람이 확인하는 실행 결과
    └── cucumber.json               # CI·외부 도구 연동용 데이터
```

Screenshot 파일은 시나리오명과 고유 식별자를 포함하므로 병렬 실행에서도 서로 덮어쓰지 않습니다.

## 프로젝트 구조

```text
qa-automation-lab/
├── compose.yaml
├── pom.xml
└── src/test/
    ├── java/com/qaautomation/
    │   ├── config/
    │   │   ├── TestConfig.java
    │   │   └── TestConfigTest.java
    │   ├── driver/
    │   │   ├── DriverManager.java
    │   │   └── DriverManagerTest.java
    │   ├── hooks/
    │   │   └── TestHooks.java
    │   ├── pages/
    │   │   └── SearchPage.java
    │   ├── runner/
    │   │   └── RunCucumberTest.java
    │   ├── steps/
    │   │   └── SearchSteps.java
    │   └── utils/
    │       ├── ScreenshotUtil.java
    │       └── ScreenshotUtilTest.java
    └── resources/
        ├── config/
        │   └── test.properties
        ├── features/
        │   └── search.feature
        ├── test-pages/
        │   └── search.html
        └── junit-platform.properties
```

## 실습을 통해 확인한 내용

병렬 UI 테스트에서는 병렬 실행 옵션 자체보다 시나리오별 Driver 격리, 공통 준비·정리, 실패 시 자원 회수가 더 중요했습니다. 설정, Driver, Page Object, Hooks로 책임을 나누면서 각 코드가 왜 존재하는지 설명할 수 있는 구조를 만들었습니다.

Docker Compose를 적용하면서는 테스트 코드뿐 아니라 브라우저, 테스트 페이지, 네트워크, 준비 상태까지 함께 관리해야 실행 환경을 재현할 수 있다는 점을 확인했습니다. 또한 실패 Screenshot과 Report를 남겨, 테스트 실행뿐 아니라 실패 분석까지 자동화 범위에 포함했습니다.

## 다음 실습

- 태그 기반 테스트 분류와 선택 실행 지원
- CI 파이프라인에서 병렬 UI 테스트 자동 실행
- 실패 Screenshot과 Cucumber Report를 CI 결과물로 보관
