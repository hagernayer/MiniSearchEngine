public class Main {

    public static void main(String[] args) {

        // Load documents from files
        DocumentLinkedList documents = DocumentLoader.loadDocuments();

        // Start traversing the linked list
        Node current = documents.head;

        while (current != null) {

            Document doc = current.data;

            System.out.println("\nDocument: " + doc.title);

            // Process document content
            String[] words = TextProcessor.processText(doc.content);

            // Print processed words
            for (int i = 0; i < words.length; i++) {
                System.out.println(words[i]);
            }

            current = current.next;
        }
    }
}
