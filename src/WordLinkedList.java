public class WordLinkedList {

    WordNode head;
    int size;

    public WordLinkedList() {
        this.head = null;
        this.size = 0;
    }

    // isEmpty
    public boolean isEmpty() {
        return head == null;
    }

    // getSize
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

        WordNode newNode = new WordNode(word);

        if (isEmpty()) {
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

            current.postingList.display();

            current = current.next;
        }
    }
}
