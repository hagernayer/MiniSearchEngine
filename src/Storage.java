import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;

// Reads data ONCE at startup and saves it at the end (file streams, no database).
//
// data/documents.meta   ->  NEXT|<next id>
//                           DOC|<id>|<file name>
//                           DELETED|<file name>
// data/history.txt      ->  one search per line, oldest first
public class Storage {

    private final String documentsFolder;
    private final String dataFolder;

    private int nextId = 1;
    private final StringList deletedTitles = new StringList();

    public Storage(String documentsFolder, String dataFolder) {
        this.documentsFolder = documentsFolder;
        this.dataFolder = dataFolder;
    }

    // ---------- Documents ----------

    public DocumentLinkedList loadDocuments() {

        DocumentLinkedList documents = new DocumentLinkedList();
        StringList loadedTitles = new StringList();

        // 1) Documents we already knew about keep their old ids
        File metaFile = new File(dataFolder, "documents.meta");

        if (metaFile.exists()) {

            try (BufferedReader reader = new BufferedReader(
                    new FileReader(metaFile, StandardCharsets.UTF_8))) {

                String line;

                while ((line = reader.readLine()) != null) {

                    if (line.startsWith("NEXT|")) {

                        nextId = Integer.parseInt(line.substring(5).trim());

                    } else if (line.startsWith("DELETED|")) {

                        deletedTitles.add(line.substring(8));

                    } else if (line.startsWith("DOC|")) {

                        String[] parts = line.split("\\|", 3);

                        if (parts.length == 3) {

                            int id = Integer.parseInt(parts[1].trim());
                            String title = parts[2];

                            Document doc = readDocument(id, title);

                            if (doc != null) {
                                documents.append(doc);
                                loadedTitles.add(title);
                            }
                        }
                    }
                }

            } catch (IOException | NumberFormatException e) {
                System.out.println("Could not read " + metaFile.getPath() + ": " + e.getMessage());
            }
        }

        // 2) New files in the folder get new ids (sorted by name, so ids are stable)
        File[] files = new File(documentsFolder).listFiles();

        if (files == null) {
            System.out.println("Cannot find the '" + documentsFolder + "' folder!");
            return documents;
        }

        Arrays.sort(files, (a, b) -> a.getName().compareTo(b.getName()));

        for (File file : files) {

            String name = file.getName();

            if (!file.isFile() || !name.toLowerCase().endsWith(".txt")) {
                continue;
            }

            if (loadedTitles.contains(name) || deletedTitles.contains(name)) {
                continue;
            }

            Document doc = readDocument(nextId, name);

            if (doc != null) {
                documents.append(doc);
                nextId++;
            }
        }

        return documents;
    }

    private Document readDocument(int id, String title) {

        File file = new File(documentsFolder, title);

        if (!file.isFile()) {
            return null;
        }

        try {
            return new Document(id, title, Files.readString(file.toPath()));
        } catch (IOException e) {
            System.out.println("Error reading: " + title);
            return null;
        }
    }

    // Read a NEW document from the documents folder and give it the next id.
    // Returns null if the file does not exist or cannot be read.
    // If this title was deleted before, adding it again cancels the deletion.
    public Document addDocument(String title) {

        Document doc = readDocument(nextId, title);

        if (doc != null) {
            nextId++;
            deletedTitles.remove(title);
        }

        return doc;
    }

    // Write the new text of a document back to its .txt file.
    // Returns false if the file could not be written.
    public boolean saveDocumentContent(String title, String content) {

        try {
            Files.writeString(new File(documentsFolder, title).toPath(), content);
            return true;
        } catch (IOException e) {
            System.out.println("Could not write " + title + ": " + e.getMessage());
            return false;
        }
    }

    public void markDeleted(String title) {
        deletedTitles.add(title);
    }

    public void saveDocuments(DocumentLinkedList documents) {

        File folder = new File(dataFolder);
        folder.mkdirs();

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(new File(folder, "documents.meta"), StandardCharsets.UTF_8))) {

            writer.write("NEXT|" + nextId);
            writer.newLine();

            Node current = documents.getHead();

            while (current != null) {
                Document doc = current.getData();
                writer.write("DOC|" + doc.getId() + "|" + doc.getTitle());
                writer.newLine();
                current = current.getNext();
            }

            for (String title : deletedTitles.toArray()) {
                writer.write("DELETED|" + title);
                writer.newLine();
            }

        } catch (IOException e) {
            System.out.println("Could not save documents: " + e.getMessage());
        }
    }

    // ---------- Search history ----------

    public void loadHistory(SearchHistoryStack history) {

        File file = new File(dataFolder, "history.txt");

        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file, StandardCharsets.UTF_8))) {

            String line;

            // File is oldest-first, so pushing in order leaves the newest on top
            while ((line = reader.readLine()) != null) {

                if (!line.trim().isEmpty()) {
                    history.push(line.trim());
                }
            }

        } catch (IOException e) {
            System.out.println("Could not read history: " + e.getMessage());
        }
    }

    public void saveHistory(SearchHistoryStack history) {

        File folder = new File(dataFolder);
        folder.mkdirs();

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(new File(folder, "history.txt"), StandardCharsets.UTF_8))) {

            String[] newestFirst = history.toArray();

            // write oldest first
            for (int i = newestFirst.length - 1; i >= 0; i--) {
                writer.write(newestFirst[i]);
                writer.newLine();
            }

        } catch (IOException e) {
            System.out.println("Could not save history: " + e.getMessage());
        }
    }
}
