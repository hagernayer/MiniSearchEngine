public class TestWordLinkedList {

    public static void main(String[] args) {

        WordLinkedList words = new WordLinkedList();

        // Add words
        words.add("java");
        words.add("python");
        words.add("html");
        words.add("java"); // Duplicate word

        // Display all words
        System.out.println("===== Word Linked List =====");
        words.display();

        // Test search
        System.out.println("\n===== Search Test =====");

        WordNode result = words.search("java");

        if (result != null) {
            System.out.println("Word found: " + result.word);
        } else {
            System.out.println("Word not found");
        }

        // Test getSize
        System.out.println("\nSize: " + words.getSize());

        // Test isEmpty
        System.out.println("Is Empty: " + words.isEmpty());
    }
}