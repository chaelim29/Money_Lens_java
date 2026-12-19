
package moneylens;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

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

    // 전체 금융 문서 조회
    public List<RagDocument> getAllDocuments() {

        List<RagDocument> documents = new ArrayList<>();

        // 1. 예금 상품 데이터 등록
        addDepositDocuments(
                documents,
                depositService.getAllProducts("예금")
        );

        // 2. 적금 상품 데이터 등록
        addDepositDocuments(
                documents,
                depositService.getAllProducts("적금")
        );

        // 3. 청년정책 데이터 등록
        addYouthPolicyDocuments(
                documents,
                youthPolicyService.getYouthPolicyList()
        );

        return documents;
    }

    // 예금·적금 상품을 RAG 문서로 변환
    private void addDepositDocuments(
            List<RagDocument> documents,
            List<DepositProduct> products) {

        if (products == null) {
            return;
        }

        int index = 1;

        for (DepositProduct product : products) {

            if (product == null) {
                continue;
            }

            String title = safe(product.getProductName());

            String content =
                    "금융상품명: " + title
                    + "\n금융회사: " + safe(product.getBankName())
                    + "\n가입기간: " + safe(product.getSaveTerm())
                    + "\n기본금리: " + safe(product.getBaseRate())
                    + "\n최고금리: " + safe(product.getMaxRate());

            documents.add(new RagDocument(
                    "deposit_" + index++,
                    title,
                    content,
                    safe(product.getBankName()),
                    "예금·적금"
            ));
        }
    }

    // 청년정책 데이터를 RAG 문서로 변환
    private void addYouthPolicyDocuments(
            List<RagDocument> documents,
            List<YouthPolicy> policies) {

        if (policies == null) {
            return;
        }

        int index = 1;

        for (YouthPolicy policy : policies) {

            if (policy == null) {
                continue;
            }

            String title = safe(policy.getPolicyName());

            String content =
                    "정책명: " + title
                    + "\n정책분야: " + safe(policy.getPolicyCategory())
                    + "\n운영기관: " + safe(policy.getOperatingOrganization())
                    + "\n지원내용: " + safe(policy.getSupportContent())
                    + "\n신청기간: " + safe(policy.getApplicationPeriod())
                    + "\n지원대상: " + safe(policy.getTargetAge())
                    + "\n최소연령: " + safe(policy.getMinAge())
                    + "\n최대연령: " + safe(policy.getMaxAge())
                    + "\n신청URL: " + safe(policy.getApplicationUrl());

            documents.add(new RagDocument(
                    "policy_" + index++,
                    title,
                    content,
                    safe(policy.getOperatingOrganization()),
                    "청년정책"
            ));
        }
    }

    // 금융 문서 등록
    public void addDocument(RagDocument document) {

        // 현재는 API 데이터를 기반으로 문서를 구성하므로
        // 개별 문서 등록 기능은 사용하지 않음
    }

    // 질문과 관련된 금융 문서 검색
    public List<RagDocument> searchDocuments(String question) {

        List<RagDocument> documents = getAllDocuments();

        List<RagDocument> results = new ArrayList<>();

        if (question == null || question.isBlank()) {
            return results;
        }

        String normalizedQuestion =
                question.toLowerCase()
                        .replaceAll("[^가-힣a-z0-9\\s]", " ");

        String[] keywords = normalizedQuestion.split("\\s+");

        for (RagDocument document : documents) {

            String content = (
                    safe(document.getTitle()) + " "
                    + safe(document.getContent()) + " "
                    + safe(document.getCategory())
            ).toLowerCase();

            int score = 0;

            for (String keyword : keywords) {

                if (keyword.length() < 2) {
                    continue;
                }

                if (content.contains(keyword)) {
                    score++;
                }
            }

            if (score > 0) {
                results.add(document);
            }
        }

        // 관련성이 높은 문서부터 정렬
        results.sort(
                Comparator.comparingInt(
                        (RagDocument document) ->
                                calculateScore(document, keywords)
                ).reversed()
        );

        // 상위 10개 문서만 Gemini에 전달
        if (results.size() > 10) {
            return new ArrayList<>(results.subList(0, 10));
        }

        return results;
    }

    // 문서 관련성 점수 계산
    private int calculateScore(
            RagDocument document,
            String[] keywords) {

        String content = (
                safe(document.getTitle()) + " "
                + safe(document.getContent()) + " "
                + safe(document.getCategory())
        ).toLowerCase();

        int score = 0;

        for (String keyword : keywords) {

            if (keyword.length() >= 2 &&
                    content.contains(keyword)) {
                score++;
            }
        }

        return score;
    }

    // null 값 처리
    private String safe(String value) {

        return value == null ? "" : value;
    }
}
