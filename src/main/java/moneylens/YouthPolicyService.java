
package moneylens;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class YouthPolicyService {

    @Value("${youth.api.key}")
    private String apiKey;

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    private static final int PAGE_SIZE = 100;

    // 캐시 유지 시간: 1시간
    private static final long CACHE_DURATION = 60 * 60 * 1000L;

    // 캐시 데이터
    private List<YouthPolicy> cachedPolicies;
    private long lastCacheTime = 0;

    public YouthPolicyService() {
        this.restClient = RestClient.create();
        this.objectMapper = new ObjectMapper();
    }

    // 온통청년 API 호출
    private String callYouthPolicyApi(int pageNum, int pageSize) {

        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .scheme("https")
                        .host("www.youthcenter.go.kr")
                        .path("/go/ythip/getPlcy")
                        .queryParam("apiKeyNm", apiKey)
                        .queryParam("pageNum", pageNum)
                        .queryParam("pageSize", pageSize)
                        .queryParam("rtnType", "json")
                        .build())
                .retrieve()
                .body(String.class);
    }

    // 기존 API 조회 기능 유지
    public String getYouthPolicies() {
        return callYouthPolicyApi(1, 10);
    }

    // JSON 응답 검사
    private JsonNode getPolicyListNode(String json) throws Exception {

        JsonNode root = objectMapper.readTree(json);

        if (root.path("resultCode").asInt() != 200) {
            throw new RuntimeException(
                    "청년정책 API 오류: "
                            + root.path("resultMessage").asText()
            );
        }

        return root.path("result").path("youthPolicyList");
    }

    // 전체 정책 조회: 캐시 우선 사용
    public synchronized List<YouthPolicy> getYouthPolicyList() {

        long now = System.currentTimeMillis();

        // 캐시가 유효하면 API 호출 없이 반환
        if (cachedPolicies != null &&
                now - lastCacheTime < CACHE_DURATION) {

            return new ArrayList<>(cachedPolicies);
        }

        // 캐시가 없거나 만료된 경우 API 조회
        List<YouthPolicy> policies = loadAllPolicies();

        // 조회 성공 시 캐시 갱신
        cachedPolicies = List.copyOf(policies);
        lastCacheTime = System.currentTimeMillis();

        return new ArrayList<>(cachedPolicies);
    }

    // API에서 전체 정책 데이터 가져오기
    private List<YouthPolicy> loadAllPolicies() {

        List<YouthPolicy> policies = new ArrayList<>();

        try {

            String firstJson = callYouthPolicyApi(1, PAGE_SIZE);

            JsonNode root = objectMapper.readTree(firstJson);

            if (root.path("resultCode").asInt() != 200) {
                throw new RuntimeException(
                        "청년정책 API 응답 오류: "
                                + root.path("resultMessage").asText()
                );
            }

            int totalCount = root.path("result")
                    .path("pagging")
                    .path("totCount")
                    .asInt();

            int totalPages = (int) Math.ceil(
                    (double) totalCount / PAGE_SIZE
            );

            for (int page = 1; page <= totalPages; page++) {

                String json;

                if (page == 1) {
                    json = firstJson;
                } else {
                    json = callYouthPolicyApi(page, PAGE_SIZE);
                }

                JsonNode policyList = getPolicyListNode(json);

                for (JsonNode item : policyList) {

                    YouthPolicy policy = new YouthPolicy();

                    policy.setPolicyId(
                            item.path("plcyNo").asText("")
                    );

                    policy.setPolicyName(
                            item.path("plcyNm").asText("")
                    );

                    String category =
                            item.path("lclsfNm").asText("");

                    String subCategory =
                            item.path("mclsfNm").asText("");

                    if (!subCategory.isEmpty()) {
                        category += " / " + subCategory;
                    }

                    policy.setPolicyCategory(category);

                    // 운영기관 정보
                    policy.setOperatingOrganization(
                            item.path("operInstCdNm").asText("")
                    );

                    policy.setSupportContent(
                            item.path("plcySprtCn").asText("")
                    );

                    policy.setApplicationPeriod(
                            item.path("aplyYmd").asText("")
                    );

                    // 지원 연령
                    String minAge =
                            item.path("sprtTrgtMinAge").asText("");

                    String maxAge =
                            item.path("sprtTrgtMaxAge").asText("");

                    policy.setMinAge(minAge);
                    policy.setMaxAge(maxAge);

                    if (!minAge.isEmpty() && !maxAge.isEmpty()) {
                        policy.setTargetAge(
                                minAge + "세 ~ " + maxAge + "세"
                        );
                    } else {
                        policy.setTargetAge("정보 없음");
                    }

                    String applicationUrl =
                            item.path("aplyUrlAddr").asText("");

                    if (applicationUrl.isEmpty()) {
                        applicationUrl =
                                item.path("refUrlAddr1").asText("");
                    }

                    policy.setApplicationUrl(applicationUrl);

                    policies.add(policy);
                }

                if (policyList.isEmpty()) {
                    break;
                }
            }

        } catch (Exception e) {

            throw new RuntimeException(
                    "청년정책 전체 데이터 조회 실패", e
            );
        }

        return policies;
    }

    // 전체 정책 개수 조회
    public int getTotalCount() {
        return getYouthPolicyList().size();
    }

    // 정책명, 분야, 연령 필터링
    public List<YouthPolicy> filterPolicies(
            List<YouthPolicy> policies,
            String keyword,
            String category,
            String age) {

        List<YouthPolicy> filtered = new ArrayList<>();

        for (YouthPolicy policy : policies) {

            // 정책명 검색
            if (keyword != null && !keyword.isBlank()) {

                if (policy.getPolicyName() == null ||
                        !policy.getPolicyName()
                                .toLowerCase()
                                .contains(keyword.trim().toLowerCase())) {
                    continue;
                }
            }

            // 정책 분야 필터
            if (category != null &&
                    !category.isBlank() &&
                    !category.equals("전체")) {

                String policyCategory =
                        policy.getPolicyCategory();

                if (policyCategory == null ||
                        !policyCategory.contains(category)) {
                    continue;
                }
            }

            // 연령 필터
            if (age != null &&
                    !age.isBlank() &&
                    !age.equals("전체")) {

                try {

                    int selectedAge = Integer.parseInt(age);

                    int minAge = Integer.parseInt(policy.getMinAge());
                    int maxAge = Integer.parseInt(policy.getMaxAge());

                    if (selectedAge < minAge ||
                            selectedAge > maxAge) {
                        continue;
                    }

                } catch (Exception e) {
                    continue;
                }
            }

            filtered.add(policy);
        }

        return filtered;
    }
}
