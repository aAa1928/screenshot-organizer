package organizer;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;

public class ScreenshotOrganizer extends JFrame {
    private static final Path SCREENSHOTS_FOLDER = Path.of("screenshots");
    private final JButton importButton = new JButton("Import Screenshots");
    private final ScreenshotImporter importer = new ScreenshotImporter(SCREENSHOTS_FOLDER);
    private final ScreenshotMetadata metadata = new ScreenshotMetadata(SCREENSHOTS_FOLDER.resolve("collection.json"));
    private final ScreenshotGallery gallery = new ScreenshotGallery(importer, metadata);

    public ScreenshotOrganizer() {
        super("Screenshot Organizer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        importButton.addActionListener(event -> chooseScreenshots());
        toolbar.add(importButton);
        JTextField searchField = new JTextField(24);
        JLabel searchLabel = new JLabel("Search tags:");
        searchLabel.setLabelFor(searchField);
        searchField.setEnabled(metadata.isAvailable());
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                gallery.setSearchQuery(searchField.getText());
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                gallery.setSearchQuery(searchField.getText());
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                // A plain text field has no formatting changes.
            }
        });
        toolbar.add(searchLabel);
        toolbar.add(searchField);

        ScreenshotTags tags = new ScreenshotTags(metadata, gallery::updateSearchResults);
        // The tag panel follows the gallery selection, and saved tag changes reapply the search.
        gallery.addSelectionListener(tags::showTags);

        add(toolbar, BorderLayout.NORTH);
        add(gallery, BorderLayout.CENTER);
        add(tags, BorderLayout.EAST);

        setSize(800, 500);
        setLocationRelativeTo(null);
        gallery.refresh();
        if (!metadata.isAvailable()) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this,
                    "Could not read screenshots/collection.json.\n"
                            + "You can still browse and open screenshots. Tag editing and search are disabled.\n"
                            + "Check the file or restore a backup, then restart the app.",
                    "Saved Tags Unavailable", JOptionPane.WARNING_MESSAGE));
        }
    }

    private void chooseScreenshots() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Import Screenshots");
        chooser.setMultiSelectionEnabled(true);
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setFileFilter(new FileNameExtensionFilter("PNG and JPEG images", "png", "jpg", "jpeg"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            importScreenshots(chooser.getSelectedFiles());
        }
    }

    private void importScreenshots(File[] files) {
        importButton.setEnabled(false);
        importButton.setText("Importing...");

        // Copy and check files in the background. Swing calls done() on the UI thread.
        new SwingWorker<List<String>, Void>() {
            @Override
            protected List<String> doInBackground() {
                List<String> skipped = new ArrayList<>();
                for (File file : files) {
                    try {
                        importer.importScreenshot(file.toPath()).ifPresent(existing ->
                                skipped.add(file.getName() + ": duplicate of " + existing.getFileName()));
                    } catch (IOException exception) {
                        skipped.add(file.getName() + ": " + exception.getMessage());
                    }
                }
                return skipped;
            }

            @Override
            protected void done() {
                gallery.refresh();
                try {
                    showSkippedImports(get());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException exception) {
                    JOptionPane.showMessageDialog(ScreenshotOrganizer.this,
                            "An unexpected error interrupted the import.", "Import Screenshots",
                            JOptionPane.ERROR_MESSAGE);
                } finally {
                    importButton.setText("Import Screenshots");
                    importButton.setEnabled(true);
                }
            }
        }.execute();
    }

    private void showSkippedImports(List<String> skipped) {
        if (!skipped.isEmpty()) {
            JTextArea details = new JTextArea(String.join("\n", skipped), Math.min(skipped.size(), 8), 40);
            details.setEditable(false);
            details.setLineWrap(true);
            details.setWrapStyleWord(true);
            Object[] message = {"These files were skipped. Successful imports are in the gallery.",
                    new JScrollPane(details)};
            JOptionPane.showMessageDialog(this, message, "Import Screenshots", JOptionPane.WARNING_MESSAGE);
        }
    }
}
