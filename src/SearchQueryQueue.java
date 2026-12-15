// A Queue (FIFO): queries are handled in the order they arrived.
public class SearchQueryQueue {

    private SearchQueryNode front;
    private SearchQueryNode rear;
    private int size;

    public SearchQueryQueue() {
        this.front = null;
        this.rear = null;
        this.size = 0;
    }

    public boolean isEmpty() {
        return front == null;
    }

    public int getSize() {
        return size;
    }

    public void enqueue(String word) {

        SearchQueryNode newNode = new SearchQueryNode(word);

        if (isEmpty()) {
            front = newNode;
            rear = newNode;
        } else {
            rear.setNext(newNode);
            rear = newNode;
        }

        size++;
    }

    // Remove and return the oldest query (null if empty)
    public String dequeue() {

        if (isEmpty()) {
            return null;
        }

        String removed = front.getSearchWord();

        front = front.getNext();

        if (front == null) {
            rear = null;
        }

        size--;

        return removed;
    }

    // All waiting queries, oldest first
    public String[] toArray() {

        String[] items = new String[size];

        SearchQueryNode current = front;
        int i = 0;

        while (current != null) {
            items[i++] = current.getSearchWord();
            current = current.getNext();
        }

        return items;
    }
}
