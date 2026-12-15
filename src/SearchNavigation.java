// Back / Forward navigation using two stacks + the current search.
public class SearchNavigation {

    private SearchHistoryStack backStack;
    private SearchHistoryStack forwardStack;
    private String currentSearch;

    public SearchNavigation() {
        this.backStack = new SearchHistoryStack();
        this.forwardStack = new SearchHistoryStack();
        this.currentSearch = null;
    }

    // A new search was performed
    public void visit(String word) {

        if (currentSearch != null) {
            backStack.push(currentSearch);
        }

        currentSearch = word;

        // A new search clears the Forward history
        forwardStack = new SearchHistoryStack();
    }

    // Returns the previous search, or null if there is none
    public String back() {

        if (backStack.isEmpty()) {
            return null;
        }

        forwardStack.push(currentSearch);
        currentSearch = backStack.pop();

        return currentSearch;
    }

    // Returns the next search, or null if there is none
    public String forward() {

        if (forwardStack.isEmpty()) {
            return null;
        }

        backStack.push(currentSearch);
        currentSearch = forwardStack.pop();

        return currentSearch;
    }

    public boolean canGoBack() {
        return !backStack.isEmpty();
    }

    public boolean canGoForward() {
        return !forwardStack.isEmpty();
    }

    public String getCurrentSearch() {
        return currentSearch;
    }
}
