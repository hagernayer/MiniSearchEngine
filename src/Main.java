import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        SearchEngine engine = new SearchEngine("documents", "data");

        System.out.println("Documents loaded: " + engine.getDocumentCount());
        System.out.println("Words indexed:    " + engine.getWordCount());

        boolean running = true;

        while (running) {

            printMenu();

            if (!input.hasNextLine()) {
                break;   // no more input
            }

            String line = input.nextLine().trim();
            int choice;

            try {
                choice = Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number!");
                continue;
            }

            switch (choice) {

                case 1: {   // Search
                    System.out.print("Enter search query: ");
                    SearchResult[] results = engine.search(readLine(input));

                    if (results == null) {
                        System.out.println("Please enter a valid search query!");
                    } else {
                        printResults(results);
                    }
                    break;
                }

                case 2: {   // History
                    String[] history = engine.getHistory();

                    if (history.length == 0) {
                        System.out.println("No search history available!");
                    } else {
                        System.out.println("\n===== Search History (newest first) =====");
                        for (int i = 0; i < history.length; i++) {
                            System.out.println((i + 1) + ". " + history[i]);
                        }
                    }
                    break;
                }

                case 3: {   // Undo
                    String removed = engine.undo();

                    if (removed == null) {
                        System.out.println("Search history is empty!");
                        break;
                    }

                    System.out.println("Last search removed: " + removed);

                    SearchResult[] results = engine.showCurrent();

                    if (results == null) {
                        System.out.println("No previous search available!");
                    } else {
                        System.out.println("Previous search: " + engine.getCurrentSearch());
                        printResults(results);
                    }
                    break;
                }

                case 4: {   // Back
                    SearchResult[] results = engine.back();

                    if (results == null) {
                        System.out.println("No previous search!");
                    } else {
                        System.out.println("Back to: " + engine.getCurrentSearch());
                        printResults(results);
                    }
                    break;
                }

                case 5: {   // Forward
                    SearchResult[] results = engine.forward();

                    if (results == null) {
                        System.out.println("No next search!");
                    } else {
                        System.out.println("Forward to: " + engine.getCurrentSearch());
                        printResults(results);
                    }
                    break;
                }

                case 6: {   // Add query to queue
                    System.out.print("Enter search query: ");
                    String queued = engine.enqueueQuery(readLine(input));

                    if (queued == null) {
                        System.out.println("Please enter a valid search query!");
                    } else {
                        System.out.println("Query added: " + queued);
                    }
                    break;
                }

                case 7: {   // Show queue
                    String[] pending = engine.getPendingQueries();

                    if (pending.length == 0) {
                        System.out.println("Queue is empty!");
                    } else {
                        System.out.println("\n===== Pending Queries =====");
                        for (int i = 0; i < pending.length; i++) {
                            System.out.println((i + 1) + ". " + pending[i]);
                        }
                    }
                    break;
                }

                case 8: {   // Execute next query
                    if (!engine.hasPendingQueries()) {
                        System.out.println("No pending search queries!");
                    } else {
                        executeNext(engine);
                    }
                    break;
                }

                case 9: {   // Execute all queries
                    if (!engine.hasPendingQueries()) {
                        System.out.println("No pending search queries!");
                    }

                    while (engine.hasPendingQueries()) {
                        executeNext(engine);
                    }
                    break;
                }

                case 10: {  // Delete document
                    System.out.print("Enter Document ID to delete: ");

                    try {
                        int id = Integer.parseInt(readLine(input).trim());
                        Document deleted = engine.deleteDocument(id);

                        if (deleted == null) {
                            System.out.println("Document Not Found!");
                        } else {
                            System.out.println("Deleted Document: " + deleted.getTitle());
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Please enter a valid ID!");
                    }
                    break;
                }

                case 11: {  // Add document
                    System.out.print("Enter file name (inside the 'documents' folder): ");

                    try {
                        Document added = engine.addDocument(readLine(input));
                        System.out.println("Added: " + added.getTitle()
                                + " (Document ID: " + added.getId() + ")");
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                }

                case 12: {  // Delete a word at a position
                    System.out.print("Enter Document ID: ");

                    try {
                        int id = Integer.parseInt(readLine(input).trim());
                        Document doc = engine.getDocument(id);

                        if (doc == null) {
                            System.out.println("Document Not Found!");
                            break;
                        }

                        printNumberedWords(doc);

                        System.out.print("Enter the word position to delete: ");
                        int position = Integer.parseInt(readLine(input).trim());

                        String removed = engine.deleteWordAt(id, position);
                        System.out.println("Deleted \"" + removed + "\" (position " + position
                                + ") from " + doc.getTitle());

                    } catch (NumberFormatException e) {
                        System.out.println("Please enter a valid number!");
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                }

                case 0:
                    running = false;
                    break;

                default:
                    System.out.println("Invalid choice!");
            }
        }

        // Save data once at the end
        engine.save();
        System.out.println("Data saved. Goodbye!");

        input.close();
    }

    private static void printMenu() {
        System.out.println("\n========== MINI SEARCH ENGINE ==========");
        System.out.println("1. Search");
        System.out.println("2. Show Search History");
        System.out.println("3. Undo Last Search");
        System.out.println("4. Back");
        System.out.println("5. Forward");
        System.out.println("6. Add Query to Queue");
        System.out.println("7. Show Pending Queries");
        System.out.println("8. Execute Next Query");
        System.out.println("9. Execute All Queries");
        System.out.println("10. Delete Document");
        System.out.println("11. Add Document");
        System.out.println("12. Delete Word at Position");
        System.out.println("0. Exit (saves data)");
        System.out.print("\nEnter your choice: ");
    }

    // Print the words of a document with their positions: 1:Java 2:is 3:a ...
    private static void printNumberedWords(Document doc) {

        String content = doc.getContent();
        int[][] ranges = TextProcessor.wordRanges(content);

        System.out.println("\n===== " + doc.getTitle() + " (" + ranges.length + " words) =====");

        StringBuilder line = new StringBuilder();

        for (int i = 0; i < ranges.length; i++) {
            line.append(i + 1).append(':')
                .append(content, ranges[i][0], ranges[i][1]).append("  ");

            if ((i + 1) % 6 == 0) {
                System.out.println(line);
                line.setLength(0);
            }
        }

        if (line.length() > 0) {
            System.out.println(line);
        }
    }

    private static String readLine(Scanner input) {
        return input.hasNextLine() ? input.nextLine() : "";
    }

    private static void executeNext(SearchEngine engine) {
        String query = engine.pollQuery();
        System.out.println("\nExecuting query: " + query);
        printResults(engine.search(query));
    }

    private static void printResults(SearchResult[] results) {

        if (results == null || results.length == 0) {
            System.out.println("No Results Found!");
            return;
        }

        System.out.println("\n===== Top " + results.length + " Results =====");

        for (int i = 0; i < results.length; i++) {
            System.out.println((i + 1) + ". " + results[i].getTitle()
                    + "  (Document ID: " + results[i].getDocumentId()
                    + ", Score: " + results[i].getScore() + ")");
        }
    }
}
