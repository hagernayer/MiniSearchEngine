public class PostingNode {

    private final int documentId;
    private int frequency;
    private PostingNode next;

    public PostingNode(int documentId, int frequency) {
        this.documentId = documentId;
        this.frequency = frequency;
        this.next = null;
    }

    public int getDocumentId() {
        return documentId;
    }

    public int getFrequency() {
        return frequency;
    }

    public void addFrequency(int amount) {
        this.frequency += amount;
    }

    public PostingNode getNext() {
        return next;
    }

    public void setNext(PostingNode next) {
        this.next = next;
    }
}
