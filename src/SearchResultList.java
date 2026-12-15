public class SearchResultList {

    private SearchResultNode head;
    private SearchResultNode tail;
    private int size;

    public SearchResultList() {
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

    // Append a result (O(1))
    public void add(SearchResult result) {

        SearchResultNode newNode = new SearchResultNode(result);

        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            tail.setNext(newNode);
            tail = newNode;
        }

        size++;
    }

    // Used for multi-word queries: if the document is already in the list,
    // add to its score, otherwise add it as a new result.
    public void addOrMerge(int documentId, int score) {

        SearchResultNode current = head;

        while (current != null) {

            if (current.getData().getDocumentId() == documentId) {
                current.getData().addScore(score);
                return;
            }

            current = current.getNext();
        }

        add(new SearchResult(documentId, null, score));
    }

    // Extract only the best n results (highest score first) in ONE pass.
    // We keep a small sorted array of size n instead of sorting everything,
    // so the cost is O(size * n) instead of O(size^2).
    public SearchResult[] getTopResults(int n) {

        SearchResult[] top = new SearchResult[n];
        int count = 0;

        SearchResultNode current = head;

        while (current != null) {

            SearchResult candidate = current.getData();

            // Find where the candidate belongs (after results with a score >= its own)
            int position = count;

            while (position > 0 && top[position - 1].getScore() < candidate.getScore()) {
                position--;
            }

            // Not good enough to enter the top n
            if (position < n) {

                int last = Math.min(count, n - 1);

                // Shift worse results one step down
                for (int i = last; i > position; i--) {
                    top[i] = top[i - 1];
                }

                top[position] = candidate;

                if (count < n) {
                    count++;
                }
            }

            current = current.getNext();
        }

        SearchResult[] result = new SearchResult[count];

        for (int i = 0; i < count; i++) {
            result[i] = top[i];
        }

        return result;
    }
}
