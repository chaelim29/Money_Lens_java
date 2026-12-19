
package moneylens;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Service
public class RagService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.model}")
    private String model;

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Autowired
    private RagDocumentService ragDocumentService;

    public RagService() {
        this.restClient = RestClient.create();
        this.objectMapper = new ObjectMapper();
    }

    // 사용자 질문에 맞는 금융 자료 검색 및 AI 답변 생성
    public String askQuestion(String question) {

        if (question == null || question.isBlank()) {
            return "질문을 입력해 주세요.";
        }

        List<RagDocument> documents =
                ragDocumentService.searchDocuments(question);

        List<String> retrievedDocuments = new ArrayList<>();

        for (RagDocument document : documents) {

            String content =
                    "자료명: " + document.getTitle()
                    + "\n내용: " + document.getContent()
                    + "\n출처: " + document.getSource();

            retrievedDocuments.add(content);
        }

        return generateAnswer(question, retrievedDocuments);
    }

    // 검색된 금융 문서를 근거로 AI 답변 생성
    public String generateAnswer(
            String question,
            List<String> retrievedDocuments) {

        if (question == null || question.isBlank()) {
            return "질문을 입력해 주세요.";
        }

        if (retrievedDocuments == null ||
                retrievedDocuments.isEmpty()) {
            return "관련 금융 자료를 찾지 못했습니다. "
                    + "공식 금융 자료를 확인해 주세요.";
        }

        String context = String.join(
                "\n\n",
                retrievedDocuments
        );

        String prompt = """
                당신은 금융 정보를 안내하는 AI 도우미입니다.

                반드시 아래 제공된 금융 자료를 근거로 답변하세요.

                [답변 원칙]
                1. 제공된 자료에 있는 사실만 사용하세요.
                2. 자료에 없는 내용은 추측하지 마세요.
                3. 금융 용어는 초보자도 이해하기 쉽게 설명하세요.
                4. 금리, 가입 조건, 지원 자격 등은 정확하게 구분하세요.
                5. 자료로 확인할 수 없는 질문은 확인할 수 없다고 답변하세요.
                6. 답변 마지막에 참고한 자료를 표시하세요.

                [참고 금융 자료]
                %s

                [사용자 질문]
                %s
                """.formatted(context, question);

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of(
                                "parts", List.of(
                                        Map.of("text", prompt)
                                )
                        )
                ),
                "generationConfig", Map.of(
                        "temperature", 0.2,
                        "maxOutputTokens", 1024
                )
        );

        try {

            String response = restClient.post()
                    .uri("https://generativelanguage.googleapis.com/v1beta/models/"
                            + model + ":generateContent")
                    .header("x-goog-api-key", apiKey)
                    .header("Content-Type", "application/json")
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(response);

            JsonNode textNode = root.path("candidates")
                    .path(0)
                    .path("content")
                    .path("parts")
                    .path(0)
                    .path("text");

            if (textNode.isMissingNode() ||
                    textNode.isNull()) {
                return "AI 답변을 생성하지 못했습니다.";
            }

            return textNode.asText();

        } catch (RestClientResponseException e) {

            return "Gemini API 호출 오류: "
                    + e.getStatusCode();

        } catch (Exception e) {

            return "답변 생성 중 오류가 발생했습니다.";
        }
    }
}
