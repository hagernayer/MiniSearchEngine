public class WordNode {

    private final String word;
    private final PostingList postingList;
    private WordNode next;

    public WordNode(String word) {
        this.word = word;
        this.postingList = new PostingList();
        this.next = null;
    }

    public String getWord() {
        return word;
    }

    public PostingList getPostingList() {
        return postingList;
    }

    public WordNode getNext() {
        return next;
    }

    public void setNext(WordNode next) {
        this.next = next;
    }
}
