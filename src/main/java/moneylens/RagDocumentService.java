
package moneylens;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

@Service
public class RagDocumentService {

    private final DepositService depositService;
    private final YouthPolicyService youthPolicyService;

    public RagDocumentService(
            DepositService depositService,
            YouthPolicyService youthPolicyService) {

        this.depositService = depositService;
        this.youthPolicyService = youthPolicyService;
    }

    // 금융상품 및 청년정책 전체 문서 생성
    public List<RagDocument> getAllDocuments() {

        List<RagDocument> documents = new ArrayList<>();

        // 예금 상품
        List<DepositProduct> deposits =
                depositService.getAllProducts("예금");

        addDepositDocuments(deposits, "예금", documents);

        // 적금 상품
        List<DepositProduct> savings =
                depositService.getAllProducts("적금");

        addDepositDocuments(savings, "적금", documents);

        // 청년정책
        List<YouthPolicy> policies =
                youthPolicyService.getYouthPolicyList();

        addYouthPolicyDocuments(policies, documents);

        return documents;
    }

    // 예금 및 적금 문서 생성
    private void addDepositDocuments(
            List<DepositProduct> products,
            String type,
            List<RagDocument> documents) {

        for (DepositProduct product : products) {

            String content =
                    "상품유형: " + type + "\n" +
                    "은행명: " + safe(product.getBankName()) + "\n" +
                    "상품명: " + safe(product.getProductName()) + "\n" +
                    "가입기간: " + safe(product.getSaveTerm()) + "개월\n" +
                    "기본금리: " + safe(product.getBaseRate()) + "%\n" +
                    "최고우대금리: " + safe(product.getMaxRate()) + "%\n" +
                    "가입대상: " + safe(product.getJoinMember()) + "\n" +
                    "우대조건: " + safe(product.getSpecialCondition()) + "\n" +
                    "가입제한: " + safe(product.getJoinDeny()) + "\n" +
                    "기타유의사항: " + safe(product.getEtcNote());

            RagDocument document = new RagDocument(
                    type + "_" + product.getBankName()
                            + "_" + product.getProductName()
                            + "_" + product.getSaveTerm(),
                    product.getProductName(),
                    content,
                    "금융감독원 금융상품 API",
                    type
            );

            documents.add(document);
        }
    }

    // 청년정책 문서 생성
    private void addYouthPolicyDocuments(
            List<YouthPolicy> policies,
            List<RagDocument> documents) {

        for (YouthPolicy policy : policies) {

            String content =
                    "정책명: " + safe(policy.getPolicyName()) + "\n" +
                    "정책유형: " + safe(policy.getPolicyCategory()) + "\n" +
                    "운영기관: " + safe(policy.getOperatingOrganization()) + "\n" +
                    "지원내용: " + safe(policy.getSupportContent()) + "\n" +
                    "신청기간: " + safe(policy.getApplicationPeriod()) + "\n" +
                    "대상연령: " + safe(policy.getTargetAge()) + "\n" +
                    "최소연령: " + safe(policy.getMinAge()) + "\n" +
                    "최대연령: " + safe(policy.getMaxAge()) + "\n" +
                    "신청URL: " + safe(policy.getApplicationUrl());

            RagDocument document = new RagDocument(
                    "POLICY_" + safe(policy.getPolicyId()),
                    policy.getPolicyName(),
                    content,
                    "온통청년 정책 API",
                    "청년정책"
            );

            documents.add(document);
        }
    }

    // 질문에 맞는 문서 검색
    public List<RagDocument> searchDocuments(String question) {

        List<RagDocument> documents = getAllDocuments();

        if (question == null || question.isBlank()) {
            return documents.stream()
                    .limit(10)
                    .toList();
        }

        String normalizedQuestion =
                question.toLowerCase(Locale.ROOT);

        // 질문에서 원하는 상품 유형 확인
        String category = detectCategory(normalizedQuestion);

        // 질문에서 사용자 조건 확인
        boolean asksForSocialBeginner =
                containsAny(normalizedQuestion,
                        "사회초년생", "사회 초년생");

        boolean asksForYouth =
                containsAny(normalizedQuestion,
                        "청년", "청년층", "청년 대상");

        boolean asksForSalary =
                containsAny(normalizedQuestion,
                        "급여이체", "월급", "급여");

        boolean asksForFirstCustomer =
                containsAny(normalizedQuestion,
                        "첫거래", "첫 거래", "신규고객", "신규 고객");

        List<ScoredDocument> results = new ArrayList<>();

        for (RagDocument document : documents) {

            // 상품 유형이 질문과 다르면 제외
            if (!category.equals("전체")
                    && !document.getCategory().equals(category)) {
                continue;
            }

            int score = calculateScore(
                    document,
                    normalizedQuestion,
                    asksForSocialBeginner,
                    asksForYouth,
                    asksForSalary,
                    asksForFirstCustomer
            );

            results.add(new ScoredDocument(document, score));
        }

        // 관련도 높은 순서로 정렬
        results.sort(
                Comparator.comparingInt(ScoredDocument::score)
                        .reversed()
        );

        return results.stream()
                .limit(10)
                .map(ScoredDocument::document)
                .toList();
    }

    // 질문에서 상품 유형 추출
    private String detectCategory(String question) {

        if (containsAny(question, "적금")) {
            return "적금";
        }

        if (containsAny(question, "예금")) {
            return "예금";
        }

        if (containsAny(question,
                "청년정책", "정부지원", "지원금", "정책")) {
            return "청년정책";
        }

        return "전체";
    }

    // 문서 관련도 계산
    private int calculateScore(
            RagDocument document,
            String question,
            boolean asksForSocialBeginner,
            boolean asksForYouth,
            boolean asksForSalary,
            boolean asksForFirstCustomer) {

        int score = 0;

        String title = safe(document.getTitle())
                .toLowerCase(Locale.ROOT);

        String content = safe(document.getContent())
                .toLowerCase(Locale.ROOT);

        String category = safe(document.getCategory())
                .toLowerCase(Locale.ROOT);

        // 상품명 및 카테고리 일치
        if (question.contains(title) && !title.isBlank()) {
            score += 30;
        }

        if (question.contains(category)) {
            score += 20;
        }

        // 질문의 핵심 단어가 문서에 있는지 확인
        String[] words = question.split("\\s+");

        for (String word : words) {

            if (word.length() < 2) {
                continue;
            }

            if (content.contains(word)) {
                score += 5;
            }
        }

        // 사회초년생 관련 가입대상 확인
        if (asksForSocialBeginner
                && document.getCategory().equals("적금")) {

            String joinMember = extractSection(
                    content, "가입대상:", "\n"
            );

            if (containsAny(joinMember,
                    "사회초년생", "청년", "청년층")) {

                score += 100;
            }
        }

        // 청년 대상 상품 확인
        if (asksForYouth) {

            String joinMember = extractSection(
                    content, "가입대상:", "\n"
            );

            if (containsAny(joinMember,
                    "청년", "청년층", "사회초년생")) {

                score += 100;
            }
        }

        // 급여이체 우대조건 확인
        if (asksForSalary) {

            String specialCondition = extractSection(
                    content, "우대조건:", "\n"
            );

            if (containsAny(specialCondition,
                    "급여이체", "급여", "월급")) {

                score += 50;
            }
        }

        // 신규고객 및 첫 거래 우대조건 확인
        if (asksForFirstCustomer) {

            String specialCondition = extractSection(
                    content, "우대조건:", "\n"
            );

            if (containsAny(specialCondition,
                    "첫거래", "첫 거래", "신규고객", "신규 고객")) {

                score += 50;
            }
        }

        return score;
    }

    // 문서 내용에서 특정 항목 추출
    private String extractSection(
            String content,
            String startText,
            String endText) {

        int start = content.indexOf(
                startText.toLowerCase(Locale.ROOT)
        );

        if (start == -1) {
            return "";
        }

        start += startText.length();

        int end = content.indexOf(
                endText,
                start
        );

        if (end == -1) {
            end = content.length();
        }

        return content.substring(start, end);
    }

    // 여러 키워드 중 하나라도 포함하는지 확인
    private boolean containsAny(
            String text,
            String... keywords) {

        if (text == null) {
            return false;
        }

        String lowerText = text.toLowerCase(Locale.ROOT);

        for (String keyword : keywords) {

            if (lowerText.contains(
                    keyword.toLowerCase(Locale.ROOT))) {
                return true;
            }
        }

        return false;
    }

    // null 값 처리
    private String safe(String value) {

        if (value == null || value.isBlank()) {
            return "정보 없음";
        }

        return value;
    }

    // 검색 결과와 점수 저장
    private record ScoredDocument(
            RagDocument document,
            int score
    ) {}
}
