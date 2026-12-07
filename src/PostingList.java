
public class PostingList {

    PostingNode head;
    int size;

    public PostingList() {
        this.head = null;
        this.size = 0;
    }

    // isEmpty
    public boolean isEmpty() {
        return head == null;
    }

    // add
    public void add(int documentId, int frequency) {

        PostingNode current = head;

        while (current != null) {

            if (current.documentId == documentId) {
                current.frequency += frequency;
                return;
            }

            current = current.next;
        }

        PostingNode newNode = new PostingNode(documentId, frequency);

        if (head == null) {
            head = newNode;
        } else {

            PostingNode posting = head;

            while (posting.next != null) {
                posting = posting.next;
            }

            posting.next = newNode;
        }

        size++;
    }

    // display
    public void display() {

        if (isEmpty()) {
            System.out.println("List is empty");
            return;
        }

        PostingNode current = head;

        while (current != null) {

            System.out.print("Document ID: " + current.documentId);
            System.out.println(", Frequency: " + current.frequency);

            current = current.next;
        }
    }

    // getSize
    public int getSize() {
        return size;
    }

    // getFrequency
    public int getFrequency(int documentId) {

        PostingNode current = head;

        while (current != null) {

            if (current.documentId == documentId) {
                return current.frequency;
            }

            current = current.next;
        }

        return 0;
    }

    // search
    public boolean search(int documentId) {

        PostingNode current = head;

        while (current != null) {

            if (current.documentId == documentId) {
                return true;
            }

            current = current.next;
        }

        return false;
    }
}
