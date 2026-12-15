// A Stack (LIFO): the last search is the first one removed.
public class SearchHistoryStack {

    private SearchHistoryNode top;
    private int size;

    public SearchHistoryStack() {
        this.top = null;
        this.size = 0;
    }

    public boolean isEmpty() {
        return top == null;
    }

    public int getSize() {
        return size;
    }

    public void push(String word) {

        SearchHistoryNode newNode = new SearchHistoryNode(word);

        newNode.setNext(top);
        top = newNode;

        size++;
    }

    // Look at the last search without removing it
    public String peek() {
        return isEmpty() ? null : top.getSearchWord();
    }

    // Remove and return the last search (null if empty)
    public String pop() {

        if (isEmpty()) {
            return null;
        }

        String removed = top.getSearchWord();

        top = top.getNext();
        size--;

        return removed;
    }

    // All searches, newest first
    public String[] toArray() {

        String[] items = new String[size];

        SearchHistoryNode current = top;
        int i = 0;

        while (current != null) {
            items[i++] = current.getSearchWord();
            current = current.getNext();
        }

        return items;
    }
}
