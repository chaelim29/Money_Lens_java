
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
                1. 제공된 금융 자료를 근거로 답변하세요.
                2. 사용자의 질문 의도를 파악하고 관련 상품을 적극적으로 비교하세요.
                3. 사회초년생, 대학생, 직장인 등 특정 사용자 유형이 언급되면 해당 사용자에게 유용한 상품을 중심으로 설명하세요.
                4. 사회초년생이라는 문구가 상품 자료에 직접 없더라도 추천을 포기하지 마세요.
                5. 기본금리, 최고금리, 가입기간을 비교하여 상품별 특징을 설명하세요.
                6. 가입 대상이나 우대금리 조건이 자료에 없으면 확인이 필요하다고 명시하세요.
                7. 자료에 없는 가입 조건이나 혜택을 만들어내지 마세요.
                8. 가장 관련성이 높은 상품을 최대 5개까지 소개하세요.
                9. 각 상품은 상품명, 금융회사, 가입기간, 기본금리, 최고금리 순서로 설명하세요.
                10. 마지막에 상품 선택 시 고려할 사항을 정리하세요.
                11. Markdown 기호를 절대 사용하지 마세요.
                12. ###, **, *, ---, ``` 등의 기호를 출력하지 마세요.
                13. 제목은 일반 텍스트와 줄바꿈으로 구분하세요.
                14. 자료가 부족하면 부족한 항목만 명확하게 안내하세요.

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

            // Markdown 기호 제거 후 반환
            return cleanMarkdown(textNode.asText());

        } catch (RestClientResponseException e) {

            return "Gemini API 호출 오류: "
                    + e.getStatusCode();

        } catch (Exception e) {

            return "답변 생성 중 오류가 발생했습니다.";
        }
    }

    // AI 답변의 Markdown 기호 제거
    private String cleanMarkdown(String text) {

        if (text == null || text.isBlank()) {
            return text;
        }

        return text
                // 제목 기호 제거
                .replaceAll("(?m)^\\s{0,3}#{1,6}\\s*", "")

                // 굵게 표시 제거
                .replace("**", "")
                .replace("__", "")

                // 기울임 표시 제거
                .replace("*", "")
                .replace("_", "")

                // 구분선 제거
                .replaceAll("(?m)^\\s*-{3,}\\s*$", "")

                // 코드 블록 기호 제거
                .replace("```", "")

                // 앞뒤 공백 정리
                .trim();
    }
}
