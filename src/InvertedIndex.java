public class InvertedIndex {

    WordLinkedList words;

    public InvertedIndex() {
        this.words = new WordLinkedList();
    }

    // Add word
    public void addWord(String word, int documentId, int frequency) {

        WordNode result = words.search(word);

        if (result == null) {
            result = words.add(word);
        }

        result.postingList.add(documentId, frequency);
    }

    // Build Inverted Index
    public void buildIndex(DocumentLinkedList documents) {

        Node current = documents.head;

        while (current != null) {

            Document doc = current.data;

            String[] tokens = TextProcessor.processText(doc.content);

            for (int i = 0; i < tokens.length; i++) {

                if (tokens[i].isEmpty()) {
                    continue;
                }

                boolean alreadyCounted = false;

                // Check if word appeared before
                for (int k = 0; k < i; k++) {

                    if (tokens[i].equals(tokens[k])) {
                        alreadyCounted = true;
                        break;
                    }
                }

                if (!alreadyCounted) {

                    int frequency = 0;

                    // Count word frequency
                    for (int j = 0; j < tokens.length; j++) {

                        if (tokens[i].equals(tokens[j])) {
                            frequency++;
                        }
                    }

                    addWord(tokens[i], doc.id, frequency);
                }
            }

            current = current.next;
        }
    }

    // Search for a word
    public void searchWord(String word) {

        WordNode result = words.search(word.toLowerCase());

        if (result == null) {
            System.out.println("Word not found");
            return;
        }

        System.out.println("Word: " + word);
        result.postingList.display();
    }

    // Display entire index
    public void display() {
        words.display();
    }
}