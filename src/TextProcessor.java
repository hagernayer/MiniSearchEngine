public class TextProcessor {

    // Lowercase, remove punctuation, split into words.
    // Returns only real words (never empty strings).
    public static String[] processText(String content) {

        if (content == null) {
            return new String[0];
        }

        // Step 1: lowercase
        String lower = content.toLowerCase();

        // Step 2: keep only letters, digits and spaces
        String cleaned = lower.replaceAll("[^\\p{L}\\p{N}\\s]", "").trim();

        if (cleaned.isEmpty()) {
            return new String[0];
        }

        // Step 3: split on any whitespace
        return cleaned.split("\\s+");
    }
}
