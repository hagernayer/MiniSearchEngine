// One "chain" (bucket) of the hash table: words that share the same bucket.
public class WordLinkedList {

    private WordNode head;
    private int size;

    public WordLinkedList() {
        this.head = null;
        this.size = 0;
    }

    public boolean isEmpty() {
        return head == null;
    }

    public int getSize() {
        return size;
    }

    public WordNode getHead() {
        return head;
    }

    // Search for a word inside this chain
    public WordNode search(String word) {

        WordNode current = head;

        while (current != null) {

            if (current.getWord().equals(word)) {
                return current;
            }

            current = current.getNext();
        }

        return null;
    }

    // Insert at the front of the chain (O(1))
    public void addFirst(WordNode node) {
        node.setNext(head);
        head = node;
        size++;
    }

    // Remove words that have empty posting lists. Returns how many were removed.
    public int removeEmptyWords() {

        int removed = 0;

        while (head != null && head.getPostingList().isEmpty()) {
            head = head.getNext();
            size--;
            removed++;
        }

        WordNode current = head;

        while (current != null && current.getNext() != null) {

            if (current.getNext().getPostingList().isEmpty()) {
                current.setNext(current.getNext().getNext());
                size--;
                removed++;
            } else {
                current = current.getNext();
            }
        }

        return removed;
    }
}
