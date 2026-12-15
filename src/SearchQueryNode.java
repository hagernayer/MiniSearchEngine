public class SearchQueryNode {

    private final String searchWord;
    private SearchQueryNode next;

    public SearchQueryNode(String searchWord) {
        this.searchWord = searchWord;
        this.next = null;
    }

    public String getSearchWord() {
        return searchWord;
    }

    public SearchQueryNode getNext() {
        return next;
    }

    public void setNext(SearchQueryNode next) {
        this.next = next;
    }
}
