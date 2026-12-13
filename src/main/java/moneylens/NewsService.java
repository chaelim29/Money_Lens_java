
package moneylens;

import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;

import org.springframework.stereotype.Service;

import java.net.URL;
import java.net.URLConnection;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

@Service
public class NewsService {

    // 경제 뉴스
    public List<NewsArticle> getEconomyNews() {
        return getNews(
                "https://www.hankyung.com/feed/economy",
                "https://news.google.com/rss/search?q=%EA%B2%BD%EC%A0%9C&hl=ko&gl=KR&ceid=KR:ko",
                "경제"
        );
    }

    // 증권 뉴스
    public List<NewsArticle> getStockNews() {
        return getNews(
                "https://www.hankyung.com/feed/finance",
                "https://news.google.com/rss/search?q=%EC%A6%9D%EA%B6%8C%20OR%20%EC%A3%BC%EC%8B%9D&hl=ko&gl=KR&ceid=KR:ko",
                "증권"
        );
    }

    // 뉴스 가져오기 (기본 RSS 실패 시 대체 RSS 사용)
    private List<NewsArticle> getNews(
            String primaryUrl,
            String backupUrl,
            String category) {

        List<NewsArticle> articles = fetchRss(primaryUrl, category);

        // 기본 RSS에 문제가 있으면 Google 뉴스 사용
        if (articles.isEmpty()) {
            System.out.println("기본 RSS 실패. 대체 RSS 연결: " + category);
            articles = fetchRss(backupUrl, category);
        }

        // 최신 뉴스순 정렬
        articles.sort(
                Comparator.comparing(
                        NewsArticle::getPublishedDate,
                        Comparator.nullsLast(
                                Comparator.reverseOrder()
                        )
                )
        );

        System.out.println(
                category + " 뉴스 수집 결과: " + articles.size() + "건"
        );

        return articles;
    }

    // RSS 연결 및 데이터 수집
    private List<NewsArticle> fetchRss(
            String rssUrl,
            String category) {

        List<NewsArticle> articles = new ArrayList<>();

        try {
            URL url = new URL(rssUrl);
            URLConnection connection = url.openConnection();

            // 서버 요청 설정
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);
            connection.setRequestProperty(
                    "User-Agent",
                    "Mozilla/5.0"
            );

            try (InputStream stream = connection.getInputStream()) {

                SyndFeedInput input = new SyndFeedInput();
                SyndFeed feed = input.build(new XmlReader(stream));

                for (SyndEntry entry : feed.getEntries()) {

                    String title = entry.getTitle();
                    String link = entry.getLink();

                    String description = "";

                    if (entry.getDescription() != null) {
                        description =
                                entry.getDescription().getValue();
                    }

                    // HTML 태그 제거
                    if (description != null) {
                        description = description
                                .replaceAll("<[^>]*>", " ")
                                .replaceAll("\\s+", " ")
                                .trim();
                    }

                    // 발행일
                    Date publishedDate = entry.getPublishedDate();

                    if (publishedDate == null) {
                        publishedDate = entry.getUpdatedDate();
                    }

                    // 언론사
                    String source = "뉴스";

                    if (feed.getTitle() != null
                            && !feed.getTitle().isBlank()) {
                        source = feed.getTitle();
                    }

                    NewsArticle article = new NewsArticle(
                            title,
                            link,
                            description,
                            publishedDate,
                            source,
                            category
                    );

                    articles.add(article);
                }
            }

        } catch (Exception e) {
            System.err.println("RSS 수집 실패: " + rssUrl);
            System.err.println("오류 내용: " + e.getMessage());
        }

        return articles;
    }
}
