public class Main {

    public static void main(String[] args) {

        // Step 1: Load documents from files
        DocumentLinkedList documents = DocumentLoader.loadDocuments();

        System.out.println("===== Documents Loaded =====");
        System.out.println("Number of Documents: "
                + documents.getSize());

        // Step 2: Display loaded documents
        documents.traverse();

        // Step 3: Create Inverted Index
        InvertedIndex index = new InvertedIndex();

        // Step 4: Build the index
        index.buildIndex(documents);

        // Step 5: Display the Inverted Index
        System.out.println("\n===== Inverted Index =====");
        index.display();

        // Step 6: Search for a word
        System.out.println("\n===== Search =====");

        index.searchWord("java");
    }
}
