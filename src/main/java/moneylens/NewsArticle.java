
package moneylens;

import java.util.Date;

public class NewsArticle {

    // 기사 제목
    private String title;

    // 기사 원문 주소
    private String link;

    // 기사 요약
    private String description;

    // 기사 작성 날짜
    private Date publishedDate;

    // 언론사
    private String source;

    // 뉴스 분류
    private String category;

    public NewsArticle(
            String title,
            String link,
            String description,
            Date publishedDate,
            String source,
            String category) {

        this.title = title;
        this.link = link;
        this.description = description;
        this.publishedDate = publishedDate;
        this.source = source;
        this.category = category;
    }

    public String getTitle() {
        return title;
    }

    public String getLink() {
        return link;
    }

    public String getDescription() {
        return description;
    }

    public Date getPublishedDate() {
        return publishedDate;
    }

    public String getSource() {
        return source;
    }

    public String getCategory() {
        return category;
    }
}
