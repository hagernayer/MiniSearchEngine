public class WordNode {

    String word;
    PostingList postingList;
    WordNode next;

    public WordNode(String word) {
        this.word = word;
        this.postingList = new PostingList();
        this.next = null;
    }
}