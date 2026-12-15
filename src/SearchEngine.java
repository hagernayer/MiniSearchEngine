// The "brain" of the program. It owns all the data structures and never prints
// anything, so the console menu (Main) and a future GUI can both use it.
public class SearchEngine {

    private static final int TOP_N = 5;

    private final Storage storage;
    private final DocumentLinkedList documents;
    private final InvertedIndex index;
    private final SearchQueryQueue queue;
    private final SearchHistoryStack history;
    private SearchNavigation navigation;

    public SearchEngine(String documentsFolder, String dataFolder) {

        storage = new Storage(documentsFolder, dataFolder);
        index = new InvertedIndex();
        queue = new SearchQueryQueue();
        history = new SearchHistoryStack();

        // Read data once at the beginning
        documents = storage.loadDocuments();
        index.buildIndex(documents);
        storage.loadHistory(history);

        rebuildNavigation();
    }

    // ---------- Searching ----------

    // Clean the query and turn it into one normalized string (null if nothing is left)
    private String normalize(String query) {

        String[] words = TextProcessor.processText(query);

        if (words.length == 0) {
            return null;
        }

        return String.join(" ", words);
    }

    // Perform a new search and record it in the history.
    // Returns null if the query is invalid, otherwise the Top-5 results.
    public SearchResult[] search(String query) {

        String key = normalize(query);

        if (key == null) {
            return null;
        }

        history.push(key);
        navigation.visit(key);

        return runSearch(key);
    }

    // Core search: look every word up in the index and add the scores of each document
    private SearchResult[] runSearch(String key) {

        String[] words = TextProcessor.processText(key);
        boolean multiWord = words.length > 1;

        SearchResultList results = new SearchResultList();

        for (String word : words) {

            PostingList postings = index.getPostings(word);

            if (postings == null) {
                continue;
            }

            PostingNode posting = postings.getHead();

            while (posting != null) {

                if (multiWord) {
                    results.addOrMerge(posting.getDocumentId(), posting.getFrequency());
                } else {
                    results.add(new SearchResult(posting.getDocumentId(), null, posting.getFrequency()));
                }

                posting = posting.getNext();
            }
        }

        SearchResult[] top = results.getTopResults(TOP_N);

        // Attach titles only to the (at most 5) winners
        for (int i = 0; i < top.length; i++) {

            Document doc = documents.searchById(top[i].getDocumentId());

            String title = (doc == null) ? "(deleted)" : doc.getTitle();

            top[i] = new SearchResult(top[i].getDocumentId(), title, top[i].getScore());
        }

        return top;
    }

    // ---------- History / Undo / Back / Forward ----------

    // Newest first
    public String[] getHistory() {
        return history.toArray();
    }

    // Undo: remove the most recent search from the history.
    // Returns the removed search, or null if the history is empty.
    public String undo() {

        String removed = history.pop();

        if (removed != null) {
            rebuildNavigation();   // keep Back/Forward consistent with the history
        }

        return removed;
    }

    // Navigation = every search in the history, oldest to newest
    private void rebuildNavigation() {

        navigation = new SearchNavigation();

        String[] newestFirst = history.toArray();

        for (int i = newestFirst.length - 1; i >= 0; i--) {
            navigation.visit(newestFirst[i]);
        }
    }

    public String getCurrentSearch() {
        return navigation.getCurrentSearch();
    }

    public boolean canGoBack() {
        return navigation.canGoBack();
    }

    public boolean canGoForward() {
        return navigation.canGoForward();
    }

    public boolean canUndo() {
        return !history.isEmpty();
    }

    // Results of the search we are currently on (null if there is none)
    public SearchResult[] showCurrent() {

        String current = navigation.getCurrentSearch();

        return current == null ? null : runSearch(current);
    }

    // Go back: returns null if there is no previous search
    public SearchResult[] back() {

        String previous = navigation.back();

        return previous == null ? null : runSearch(previous);
    }

    // Go forward: returns null if there is no next search
    public SearchResult[] forward() {

        String next = navigation.forward();

        return next == null ? null : runSearch(next);
    }

    // ---------- Query queue ----------

    // Returns the cleaned query that was queued, or null if it was invalid
    public String enqueueQuery(String query) {

        String key = normalize(query);

        if (key != null) {
            queue.enqueue(key);
        }

        return key;
    }

    public boolean hasPendingQueries() {
        return !queue.isEmpty();
    }

    // Oldest first
    public String[] getPendingQueries() {
        return queue.toArray();
    }

    // Take the next query out of the queue (null if empty)
    public String pollQuery() {
        return queue.dequeue();
    }

    // ---------- Documents ----------

    public int getDocumentCount() {
        return documents.getSize();
    }

    // Find one document (null if it does not exist)
    public Document getDocument(int id) {
        return documents.searchById(id);
    }

    // All documents in order
    public Document[] getDocuments() {

        Document[] all = new Document[documents.getSize()];

        Node current = documents.getHead();
        int i = 0;

        while (current != null) {
            all[i++] = current.getData();
            current = current.getNext();
        }

        return all;
    }

    public int getWordCount() {
        return index.getWordCount();
    }

    // Add a new document (a .txt file that is inside the documents folder).
    // Throws IllegalArgumentException with a message the user can read if it fails.
    public Document addDocument(String fileName) {

        String title = fileName == null ? "" : fileName.trim();

        if (title.isEmpty()) {
            throw new IllegalArgumentException("Please enter a file name!");
        }

        if (title.contains("/") || title.contains("\\")) {
            throw new IllegalArgumentException(
                    "Enter the file name only. The file must be inside the 'documents' folder.");
        }

        if (!title.toLowerCase().endsWith(".txt")) {
            title = title + ".txt";
        }

        if (documents.searchByTitle(title) != null) {
            throw new IllegalArgumentException("This document is already loaded!");
        }

        Document doc = storage.addDocument(title);

        if (doc == null) {
            throw new IllegalArgumentException("File not found in the 'documents' folder!");
        }

        documents.append(doc);
        index.indexDocument(doc);

        return doc;
    }

    // Returns the deleted document, or null if the id does not exist
    public Document deleteDocument(int id) {

        Document doc = documents.searchById(id);

        if (doc == null) {
            return null;
        }

        documents.deleteById(id);
        index.removeDocument(id);
        storage.markDeleted(doc.getTitle());

        return doc;
    }

    // Delete the word at a position (1 = first word) inside one document.
    // The .txt file is rewritten and the document is re-indexed, so searches
    // immediately stop finding the removed word. Returns the removed word.
    // Throws IllegalArgumentException with a message the user can read if it fails.
    public String deleteWordAt(int documentId, int position) {

        Document doc = documents.searchById(documentId);

        if (doc == null) {
            throw new IllegalArgumentException("Document Not Found!");
        }

        String content = doc.getContent();
        int total = TextProcessor.countWords(content);

        if (total == 0) {
            throw new IllegalArgumentException("This document has no words.");
        }

        if (position < 1 || position > total) {
            throw new IllegalArgumentException(
                    "Position must be between 1 and " + total + ".");
        }

        String removed = TextProcessor.wordAt(content, position);
        String newContent = TextProcessor.removeWordAt(content, position);

        // Write the file first: if that fails, nothing in memory has changed
        if (!storage.saveDocumentContent(doc.getTitle(), newContent)) {
            throw new IllegalArgumentException("Could not write the file '" + doc.getTitle() + "'.");
        }

        doc.setContent(newContent);
        index.removeDocument(documentId);
        index.indexDocument(doc);

        return removed;
    }

    // ---------- Saving ----------

    // Save everything at the end of the program
    public void save() {
        storage.saveDocuments(documents);
        storage.saveHistory(history);
    }
}
