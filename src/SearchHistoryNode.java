public class SearchHistoryNode {

    private final String searchWord;
    private SearchHistoryNode next;

    public SearchHistoryNode(String searchWord) {
        this.searchWord = searchWord;
        this.next = null;
    }

    public String getSearchWord() {
        return searchWord;
    }

    public SearchHistoryNode getNext() {
        return next;
    }

    public void setNext(SearchHistoryNode next) {
        this.next = next;
    }
}
