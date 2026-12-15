public class SearchResultNode {

    private final SearchResult data;
    private SearchResultNode next;

    public SearchResultNode(SearchResult data) {
        this.data = data;
        this.next = null;
    }

    public SearchResult getData() {
        return data;
    }

    public SearchResultNode getNext() {
        return next;
    }

    public void setNext(SearchResultNode next) {
        this.next = next;
    }
}
