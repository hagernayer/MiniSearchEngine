public class WordNode {

    String word;
    PostingNode head;
    WordNode next;

    public WordNode(String word) {
        this.word = word;
        this.head = null;
        this.next = null;
    }
}