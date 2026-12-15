public class SearchResult {

    private final int documentId;
    private final String title;
    private int score;

    public SearchResult(int documentId, String title, int score) {
        this.documentId = documentId;
        this.title = title;
        this.score = score;
    }

    public int getDocumentId() {
        return documentId;
    }

    public String getTitle() {
        return title;
    }

    public int getScore() {
        return score;
    }

    public void addScore(int amount) {
        this.score += amount;
    }
}
