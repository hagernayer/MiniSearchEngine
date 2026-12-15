import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TextProcessor {

    private static final Pattern CHUNK = Pattern.compile("\\S+");
    private static final Pattern LETTER_OR_DIGIT = Pattern.compile("[\\p{L}\\p{N}]");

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

    // ---------- Word positions (used to delete a word at a given position) ----------

    // A "word" here is exactly what processText turns into one index word:
    // a piece of text between spaces that contains at least one letter or digit.
    // Returns {start, end} (end is exclusive) of every word, in order.
    // Position 1 = ranges[0].
    public static int[][] wordRanges(String content) {

        if (content == null) {
            return new int[0][];
        }

        int count = 0;
        Matcher matcher = CHUNK.matcher(content);

        while (matcher.find()) {
            if (isWord(matcher.group())) {
                count++;
            }
        }

        int[][] ranges = new int[count][2];
        int i = 0;

        matcher.reset();

        while (matcher.find()) {
            if (isWord(matcher.group())) {
                ranges[i][0] = matcher.start();
                ranges[i][1] = matcher.end();
                i++;
            }
        }

        return ranges;
    }

    public static int countWords(String content) {
        return wordRanges(content).length;
    }

    // The word at a position (1-based) exactly as written in the text, or null
    public static String wordAt(String content, int position) {

        int[][] ranges = wordRanges(content);

        if (position < 1 || position > ranges.length) {
            return null;
        }

        return content.substring(ranges[position - 1][0], ranges[position - 1][1]);
    }

    // Returns the text without the word at that position (1-based), or null if
    // the position does not exist. Line breaks are kept; only the spaces that
    // belonged to the word are removed so no double spaces are left behind.
    public static String removeWordAt(String content, int position) {

        int[][] ranges = wordRanges(content);

        if (position < 1 || position > ranges.length) {
            return null;
        }

        int start = ranges[position - 1][0];
        int end = ranges[position - 1][1];

        int after = end;
        while (after < content.length() && isInlineSpace(content.charAt(after))) {
            after++;
        }

        if (after > end) {
            end = after;                       // "a b c" -> remove "b "
        } else {
            while (start > 0 && isInlineSpace(content.charAt(start - 1))) {
                start--;                       // last word on the line -> remove the space before it
            }
        }

        return content.substring(0, start) + content.substring(end);
    }

    private static boolean isWord(String chunk) {
        return LETTER_OR_DIGIT.matcher(chunk).find();
    }

    private static boolean isInlineSpace(char c) {
        return c == ' ' || c == '\t';
    }
}
