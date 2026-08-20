# QA Automation Lab

QA 자동화의 실행 구조를 직접 구현하고, 테스트 실패 분석까지 로컬 LLM으로 확장한 학습 프로젝트입니다.

## 무엇을 학습했고, 무엇을 구현했는가

| 학습 목표 | 구현 내용 |
| --- | --- |
| BDD 기반 UI 테스트 흐름 | Cucumber의 Given–When–Then을 Selenium 동작과 검증 코드에 연결 |
| 병렬 테스트의 격리와 생명주기 | JUnit Platform으로 시나리오 4개 병렬 실행, 시나리오별 WebDriver 분리, Hooks에서 생성·종료 |
| 유지보수 가능한 테스트 구조 | 설정, DriverManager, Page Object, Step Definition, Hooks의 책임 분리 |
| 재현 가능한 실행 환경 | Docker Compose로 Selenium과 테스트 페이지를 구성하고 `RemoteWebDriver`로 실행 |
| 실패 증적 자동 수집 | 실패 Screenshot, Step, Exception, Stack trace, DOM과 Cucumber HTML·JSON Report 저장 |
| AX 기반 실패 분석 | Ollama의 Gemma 3 4B가 실패 Context를 분석해 원인·분류·확인 방법을 Markdown으로 생성 |

## AX를 적용한 이유

기존 자동화는 테스트를 반복 실행하지만, 실패 원인은 사람이 직접 확인해야 합니다.
이 프로젝트에서는 그 반복 분석을 줄이기 위해 다음 흐름을 만들었습니다.

```mermaid
flowchart LR
    A[Cucumber 테스트] --> B[Selenium 실행]
    B -->|실패| C[Step · Exception · Screenshot · DOM 수집]
    C --> D[Ollama Chat API]
    D --> E[Gemma 3 4B 분석]
    E --> F[AI Failure Analysis Report]
```

AI는 실패 원인과 확인 후보만 제안합니다. 테스트 결과나 기대값을 바꾸지 않으며,
Ollama 호출에 실패해도 원래 테스트 결과와 증적은 그대로 남깁니다.

## 기술 스택

- Java 25, Maven
- Cucumber 7, JUnit Platform 6
- Selenium 4, Docker Selenium, Docker Compose
- Ollama, Gemma 3 4B

## 실행 방법

사전 준비: Java 25, Maven, Docker, Ollama

```bash
# 최초 1회
ollama pull gemma3:4b

# Selenium과 테스트 페이지 실행
docker compose up -d --wait

# 테스트 실행
mvn test -Dbase.url=http://test-page

# 테스트 환경 종료
docker compose down
```

Ollama 앱이 실행 중이 아니면 별도 터미널에서 `ollama serve`를 먼저 실행합니다.
기본 모델과 주소는 `OLLAMA_MODEL`, `OLLAMA_URL`로 변경할 수 있습니다.

`search.feature`에는 실패 증적과 AI 분석을 확인하기 위한 의도적인 실패 시나리오가 1개 있습니다.
따라서 전체 실행은 정상 시나리오 4개가 통과해도 마지막에 `BUILD FAILURE`로 끝나는 것이 정상입니다.

## 결과 확인

```text
target/
├── screenshots/             # 실패 화면
├── ai-analysis/             # 실패 Context와 로컬 LLM 분석 결과
└── cucumber-reports/
    ├── cucumber.html
    └── cucumber.json
```

| 검증 항목 | 결과 |
| --- | --- |
| 병렬 E2E | 정상 검색 시나리오 4개 통과 |
| 단위 테스트 | 설정·Driver·Screenshot·AX 저장소·Report 테스트 10개 통과 |
| 실패 처리 | 의도적 실패 1개에서 Screenshot과 AI 분석 Report 생성 |
| 장애 대응 | WebDriver 또는 Ollama 연결 실패도 Context와 분석 상태로 기록 |

## 프로젝트 구조

```text
src/test/java/com/qaautomation/
├── ax/       # 실패 수집, Ollama 분석, Markdown Report
├── config/   # 실행 환경 설정
├── driver/   # WebDriver 생명주기
├── hooks/    # 시나리오 준비·정리와 실패 처리
├── pages/    # Page Object
├── runner/   # Cucumber 실행 설정
├── steps/    # Step Definition
└── utils/    # Screenshot 저장
```

실제 서비스 테스트에 적용할 때는 DOM과 Exception에 개인정보나 Token이 포함되지 않도록
LLM 전달 전 마스킹 정책이 필요합니다.

## 다음 학습

- CI에서 병렬 UI 테스트와 실패 증적 보관
- 요구사항 기반 Gherkin 테스트 후보 생성
- Selector 변경에 대한 Self-Healing 후보 생성과 사람 승인 흐름
