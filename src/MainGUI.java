import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.io.File;

public class MainGUI {

    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(
                UIManager.getSystemLookAndFeelClassName()
            );
        } catch (Exception e) {
            // Keep default look
        }

        SwingUtilities.invokeLater(() -> {

            File documents = new File("documents");

            // If the program runs from inside src
            if (!documents.isDirectory()) {
                documents = new File("../documents");
            }

            if (!documents.isDirectory()) {
                System.out.println(
                    "Documents folder not found: "
                    + documents.getAbsolutePath()
                );
                return;
            }

            String documentsPath =
                documents.getAbsolutePath();

            String dataPath =
                new File(documents.getParentFile(), "data")
                .getAbsolutePath();

            SearchEngine engine =
                new SearchEngine(documentsPath, dataPath);

            new SearchGUI(engine, documentsPath)
                .setVisible(true);
        });
    }
}
