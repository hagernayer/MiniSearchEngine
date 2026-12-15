public class DocumentLinkedList {

    private Node head;
    private Node tail;   // keeping the tail makes append O(1)
    private int size;

    public DocumentLinkedList() {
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

    public Node getHead() {
        return head;
    }

    // Append a document at the end
    public void append(Document document) {

        Node newNode = new Node(document);

        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            tail.setNext(newNode);
            tail = newNode;
        }

        size++;
    }

    // Find a document by its id (null if not found)
    public Document searchById(int id) {

        Node current = head;

        while (current != null) {

            if (current.getData().getId() == id) {
                return current.getData();
            }

            current = current.getNext();
        }

        return null;
    }

    // Find a document by its title/file name, ignoring case (null if not found)
    public Document searchByTitle(String title) {

        Node current = head;

        while (current != null) {

            if (current.getData().getTitle().equalsIgnoreCase(title)) {
                return current.getData();
            }

            current = current.getNext();
        }

        return null;
    }

    // Delete a document by its id
    public boolean deleteById(int id) {

        if (head == null) {
            return false;
        }

        // The first node contains the document
        if (head.getData().getId() == id) {
            head = head.getNext();

            if (head == null) {
                tail = null;
            }

            size--;
            return true;
        }

        Node current = head;

        while (current.getNext() != null) {

            if (current.getNext().getData().getId() == id) {

                Node removed = current.getNext();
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
