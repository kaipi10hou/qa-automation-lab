package com.qaautomation.ax;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import static com.qaautomation.ax.FailureAnalysisOutcome.Status.COMPLETED;
import static com.qaautomation.ax.FailureAnalysisOutcome.Status.FAILED;

public final class OllamaFailureAnalyzer {

    private static final String DEFAULT_MODEL = "gemma3:4b";
    private static final String DEFAULT_OLLAMA_URL =
            "http://localhost:11434/api/chat";

    private static final String INSTRUCTIONS = """
            당신은 QA 자동화 실패 분석가입니다.
            제공된 실행 증거만 사용하고, 확정할 수 없는 내용은 추정이라고 명시하세요.
            테스트 기대값을 바꿔 실패를 숨기지 마세요.
            한국어 Markdown으로 다음 항목을 작성하세요:
            1. 추정 원인
            2. 근거
            3. 분류(Application Failure / Automation Script Failure / Environment Failure)
            4. 확인 및 수정 제안
            """;

    public FailureAnalysisOutcome analyze(FailureContext context) {
        try {
            HttpClient client = HttpClient.newHttpClient();

            String requestBody = """
                    {
                      "model": "%s",
                      "stream": false,
                      "messages": [
                        {
                          "role": "system",
                          "content": "%s"
                        },
                        {
                          "role": "user",
                          "content": "%s"
                        }
                      ]
                    }
                    """.formatted(
                    escapeJson(model()),
                    escapeJson(INSTRUCTIONS),
                    escapeJson(context.toPrompt())
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ollamaUrl()))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(
                            requestBody,
                            StandardCharsets.UTF_8
                    ))
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
            );

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException(
                        "Ollama API 응답 실패: HTTP "
                                + response.statusCode()
                                + " - "
                                + response.body()
                );
            }

            String analysis = extractMessageContent(response.body()).trim();

            if (analysis.isBlank()) {
                throw new IllegalStateException(
                        "Ollama가 분석 텍스트를 반환하지 않았습니다."
                );
            }

            return new FailureAnalysisOutcome(COMPLETED, analysis);

        } catch (IOException exception) {
            return new FailureAnalysisOutcome(
                    FAILED,
                    "Ollama 연결 실패: " + exception.getMessage()
            );

        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();

            return new FailureAnalysisOutcome(
                    FAILED,
                    "Ollama 호출이 중단되었습니다: " + exception.getMessage()
            );

        } catch (RuntimeException exception) {
            return new FailureAnalysisOutcome(
                    FAILED,
                    "AI 분석 호출 실패: " + exception.getMessage()
            );
        }
    }

    private String model() {
        return System.getProperty(
                "ollama.model",
                System.getenv().getOrDefault(
                        "OLLAMA_MODEL",
                        DEFAULT_MODEL
                )
        );
    }

    private String ollamaUrl() {
        return System.getProperty(
                "ollama.url",
                System.getenv().getOrDefault(
                        "OLLAMA_URL",
                        DEFAULT_OLLAMA_URL
                )
        );
    }

    private String escapeJson(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private String extractMessageContent(String responseBody) {
        String marker = "\"content\":\"";
        int start = responseBody.indexOf(marker);

        if (start < 0) {
            throw new IllegalStateException(
                    "Ollama 응답에서 message.content를 찾지 못했습니다."
            );
        }

        start += marker.length();

        StringBuilder content = new StringBuilder();
        boolean escaped = false;

        for (int index = start; index < responseBody.length(); index++) {
            char current = responseBody.charAt(index);

            if (escaped) {
                content.append(switch (current) {
                    case 'n' -> '\n';
                    case 'r' -> '\r';
                    case 't' -> '\t';
                    case '"' -> '"';
                    case '\\' -> '\\';
                    default -> current;
                });

                escaped = false;
                continue;
            }

            if (current == '\\') {
                escaped = true;
                continue;
            }

            if (current == '"') {
                return content.toString();
            }

            content.append(current);
        }

        throw new IllegalStateException(
                "Ollama 응답의 message.content가 정상 종료되지 않았습니다."
        );
    }
}