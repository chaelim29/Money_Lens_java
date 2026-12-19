package moneylens;

public class RagDocument {

    private String id;
    private String title;
    private String content;
    private String source;
    private String category;

    public RagDocument() {
    }

    public RagDocument(
            String id,
            String title,
            String content,
            String source,
            String category
    ) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.source = source;
        this.category = category;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}