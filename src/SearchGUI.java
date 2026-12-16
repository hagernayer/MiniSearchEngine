import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;

// The window. It only shows things and forwards clicks to the SearchEngine;
// all the real work (index, stacks, queue, saving) stays inside the engine.
public class SearchGUI extends JFrame {

    private final SearchEngine engine;
    private final File documentsFolder;

    // Search area
    private final JTextField searchField = new JTextField() {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            // Gray hint while the box is empty
            if (getText().isEmpty() && !isFocusOwner()) {
                g.setColor(Color.GRAY);
                g.setFont(getFont());
                g.drawString("Search the documents...", getInsets().left + 2,
                        (getHeight() + g.getFontMetrics().getAscent() - g.getFontMetrics().getDescent()) / 2);
            }
        }
    };
    private final JButton searchButton = new JButton("Search");
    private final JButton queueButton = new JButton("Add to Queue");

    // Navigation
    private final JButton backButton = new JButton("\u2190 Back");
    private final JButton forwardButton = new JButton("Forward \u2192");
    private final JButton undoButton = new JButton("Undo Last Search");
    private final JLabel statsLabel = new JLabel();

    // Results
    private final JLabel resultsLabel = new JLabel("Type a word and press Search");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] { "Rank", "Title", "Document ID", "Score" }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable resultsTable = new JTable(tableModel) {
        @Override
        public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer, int row, int column) {

            Component c = super.prepareRenderer(renderer, row, column);

            if (!isRowSelected(row)) {
                c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(243, 247, 252));
                c.setForeground(Color.BLACK);
            }

            return c;
        }
    };

    // Side tabs
    private final DefaultListModel<String> historyModel = new DefaultListModel<>();
    private final JList<String> historyList = new JList<>(historyModel);

    private final DefaultListModel<String> queueModel = new DefaultListModel<>();
    private final JList<String> queueList = new JList<>(queueModel);
    private final JButton executeNextButton = new JButton("Execute Next");
    private final JButton executeAllButton = new JButton("Execute All");

    private final DefaultListModel<Document> documentsModel = new DefaultListModel<>();
    private final JList<Document> documentsList = new JList<>(documentsModel);
    private final JButton addDocumentButton = new JButton("Add Document...");
    private final JButton deleteDocumentButton = new JButton("Remove");
    private final JButton viewDocumentButton = new JButton("Open");

    private final JLabel statusBar = new JLabel(" ");

    public SearchGUI(SearchEngine engine, String documentsFolder) {

        super("Mini Search Engine");

        this.engine = engine;
        this.documentsFolder = new File(documentsFolder);

        buildLayout();
        connectActions();
        refreshAll();

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(1100, 680);
        setMinimumSize(new Dimension(820, 500));
        setLocationRelativeTo(null);

        searchField.requestFocusInWindow();
    }

    // ------------------------------------------------------------------
    // Layout
    // ------------------------------------------------------------------

    private void buildLayout() {

        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));

        // ----- header banner -----
        JLabel title = new JLabel("Mini Search Engine");
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));

        JLabel subtitle = new JLabel("Inverted index  \u00B7  Hash table  \u00B7  Linked lists");
        subtitle.setForeground(new Color(190, 208, 235));

        JPanel titleBox = new JPanel(new BorderLayout());
        titleBox.setOpaque(false);
        titleBox.add(title, BorderLayout.NORTH);
        titleBox.add(subtitle, BorderLayout.SOUTH);

        statsLabel.setForeground(new Color(225, 235, 250));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30, 58, 110));
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        header.add(titleBox, BorderLayout.WEST);
        header.add(statsLabel, BorderLayout.EAST);

        // ----- top: search bar + navigation buttons -----
        searchField.setFont(searchField.getFont().deriveFont(16f));
        searchField.setPreferredSize(new Dimension(100, 36));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 190, 205)),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)));
        searchButton.setPreferredSize(new Dimension(100, 36));
        queueButton.setPreferredSize(new Dimension(120, 36));
        backButton.setToolTipText("Go to the previous search");
        forwardButton.setToolTipText("Go to the next search");
        undoButton.setToolTipText("Remove the most recent search from the history");
        queueButton.setToolTipText("Save this query to run later");

        JPanel searchButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchButtons.add(searchButton);
        searchButtons.add(queueButton);

        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.add(searchField, BorderLayout.CENTER);
        searchBar.add(searchButtons, BorderLayout.EAST);

        JPanel navButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        navButtons.add(backButton);
        navButtons.add(forwardButton);
        navButtons.add(undoButton);

        JPanel navBar = new JPanel(new BorderLayout());
        navBar.add(navButtons, BorderLayout.WEST);

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.add(searchBar, BorderLayout.NORTH);
        top.add(navBar, BorderLayout.CENTER);

        // ----- center left: results table -----
        resultsLabel.setFont(resultsLabel.getFont().deriveFont(Font.BOLD, 15f));

        resultsTable.setRowHeight(32);
        resultsTable.setShowGrid(false);
        resultsTable.setIntercellSpacing(new Dimension(0, 0));
        resultsTable.setSelectionBackground(new Color(200, 220, 250));
        resultsTable.setSelectionForeground(Color.BLACK);

        JTableHeader tableHeader = resultsTable.getTableHeader();
        tableHeader.setFont(tableHeader.getFont().deriveFont(Font.BOLD));
        tableHeader.setPreferredSize(new Dimension(100, 30));
        resultsTable.setFillsViewportHeight(true);
        resultsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultsTable.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer centered = new DefaultTableCellRenderer();
        centered.setHorizontalAlignment(SwingConstants.CENTER);

        resultsTable.getColumnModel().getColumn(0).setCellRenderer(centered);
        resultsTable.getColumnModel().getColumn(2).setCellRenderer(centered);
        resultsTable.getColumnModel().getColumn(3).setCellRenderer(centered);

        resultsTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        resultsTable.getColumnModel().getColumn(1).setPreferredWidth(260);
        resultsTable.getColumnModel().getColumn(2).setPreferredWidth(90);
        resultsTable.getColumnModel().getColumn(3).setPreferredWidth(70);

        JLabel hint = new JLabel("Double-click a result to read the document");
        hint.setForeground(Color.GRAY);

        JPanel resultsPanel = new JPanel(new BorderLayout(0, 6));
        resultsPanel.add(resultsLabel, BorderLayout.NORTH);
        resultsPanel.add(new JScrollPane(resultsTable), BorderLayout.CENTER);
        resultsPanel.add(hint, BorderLayout.SOUTH);

        // ----- center right: History / Queue / Documents tabs -----
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("History", buildHistoryTab());
        tabs.addTab("Queue", buildQueueTab());
        tabs.addTab("Documents", buildDocumentsTab());

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, resultsPanel, tabs);
        split.setResizeWeight(1.0);
        split.setDividerLocation(720);
        split.setBorder(null);

        // ----- bottom: status bar -----
        statusBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(210, 210, 210)),
                BorderFactory.createEmptyBorder(5, 12, 5, 12)));

        body.add(top, BorderLayout.NORTH);
        body.add(split, BorderLayout.CENTER);

        JPanel root = new JPanel(new BorderLayout());
        root.add(header, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        root.add(statusBar, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(searchButton);   // Enter = Search
    }

    private JPanel buildHistoryTab() {

        JLabel hint = new JLabel("Newest first. Double-click to reuse a search.");
        hint.setForeground(Color.GRAY);

        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(new JScrollPane(historyList), BorderLayout.CENTER);
        panel.add(hint, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildQueueTab() {

        JLabel hint = new JLabel("Oldest first. Queries run in this order.");
        hint.setForeground(Color.GRAY);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttons.add(executeNextButton);
        buttons.add(executeAllButton);

        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.add(hint, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(new JScrollPane(queueList), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildDocumentsTab() {

        documentsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Show "id. title" for every document
        documentsList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {

                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

                if (value instanceof Document) {
                    Document doc = (Document) value;
                    setText(doc.getId() + ".  " + doc.getTitle());
                }

                return this;
            }
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttons.add(addDocumentButton);
        buttons.add(viewDocumentButton);
        buttons.add(deleteDocumentButton);

        JLabel hint = new JLabel("Double-click a document to read it.");
        hint.setForeground(Color.GRAY);

        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.add(hint, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(new JScrollPane(documentsList), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    // ------------------------------------------------------------------
    // Actions
    // ------------------------------------------------------------------

    private void connectActions() {

        searchButton.addActionListener(e -> doSearch());
        searchField.addActionListener(e -> doSearch());     // Enter key
        queueButton.addActionListener(e -> doAddToQueue());

        backButton.addActionListener(e -> doBack());
        forwardButton.addActionListener(e -> doForward());
        undoButton.addActionListener(e -> doUndo());

        executeNextButton.addActionListener(e -> doExecuteNext());
        executeAllButton.addActionListener(e -> doExecuteAll());

        addDocumentButton.addActionListener(e -> doAddDocument());
        deleteDocumentButton.setToolTipText("Remove the whole document from the search engine");
        viewDocumentButton.setToolTipText("Read the document");
        deleteDocumentButton.addActionListener(e -> doDeleteDocument());

        // Double-click a document -> open it
        documentsList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {

                Document selected = documentsList.getSelectedValue();

                if (e.getClickCount() == 2 && selected != null) {
                    showDocument(selected.getId());
                }
            }
        });
        viewDocumentButton.addActionListener(e -> {
            Document selected = documentsList.getSelectedValue();

            if (selected == null) {
                setStatus("Select a document first.");
            } else {
                showDocument(selected.getId());
            }
        });

        // Double-click a result -> read the document
        resultsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {

                int row = resultsTable.getSelectedRow();

                if (e.getClickCount() == 2 && row >= 0) {
                    showDocument((Integer) tableModel.getValueAt(row, 2));
                }
            }
        });

        // Double-click a history entry -> put it back in the search box
        historyList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {

                String selected = historyList.getSelectedValue();

                if (e.getClickCount() == 2 && selected != null) {
                    searchField.setText(selected);
                    searchField.requestFocusInWindow();
                }
            }
        });

        // Closing the window = end of the program: save everything
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                engine.save();
                dispose();
                System.exit(0);
            }
        });
    }

    private void doSearch() {

        SearchResult[] results = engine.search(searchField.getText());

        if (results == null) {
            setStatus("Please type a valid search query.");
            return;
        }

        showResults(engine.getCurrentSearch(), results);
        setStatus("Search done.");
        refreshAll();
    }

    private void doAddToQueue() {

        String queued = engine.enqueueQuery(searchField.getText());

        if (queued == null) {
            setStatus("Please type a valid search query.");
            return;
        }

        searchField.setText("");
        setStatus("Added to the queue: " + queued);
        refreshAll();
    }

    private void doBack() {

        SearchResult[] results = engine.back();

        if (results == null) {
            setStatus("No previous search.");
            return;
        }

        showResults(engine.getCurrentSearch(), results);
        setStatus("Went back.");
        refreshAll();
    }

    private void doForward() {

        SearchResult[] results = engine.forward();

        if (results == null) {
            setStatus("No next search.");
            return;
        }

        showResults(engine.getCurrentSearch(), results);
        setStatus("Went forward.");
        refreshAll();
    }

    private void doUndo() {

        String removed = engine.undo();

        if (removed == null) {
            setStatus("The search history is empty.");
            return;
        }

        refreshCurrentResults();
        setStatus("Removed the last search: " + removed);
        refreshAll();
    }

    private void doExecuteNext() {

        if (!engine.hasPendingQueries()) {
            setStatus("There are no pending queries.");
            return;
        }

        String query = engine.pollQuery();

        showResults(query, engine.search(query));
        setStatus("Executed: " + query);
        refreshAll();
    }

    private void doExecuteAll() {

        if (!engine.hasPendingQueries()) {
            setStatus("There are no pending queries.");
            return;
        }

        int count = 0;
        String last = null;

        while (engine.hasPendingQueries()) {
            last = engine.pollQuery();
            showResults(last, engine.search(last));
            count++;
        }

        setStatus("Executed " + count + " queries in order. Showing the last one: " + last);
        refreshAll();
    }

    private void doAddDocument() {

        JFileChooser chooser = new JFileChooser(documentsFolder.getAbsoluteFile());
        chooser.setDialogTitle("Choose a .txt file from the 'documents' folder");
        chooser.setFileFilter(new FileNameExtensionFilter("Text files (*.txt)", "txt"));

        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        try {

            File parent = file.getAbsoluteFile().getParentFile().getCanonicalFile();

            if (!parent.equals(documentsFolder.getCanonicalFile())) {
                showError("The file must be inside the 'documents' folder.");
                return;
            }

            Document added = engine.addDocument(file.getName());

            refreshCurrentResults();   // the new document may match the current search
            setStatus("Added: " + added.getTitle() + " (Document ID: " + added.getId() + ")");
            refreshAll();

        } catch (IllegalArgumentException | IOException e) {
            showError(e.getMessage());
        }
    }

    private void doDeleteDocument() {

        Document selected = documentsList.getSelectedValue();

        if (selected == null) {
            setStatus("Select a document first.");
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this,
                "Delete \"" + selected.getTitle() + "\" from the search engine?\n"
                        + "(The file itself stays in the 'documents' folder.)",
                "Delete Document", JOptionPane.YES_NO_OPTION);

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        engine.deleteDocument(selected.getId());

        refreshCurrentResults();   // the deleted document must disappear from the results
        setStatus("Deleted: " + selected.getTitle());
        refreshAll();
    }

    // ------------------------------------------------------------------
    // Showing data
    // ------------------------------------------------------------------

    // Fill the results table
    private void showResults(String query, SearchResult[] results) {

        tableModel.setRowCount(0);
        searchField.setText(query);

        if (results.length == 0) {
            resultsLabel.setText("No results found for \u201C" + query + "\u201D");
            return;
        }

        resultsLabel.setText("Top " + results.length + " results for \u201C" + query + "\u201D");

        for (int i = 0; i < results.length; i++) {
            tableModel.addRow(new Object[] {
                    i + 1,
                    results[i].getTitle(),
                    results[i].getDocumentId(),
                    results[i].getScore()
            });
        }
    }

    // Re-run the search we are currently on (without saving it in the history again)
    private void refreshCurrentResults() {

        SearchResult[] results = engine.showCurrent();

        if (results == null) {
            tableModel.setRowCount(0);
            resultsLabel.setText("Type a word and press Search");
            searchField.setText("");
        } else {
            showResults(engine.getCurrentSearch(), results);
        }
    }

    // Update the side lists, counters and which buttons are enabled
    private void refreshAll() {

        historyModel.clear();
        for (String item : engine.getHistory()) {
            historyModel.addElement(item);
        }

        queueModel.clear();
        for (String item : engine.getPendingQueries()) {
            queueModel.addElement(item);
        }

        documentsModel.clear();
        for (Document doc : engine.getDocuments()) {
            documentsModel.addElement(doc);
        }

        backButton.setEnabled(engine.canGoBack());
        forwardButton.setEnabled(engine.canGoForward());
        undoButton.setEnabled(engine.canUndo());

        executeNextButton.setEnabled(engine.hasPendingQueries());
        executeAllButton.setEnabled(engine.hasPendingQueries());

        statsLabel.setText("Documents: " + engine.getDocumentCount()
                + "   |   Indexed words: " + engine.getWordCount());
    }

    // Show the full text of a document in a small window
    private void showDocument(int id) {

        Document doc = engine.getDocument(id);

        if (doc == null) {
            showError("This document no longer exists.");
            return;
        }

        JTextArea text = new JTextArea(doc.getContent(), 18, 56);
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setCaretPosition(0);

        JOptionPane.showMessageDialog(this, new JScrollPane(text),
                doc.getTitle() + "  (Document ID: " + doc.getId() + ")",
                JOptionPane.PLAIN_MESSAGE);
    }

    private void setStatus(String message) {
        statusBar.setText(message);
    }

    private void showError(String message) {
        setStatus(message);
        JOptionPane.showMessageDialog(this, message, "Mini Search Engine", JOptionPane.WARNING_MESSAGE);
    }
}
