// Hash table with custom chaining.
// An array of buckets; each bucket is a linked list (chain) of words.
// A word goes to bucket = hash(word) % number of buckets,
// so lookups take O(1) on average instead of scanning every word.
public class WordHashTable {

    private static final int INITIAL_CAPACITY = 16;
    private static final double MAX_LOAD_FACTOR = 0.75;

    private WordLinkedList[] buckets;
    private int size;   // number of distinct words

    public WordHashTable() {
        this.buckets = createBuckets(INITIAL_CAPACITY);
        this.size = 0;
    }

    private WordLinkedList[] createBuckets(int capacity) {

        WordLinkedList[] array = new WordLinkedList[capacity];

        for (int i = 0; i < capacity; i++) {
            array[i] = new WordLinkedList();
        }

        return array;
    }

    // Hash function: turns a word into a bucket number
    private int indexFor(String word) {

        int hash = 0;

        for (int i = 0; i < word.length(); i++) {
            hash = hash * 31 + word.charAt(i);
        }

        // clear the sign bit so the result is never negative
        return (hash & 0x7fffffff) % buckets.length;
    }

    public int getSize() {
        return size;
    }

    public int getCapacity() {
        return buckets.length;
    }

    // Find a word (null if it does not exist)
    public WordNode get(String word) {
        return buckets[indexFor(word)].search(word);
    }

    // Find a word, or create it if it does not exist
    public WordNode getOrCreate(String word) {

        WordNode existing = get(word);

        if (existing != null) {
            return existing;
        }

        // Too many words per bucket makes chains long, so grow the table
        if (size + 1 > buckets.length * MAX_LOAD_FACTOR) {
            resize();
        }

        WordNode created = new WordNode(word);
        buckets[indexFor(word)].addFirst(created);
        size++;

        return created;
    }

    // Double the number of buckets and move every word to its new bucket
    private void resize() {

        WordLinkedList[] oldBuckets = buckets;
        buckets = createBuckets(oldBuckets.length * 2);

        for (WordLinkedList chain : oldBuckets) {

            WordNode current = chain.getHead();

            while (current != null) {

                WordNode next = current.getNext();   // save before relinking
                buckets[indexFor(current.getWord())].addFirst(current);
                current = next;
            }
        }
    }

    // Remove a document from every posting list, then drop words left empty
    public void removeDocument(int documentId) {

        for (WordLinkedList chain : buckets) {

            WordNode current = chain.getHead();

            while (current != null) {
                current.getPostingList().deleteByDocumentId(documentId);
                current = current.getNext();
            }
        }

        for (WordLinkedList chain : buckets) {
            size -= chain.removeEmptyWords();
        }
    }
}
