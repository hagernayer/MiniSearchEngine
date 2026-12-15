// A tiny linked list of Strings (used to remember deleted document titles).
public class StringList {

    private static class Item {
        final String value;
        Item next;

        Item(String value) {
            this.value = value;
        }
    }

    private Item head;
    private Item tail;
    private int size;

    public void add(String value) {

        Item item = new Item(value);

        if (head == null) {
            head = item;
            tail = item;
        } else {
            tail.next = item;
            tail = item;
        }

        size++;
    }

    // Remove a value (used when a deleted document is added again)
    public boolean remove(String value) {

        Item previous = null;
        Item current = head;

        while (current != null) {

            if (current.value.equals(value)) {

                if (previous == null) {
                    head = current.next;
                } else {
                    previous.next = current.next;
                }

                if (current == tail) {
                    tail = previous;
                }

                size--;
                return true;
            }

            previous = current;
            current = current.next;
        }

        return false;
    }

    public boolean contains(String value) {

        Item current = head;

        while (current != null) {

            if (current.value.equals(value)) {
                return true;
            }

            current = current.next;
        }

        return false;
    }

    public String[] toArray() {

        String[] items = new String[size];

        Item current = head;
        int i = 0;

        while (current != null) {
            items[i++] = current.value;
            current = current.next;
        }

        return items;
    }
}
