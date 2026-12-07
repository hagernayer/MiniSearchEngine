public class PostingNode {

    int documentId;
    int frequency;
    PostingNode next;

    public PostingNode(int documentId, int frequency) {
        this.documentId = documentId;
        this.frequency = frequency;
        this.next = null;
    }
}
