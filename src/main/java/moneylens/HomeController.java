
package moneylens;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class HomeController {

    private final DepositService depositService;
    private final YouthPolicyService youthPolicyService;
    private final NewsService newsService;
    private final RagService ragService;

    private static final int POLICY_PAGE_SIZE = 20;

    public HomeController(
            DepositService depositService,
            YouthPolicyService youthPolicyService,
            NewsService newsService,
            RagService ragService) {

        this.depositService = depositService;
        this.youthPolicyService = youthPolicyService;
        this.newsService = newsService;
        this.ragService = ragService;
    }

    // 메인 화면
    @GetMapping("/")
    public String home(Model model) {

        model.addAttribute(
                "products",
                depositService.getDepositProducts()
        );

        return "home";
    }

    // 예금·적금 비교 화면
    @GetMapping("/deposits")
    public String depositPage(
            @RequestParam(defaultValue = "예금") String type,
            @RequestParam(defaultValue = "0") double minRate,
            @RequestParam(defaultValue = "전체") String period,
            @RequestParam(defaultValue = "") String keyword,
            Model model) {

        List<DepositProduct> products =
                depositService.getAllProducts(type);

        products = depositService.filterProducts(
                products, minRate, period
        );

        products = depositService.searchProducts(
                products, keyword
        );

        model.addAttribute("products", products);
        model.addAttribute("type", type);
        model.addAttribute("minRate", minRate);
        model.addAttribute("period", period);
        model.addAttribute("keyword", keyword);

        return "deposits";
    }

    // 예금·적금 API 데이터 조회
    @GetMapping("/api/deposits")
    @ResponseBody
    public List<DepositProduct> deposits(
            @RequestParam(defaultValue = "예금") String type,
            @RequestParam(defaultValue = "0") double minRate,
            @RequestParam(defaultValue = "전체") String period,
            @RequestParam(defaultValue = "") String keyword) {

        List<DepositProduct> products =
                depositService.getAllProducts(type);

        products = depositService.filterProducts(
                products, minRate, period
        );

        return depositService.searchProducts(
                products, keyword
        );
    }

    // 청년정책 페이지
    @GetMapping("/youth-policies")
    public String youthPolicyPage(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "전체") String category,
            @RequestParam(defaultValue = "전체") String age,
            @RequestParam(defaultValue = "1") int page,
            Model model) {

        List<YouthPolicy> allPolicies =
                youthPolicyService.getYouthPolicyList();

        List<YouthPolicy> filteredPolicies =
                youthPolicyService.filterPolicies(
                        allPolicies, keyword, category, age
                );

        int totalCount = filteredPolicies.size();

        int totalPages = (int) Math.ceil(
                (double) totalCount / POLICY_PAGE_SIZE
        );

        int currentPage = Math.max(1, page);

        if (totalPages > 0) {
            currentPage = Math.min(currentPage, totalPages);
        } else {
            currentPage = 1;
        }

        int startIndex =
                (currentPage - 1) * POLICY_PAGE_SIZE;

        int endIndex = Math.min(
                startIndex + POLICY_PAGE_SIZE,
                totalCount
        );

        List<YouthPolicy> pagePolicies;

        if (totalCount == 0) {
            pagePolicies = List.of();
        } else {
            pagePolicies = filteredPolicies.subList(
                    startIndex, endIndex
            );
        }

        model.addAttribute("youthPolicies", pagePolicies);
        model.addAttribute("keyword", keyword);
        model.addAttribute("category", category);
        model.addAttribute("age", age);

        model.addAttribute("totalCount", totalCount);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("pageSize", POLICY_PAGE_SIZE);

        return "youth-policies";
    }

    // 청년정책 API 데이터 조회
    @GetMapping("/api/youth-policies")
    @ResponseBody
    public String youthPolicies() {
        return youthPolicyService.getYouthPolicies();
    }

    // 경제 뉴스 페이지
    @GetMapping("/news")
    public String newsPage(
            @RequestParam(defaultValue = "경제") String category,
            Model model) {

        List<NewsArticle> articles;

        if ("증권".equals(category)) {
            articles = newsService.getStockNews();
        } else {
            category = "경제";
            articles = newsService.getEconomyNews();
        }

        model.addAttribute("articles", articles);
        model.addAttribute("category", category);

        return "news";
    }

    // 금융 AI 상담 페이지
    @GetMapping("/rag")
    public String ragPage() {
        return "rag";
    }

    // 금융 RAG 질문 처리 API
    @GetMapping("/api/rag")
    @ResponseBody
    public String askRag(
            @RequestParam String question) {

        return ragService.askQuestion(question);
    }
}
