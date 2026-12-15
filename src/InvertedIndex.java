// Maps word -> posting list (document id + frequency) using a hash table.
public class InvertedIndex {

    private final WordHashTable table;

    public InvertedIndex() {
        this.table = new WordHashTable();
    }

    public void addWord(String word, int documentId, int frequency) {
        table.getOrCreate(word).getPostingList().add(documentId, frequency);
    }

    // Build the index from all documents (call once)
    public void buildIndex(DocumentLinkedList documents) {

        Node current = documents.getHead();

        while (current != null) {
            indexDocument(current.getData());
            current = current.getNext();
        }
    }

    // Index ONE document completely (used by buildIndex and when adding a document).
    // Each document must be indexed in one go, only once.
    public void indexDocument(Document doc) {

        String[] tokens = TextProcessor.processText(doc.getContent());

        // Every occurrence adds 1, the posting list accumulates the count
        for (String token : tokens) {
            addWord(token, doc.getId(), 1);
        }
    }

    // O(1) average lookup. Returns null if the word is not indexed.
    public PostingList getPostings(String word) {

        WordNode node = table.get(word);

        return node == null ? null : node.getPostingList();
    }

    public void removeDocument(int documentId) {
        table.removeDocument(documentId);
    }

    public int getWordCount() {
        return table.getSize();
    }
}
