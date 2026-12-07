public class WordLinkedList {

    WordNode head;
    int size;

    public WordLinkedList() {
        this.head = null;
        this.size = 0;
    }

    // Check if list is empty
    public boolean isEmpty() {
        return head == null;
    }

    // Get number of words
    public int getSize() {
        return size;
    }

    // Search for a word
    public WordNode search(String word) {

        WordNode current = head;

        while (current != null) {

            if (current.word.equals(word)) {
                return current;
            }

            current = current.next;
        }

        return null;
    }

    // Add a new word
    public WordNode add(String word) {

        // Check if word already exists
        WordNode existing = search(word);

        if (existing != null) {
            return existing;
        }

        // Create new WordNode
        WordNode newNode = new WordNode(word);

        // If list is empty
        if (head == null) {
            head = newNode;
        } else {

            WordNode current = head;

            while (current.next != null) {
                current = current.next;
            }

            current.next = newNode;
        }

        size++;

        return newNode;
    }

    // Display all words and their posting lists
    public void display() {

        if (isEmpty()) {
            System.out.println("Word list is empty");
            return;
        }

        WordNode current = head;

        while (current != null) {

            System.out.println("\nWord: " + current.word);

            if (current.head == null) {
                System.out.println("No documents found");
            } else {

                PostingNode posting = current.head;

                while (posting != null) {

                    System.out.println(
                            "Document ID: " + posting.documentId +
                                    ", Frequency: " + posting.frequency);

                    posting = posting.next;
                }
            }

            current = current.next;
        }
    }
}
