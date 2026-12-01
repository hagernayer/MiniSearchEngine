import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class DocumentLoader {

    public static DocumentLinkedList loadDocuments() {

        // Create an empty Linked List
        DocumentLinkedList documents = new DocumentLinkedList();

        // Set the initial ID
        int id = 1;

        // Get the documents folder
        File folder = new File("documents");

        // Get all files inside the folder
        File[] files = folder.listFiles();

        // Check if the folder exists
        if (files == null) {
            System.out.println("Cannot find documents folder!");
            return documents;
        }

        // Loop through all files
        for (File file : files) {

            // Check if the current item is a TXT file
            if (file.isFile() && file.getName().toLowerCase().endsWith(".txt")) {

                try {

                    // Read the file content
                    String content = Files.readString(file.toPath());

                    // Create a Document object
                    Document document = new Document(
                            id,
                            file.getName(),
                            content);

                    // Add the document to the Linked List
                    documents.append(document);

                    // Print success message
                    System.out.println("Loaded: " + file.getName());

                    // Increase ID
                    id++;

                } catch (IOException e) {

                    System.out.println("Error reading: " + file.getName());
                    e.printStackTrace();

                }
            }
        }

        return documents;
    }
}