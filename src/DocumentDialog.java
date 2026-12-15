import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultHighlighter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// Opens one document. The person can click a word (or type its position) and
// delete it. The dialog only shows things; the real work is engine.deleteWordAt().
public class DocumentDialog extends JDialog {

    private static final Color HIGHLIGHT = new Color(255, 214, 102);

    private final SearchEngine engine;
    private final int documentId;
    private final Runnable onChanged;   // tells the main window that the document changed

    private final JLabel titleLabel = new JLabel();
    private final JTextArea textArea = new JTextArea();
    private final JSpinner positionSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 1, 1));
    private final JLabel previewLabel = new JLabel(" ");
    private final JButton deleteButton = new JButton("Delete Word");
    private final JLabel messageLabel = new JLabel(" ");

    private int[][] ranges = new int[0][];

    public DocumentDialog(Frame owner, SearchEngine engine, int documentId, Runnable onChanged) {

        super(owner, "Document", true);

        this.engine = engine;
        this.documentId = documentId;
        this.onChanged = onChanged;

        buildLayout();
        connectActions();
        reload(1);

        setSize(680, 520);
        setMinimumSize(new Dimension(520, 380));
        setLocationRelativeTo(owner);
    }

    private void buildLayout() {

        JPanel root = new JPanel(new BorderLayout(0, 8));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 10, 12));

        // ----- title -----
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 16f));

        JLabel hint = new JLabel("Click a word in the text, or choose its position number.");
        hint.setForeground(Color.GRAY);

        JPanel header = new JPanel(new BorderLayout(0, 2));
        header.add(titleLabel, BorderLayout.NORTH);
        header.add(hint, BorderLayout.SOUTH);

        // ----- text -----
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        textArea.setMargin(new java.awt.Insets(8, 10, 8, 10));

        // ----- delete controls -----
        positionSpinner.setPreferredSize(new Dimension(80, 30));
        previewLabel.setFont(previewLabel.getFont().deriveFont(Font.BOLD));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controls.add(new JLabel("Delete word at position:"));
        controls.add(positionSpinner);
        controls.add(deleteButton);
        controls.add(previewLabel);

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());

        JPanel controlsRow = new JPanel(new BorderLayout());
        controlsRow.add(controls, BorderLayout.CENTER);
        controlsRow.add(closeButton, BorderLayout.EAST);

        messageLabel.setForeground(new Color(40, 110, 60));

        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(210, 210, 210)));
        bottom.add(controlsRow, BorderLayout.CENTER);
        bottom.add(messageLabel, BorderLayout.SOUTH);

        JPanel bottomWrap = new JPanel(new BorderLayout());
        bottomWrap.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        bottomWrap.add(bottom, BorderLayout.CENTER);

        root.add(header, BorderLayout.NORTH);
        root.add(new JScrollPane(textArea), BorderLayout.CENTER);
        root.add(bottomWrap, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void connectActions() {

        // Moving the spinner highlights that word in the text
        positionSpinner.addChangeListener(e -> updateHighlight(true));

        // Clicking a word in the text selects its position
        textArea.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectWordAtOffset(textArea.viewToModel2D(e.getPoint()));
            }
        });

        deleteButton.addActionListener(e -> doDeleteWord());

        // Esc closes the window
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    // ------------------------------------------------------------------

    private void doDeleteWord() {

        Document doc = engine.getDocument(documentId);

        if (doc == null) {
            dispose();
            return;
        }

        int position = (Integer) positionSpinner.getValue();
        String word = TextProcessor.wordAt(doc.getContent(), position);

        if (word == null) {
            showMessage("There is no word at this position.", true);
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this,
                "Delete the word \u201C" + word + "\u201D (position " + position + ")?\n"
                        + "The file \"" + doc.getTitle() + "\" will be changed.",
                "Delete Word", JOptionPane.YES_NO_OPTION);

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            engine.deleteWordAt(documentId, position);
        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage(), true);
            return;
        }

        reload(position);
        showMessage("Deleted \u201C" + word + "\u201D from position " + position + ".", false);
        onChanged.run();
    }

    // Show the current text of the document again and select a position
    private void reload(int selectedPosition) {

        Document doc = engine.getDocument(documentId);

        if (doc == null) {
            dispose();
            return;
        }

        String content = doc.getContent();
        ranges = TextProcessor.wordRanges(content);

        setTitle(doc.getTitle());
        titleLabel.setText(doc.getTitle() + "   \u00B7   Document ID " + doc.getId()
                + "   \u00B7   " + ranges.length + " words");

        textArea.setText(content);
        textArea.setCaretPosition(0);

        boolean hasWords = ranges.length > 0;
        int max = Math.max(1, ranges.length);
        int value = Math.min(Math.max(1, selectedPosition), max);

        positionSpinner.setModel(new SpinnerNumberModel(value, 1, max, 1));
        positionSpinner.setEnabled(hasWords);
        deleteButton.setEnabled(hasWords);

        updateHighlight(false);
    }

    // Highlight the word chosen in the spinner and show it next to the button
    private void updateHighlight(boolean scroll) {

        textArea.getHighlighter().removeAllHighlights();

        int position = (Integer) positionSpinner.getValue();

        if (position < 1 || position > ranges.length) {
            previewLabel.setText(" ");
            return;
        }

        int start = ranges[position - 1][0];
        int end = ranges[position - 1][1];

        try {
            textArea.getHighlighter().addHighlight(start, end,
                    new DefaultHighlighter.DefaultHighlightPainter(HIGHLIGHT));

            if (scroll) {
                textArea.scrollRectToVisible(textArea.modelToView2D(start).getBounds());
            }
        } catch (BadLocationException e) {
            // the highlight is only decoration, ignore it
        }

        previewLabel.setText("\u201C" + textArea.getText().substring(start, end) + "\u201D");
    }

    // A click at this text offset selects the word under it
    private void selectWordAtOffset(int offset) {

        for (int i = 0; i < ranges.length; i++) {
            if (offset >= ranges[i][0] && offset < ranges[i][1]) {
                positionSpinner.setValue(i + 1);
                return;
            }
        }

        for (int i = 0; i < ranges.length; i++) {
            if (offset == ranges[i][1]) {   // right after the last letter
                positionSpinner.setValue(i + 1);
                return;
            }
        }
    }

    private void showMessage(String message, boolean error) {
        messageLabel.setForeground(error ? new Color(180, 40, 40) : new Color(40, 110, 60));
        messageLabel.setText(message);
    }
}
