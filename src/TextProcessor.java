public class TextProcessor {

    public static String[] processText(String content) {

        // Step 1: Convert text to lowercase
        String result = content.toLowerCase();

        // Step 2: Remove punctuation
        String cleaned = result.replaceAll("[^a-z0-9\\s]", "");

        // Step 3: Split text into words
        String[] words = cleaned.trim().split("\\s+");

        return words;
    }
}