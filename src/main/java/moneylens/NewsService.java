
package moneylens;

import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;

import org.springframework.stereotype.Service;

import java.net.URL;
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
                "경제"
        );
    }

    // 증권 뉴스
    public List<NewsArticle> getStockNews() {
        return getNews(
                "https://www.hankyung.com/feed/finance",
                "증권"
        );
    }

    // RSS 데이터 가져오기
    private List<NewsArticle> getNews(
            String rssUrl,
            String category) {

        List<NewsArticle> articles = new ArrayList<>();

        try {
            URL url = new URL(rssUrl);

            SyndFeedInput input = new SyndFeedInput();
            SyndFeed feed = input.build(new XmlReader(url));

            for (SyndEntry entry : feed.getEntries()) {

                // 기사 제목
                String title = entry.getTitle();

                // 기사 링크
                String link = entry.getLink();

                // 기사 요약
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
                String source = feed.getTitle();

                if (source == null || source.isBlank()) {
                    source = "한국경제";
                }

                // NewsArticle 객체 생성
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

            // 최신 기사부터 정렬
            articles.sort(
                    Comparator.comparing(
                            NewsArticle::getPublishedDate,
                            Comparator.nullsLast(
                                    Comparator.reverseOrder()
                            )
                    )
            );

        } catch (Exception e) {
            System.err.println(
                    "뉴스 RSS 가져오기 실패: " + rssUrl
            );
            e.printStackTrace();
        }

        return articles;
    }
}
