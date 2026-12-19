
package moneylens;

import java.util.Locale;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class DepositService {

    @Value("${fss.api.key}")
    private String apiKey;

    private final RestClient restClient = RestClient.create();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // 예금 상품 조회
    public List<DepositProduct> getDepositProducts() {
        return getProducts("depositProductsSearch.json");
    }

    // 적금 상품 조회
    public List<DepositProduct> getSavingProducts() {
        return getProducts("savingProductsSearch.json");
    }

    // 공통 API 호출
    private List<DepositProduct> getProducts(String apiPath) {

        URI uri = UriComponentsBuilder
                .fromUriString(
                        "https://finlife.fss.or.kr/finlifeapi/" + apiPath
                )
                .queryParam("auth", apiKey)
                .queryParam("topFinGrpNo", "020000")
                .queryParam("pageNo", "1")
                .build()
                .encode()
                .toUri();

        try {

            String response = restClient.get()
                    .uri(uri)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(response);

            JsonNode result = root.path("result");

            JsonNode baseList = result.path("baseList");
            JsonNode optionList = result.path("optionList");

            List<DepositProduct> products = new ArrayList<>();

            // 상품 기본정보와 금리정보 연결
            for (JsonNode option : optionList) {

                String productCode =
                        option.path("fin_prdt_cd").asText();

                for (JsonNode base : baseList) {

                    String baseProductCode =
                            base.path("fin_prdt_cd").asText();

                    if (productCode.equals(baseProductCode)) {

                        // 기본 상품정보
                        String bankName =
                                base.path("kor_co_nm").asText("-");

                        String productName =
                                base.path("fin_prdt_nm").asText("-");

                        // 금리정보
                        String saveTerm =
                                option.path("save_trm").asText("-");

                        String baseRate =
                                option.path("intr_rate").asText("-");

                        String maxRate =
                                option.path("intr_rate2").asText("-");

                        // 추가 가입정보
                        String joinMember =
                                base.path("join_member").asText("");

                        String specialCondition =
                                base.path("spcl_cnd").asText("");

                        String joinDeny =
                                base.path("join_deny").asText("");

                        String etcNote =
                                base.path("etc_note").asText("");

                        // 확장 생성자로 상품 객체 생성
                        DepositProduct product = new DepositProduct(
                                bankName,
                                productName,
                                saveTerm,
                                baseRate,
                                maxRate,
                                joinMember,
                                specialCondition,
                                joinDeny,
                                etcNote
                        );

                        products.add(product);

                        break;
                    }
                }
            }

            System.out.println("===== 금융감독원 API 조회 =====");
            System.out.println("API: " + apiPath);
            System.out.println("조회 상품 수: " + products.size());

            return products;

        } catch (Exception e) {

            throw new RuntimeException(
                    "금융상품 데이터 처리 실패: " + apiPath,
                    e
            );
        }
    }

    // 금리 및 가입 기간 필터링
    public List<DepositProduct> filterProducts(
            List<DepositProduct> products,
            double minRate,
            String period) {

        return products.stream()
                .filter(product -> {

                    try {

                        double rate = Double.parseDouble(
                                product.getMaxRate()
                        );

                        boolean rateMatch = rate >= minRate;

                        boolean periodMatch =
                                period == null
                                || period.equals("전체")
                                || product.getSaveTerm().equals(period);

                        return rateMatch && periodMatch;

                    } catch (NumberFormatException e) {

                        return false;
                    }
                })
                .sorted((a, b) -> {

                    double rateA =
                            Double.parseDouble(a.getMaxRate());

                    double rateB =
                            Double.parseDouble(b.getMaxRate());

                    return Double.compare(rateB, rateA);
                })
                .toList();
    }

    // 예금과 적금 통합 조회
    public List<DepositProduct> getAllProducts(String type) {

        if ("적금".equals(type)) {
            return getSavingProducts();
        }

        return getDepositProducts();
    }

    // 은행명 및 상품명 검색
    public List<DepositProduct> searchProducts(
            List<DepositProduct> products,
            String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return products;
        }

        String searchKeyword =
                keyword.toLowerCase(Locale.ROOT);

        return products.stream()
                .filter(product ->

                        product.getBankName()
                                .toLowerCase(Locale.ROOT)
                                .contains(searchKeyword)

                        || product.getProductName()
                                .toLowerCase(Locale.ROOT)
                                .contains(searchKeyword)

                        || product.getJoinMember()
                                .toLowerCase(Locale.ROOT)
                                .contains(searchKeyword)

                        || product.getSpecialCondition()
                                .toLowerCase(Locale.ROOT)
                                .contains(searchKeyword)
                )
                .toList();
    }
}
