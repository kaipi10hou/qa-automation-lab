# QA Automation Lab

로컬에서 시작한 UI 테스트를 **BDD 시나리오 병렬 실행**, **Docker 기반 원격 브라우저 실행**, **책임 분리**, **실패 증적**, **Compose 실행 환경**으로 단계적으로 확장한 QA 자동화 학습 프로젝트입니다.

단순히 테스트를 통과시키는 데서 끝내지 않고, 테스트 시나리오의 재사용성, 실행 시간 단축을 위한 병렬화, 브라우저 실행 환경의 일관성을 차례로 고민하고 적용했습니다.

## 프로젝트 목표

- Gherkin으로 비개발자도 읽을 수 있는 테스트 시나리오 작성
- Cucumber Step Definition과 Selenium을 연결해 실제 브라우저 동작 검증
- JUnit Platform에서 여러 Cucumber 시나리오 병렬 실행
- Docker Selenium과 `RemoteWebDriver`를 활용해 테스트 코드와 브라우저 환경 분리
- 실행 환경 설정을 테스트 로직과 분리해 로컬·Docker·CI 전환 기반 마련
- 시나리오별 WebDriver 생성·조회·종료 정책을 한곳에서 관리
- Page Object Model로 테스트 의도와 UI 구현 세부사항 분리
- Cucumber Hooks로 모든 시나리오의 공통 준비·정리 자동화
- 실패 Screenshot과 HTML·JSON Report로 테스트 결과 추적
- Docker Compose로 Selenium과 테스트 페이지 실행 환경 표준화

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

## 학습 및 개선 과정

### 1. 로컬 HTML로 첫 Cucumber 테스트 구현

`f5b816c` · `learn: create first Cucumber test with local HTML`

- 외부 서비스 상태에 영향을 받지 않는 검색 테스트용 HTML 페이지 제작
- Given–When–Then 형식으로 사용자 행동과 기대 결과 정의
- Cucumber Runner, Step Definition, Selenium WebDriver 연결
- 검색 결과 페이지의 제목을 assertion으로 검증
- `@After` Hook에서 브라우저를 종료해 테스트 간 자원 정리

이 단계에서 **Feature → Step Definition → 브라우저 조작 → 검증**으로 이어지는 BDD UI 테스트의 기본 실행 흐름을 구축했습니다.

### 2. Cucumber 시나리오 병렬 실행

`a5c1a28` · `learn: enable parallel execution for Cucumber scenarios`

- 하나였던 검색 시나리오를 Selenium, Cucumber, JUnit, Maven의 4개 데이터로 확장
- Step 표현식에 `{string}`을 사용해 하나의 구현을 여러 시나리오에서 재사용
- 검색 결과 텍스트와 브라우저 제목을 함께 검증해 assertion 범위 강화
- `junit-platform.properties`에 고정 병렬도 4 설정
- 실행 로그에 스레드 이름을 출력해 병렬 실행 여부를 관찰
- 각 시나리오가 독립된 WebDriver 인스턴스를 갖도록 구성해 상태 공유 방지

병렬화 과정에서는 단순히 설정만 켜는 것이 아니라, **테스트 간 격리와 WebDriver 생명주기 관리가 병렬 실행의 전제**임을 확인했습니다.

### 3. Docker Selenium으로 브라우저 실행 환경 분리

`5f6b04c` · `learn: run cucumber scenarios in parallel with docker selenium`

- 로컬 `ChromeDriver`를 Selenium 서버의 `RemoteWebDriver`로 전환
- 테스트 코드는 `localhost:4444`의 Selenium 서버에 브라우저 세션 요청
- Docker 컨테이너의 Chrome은 `host.docker.internal:8080`을 통해 호스트의 테스트 페이지에 접근
- 시나리오별 원격 브라우저 세션 생성 및 종료 유지

이를 통해 개발 PC의 브라우저 드라이버에 직접 의존하던 구조를 분리하고, **재현 가능한 브라우저 실행 환경으로 확장하는 원리**를 학습했습니다.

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
- Cucumber PicoContainer의 생성자 주입으로 Step과 DriverManager 연결
- 시나리오마다 독립된 DriverManager와 WebDriver를 사용해 병렬 실행 격리 유지
- Driver 생성 전 접근과 중복 생성을 명시적인 예외로 방어
- 종료 시 내부 참조를 먼저 제거해 다음 상태가 남지 않도록 처리
- Driver 조회·종료 생명주기를 단위 테스트로 검증

Step Definition은 브라우저가 어디에서 어떻게 만들어지는지 알 필요 없이 테스트 행동에 집중하고, **Driver 생성 정책과 생명주기 관리 책임은 DriverManager가 전담**하도록 개선했습니다.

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
- `SearchSteps`에서 DriverManager, Driver 생성, 실행 로그, 종료 코드 제거
- `TestHooks`, `SearchPage`가 PicoContainer의 시나리오별 DriverManager를 공유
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
    H --> I[DriverManager]
    H --> J[SearchPage]
    I -->|RemoteWebDriver| E[Docker Selenium]
    J -->|UI 조작 및 상태 조회| E
    O[Docker Compose] --> E
    O --> F[Nginx Test Page]
    E -->|Chrome 접속\nhttp://test-page| F
```

각 시나리오는 PicoContainer가 생성한 별도의 DriverManager와 브라우저 세션을 사용합니다. `@Before` Hook이 세션을 만들고 `@After` Hook이 결과와 관계없이 해당 세션을 종료합니다.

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
    │   ├── runner/RunCucumberTest.java
    │   ├── steps/SearchSteps.java
    │   └── utils/
    │       ├── ScreenshotUtil.java
    │       └── ScreenshotUtilTest.java
    └── resources/
        ├── config/test.properties
        ├── features/search.feature
        ├── junit-platform.properties
        └── test-pages/search.html
```

## 이 프로젝트에서 익힌 점

- 요구사항을 Gherkin 시나리오로 표현하고 Java 코드와 연결하는 방법
- 반복되는 테스트 단계를 파라미터화해 재사용성을 높이는 방법
- 화면 결과와 브라우저 상태를 함께 검증해 테스트 신뢰도를 높이는 방법
- 병렬 테스트에서 공유 상태를 피하고 시나리오별 자원을 독립적으로 관리하는 방법
- 로컬 WebDriver와 RemoteWebDriver의 차이 및 Selenium 원격 세션 생성 흐름
- 호스트와 Docker 컨테이너 사이의 네트워크 경로를 구성하는 방법
- 설정 파일과 시스템 프로퍼티 우선순위를 이용해 환경별 실행값을 관리하는 방법
- Driver 생성·조회·종료 정책을 중앙화하고 시나리오별 상태를 격리하는 방법
- PicoContainer 생성자 주입으로 Cucumber 객체 사이의 의존성을 연결하는 방법
- Page Object로 Locator와 UI 조작을 캡슐화해 변경 영향을 줄이는 방법
- Cucumber Hooks로 공통 준비·정리를 모든 시나리오에 일관되게 적용하는 방법
- 실패 Screenshot을 파일과 Report에 남기고 병렬 실행 증적을 분리하는 방법
- Cucumber HTML·JSON Report로 실행 결과를 사람이 읽는 형태와 기계가 처리하는 형태로 관리하는 방법
- Docker Compose 서비스 DNS, Healthcheck, 볼륨으로 테스트 인프라를 선언하는 방법
- 애플리케이션 설정 변경 없이 실행 시점의 URL만 재정의해 환경을 전환하는 방법
- 작은 단위의 커밋으로 자동화 구조의 변화를 기록하는 방법

## 다음 개선 계획

- 태그 기반 테스트 분류와 선택 실행 지원
- CI 파이프라인에서 병렬 UI 테스트 자동 실행 및 결과 리포트 보관
