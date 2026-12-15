// A dynamic posting list: for one word, which documents contain it and how many times.
public class PostingList {

    private PostingNode head;
    private PostingNode tail;
    private int size;

    public PostingList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    public boolean isEmpty() {
        return head == null;
    }

    public int getSize() {
        return size;
    }

    public PostingNode getHead() {
        return head;
    }

    // Add one occurrence group of a word in a document.
    // Documents are indexed one at a time, so if this document already
    // has a posting, it is always the last node in the list.
    public void add(int documentId, int frequency) {

        if (tail != null && tail.getDocumentId() == documentId) {
            tail.addFrequency(frequency);
            return;
        }

        PostingNode newNode = new PostingNode(documentId, frequency);

        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            tail.setNext(newNode);
            tail = newNode;
        }

        size++;
    }

    public int getFrequency(int documentId) {

        PostingNode current = head;

        while (current != null) {

            if (current.getDocumentId() == documentId) {
                return current.getFrequency();
            }

            current = current.getNext();
        }

        return 0;
    }

    public boolean search(int documentId) {
        return getFrequency(documentId) > 0;
    }

    // Remove a document from this posting list
    public boolean deleteByDocumentId(int documentId) {

        if (head == null) {
            return false;
        }

        if (head.getDocumentId() == documentId) {
            head = head.getNext();

            if (head == null) {
                tail = null;
            }

            size--;
            return true;
        }

        PostingNode current = head;

        while (current.getNext() != null) {

            if (current.getNext().getDocumentId() == documentId) {

                PostingNode removed = current.getNext();
                current.setNext(removed.getNext());

                if (removed == tail) {
                    tail = current;
                }

                size--;
                return true;
            }

            current = current.getNext();
        }

        return false;
    }
}
