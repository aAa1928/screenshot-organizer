package organizer;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;

public class ScreenshotOrganizer extends JFrame {
    private final JButton importButton = new JButton("Import Screenshots");
    private final JLabel galleryMessage = new JLabel("No screenshots yet", JLabel.CENTER);
    private final JList<String> screenshotList = new JList<>();
    private final ScreenshotImporter importer = new ScreenshotImporter(Path.of("screenshots"));

    public ScreenshotOrganizer() {
        super("Screenshot Organizer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        importButton.addActionListener(event -> chooseScreenshots());
        toolbar.add(importButton);
        JTextField searchField = new JTextField(24);
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setLabelFor(searchField);
        toolbar.add(searchLabel);
        toolbar.add(searchField);

        JPanel gallery = new JPanel(new BorderLayout());
        gallery.setBorder(BorderFactory.createTitledBorder("Gallery"));
        gallery.add(new JScrollPane(screenshotList), BorderLayout.CENTER);
        gallery.add(galleryMessage, BorderLayout.SOUTH);
        refreshGallery();

        JPanel tags = new JPanel();
        tags.setBorder(BorderFactory.createTitledBorder("Tags"));
        tags.setPreferredSize(new Dimension(180, 0));

        add(toolbar, BorderLayout.NORTH);
        add(gallery, BorderLayout.CENTER);
        add(tags, BorderLayout.EAST);

        setSize(800, 500);
        setLocationRelativeTo(null);
    }

    private void refreshGallery() {
        try {
            List<String> screenshots = importer.listScreenshots();
            screenshotList.setListData(screenshots.toArray(String[]::new));
            galleryMessage.setText(switch (screenshots.size()) {
                case 0 -> "No screenshots yet";
                case 1 -> "1 saved screenshot";
                default -> screenshots.size() + " saved screenshots";
            });
        } catch (IOException exception) {
            galleryMessage.setText("Could not read the screenshots folder");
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

        new SwingWorker<List<String>, Void>() {
            @Override
            protected List<String> doInBackground() {
                List<String> failures = new ArrayList<>();
                for (File file : files) {
                    try {
                        importer.importScreenshot(file.toPath());
                    } catch (IOException exception) {
                        failures.add(file.getName() + ": " + exception.getMessage());
                    }
                }
                return failures;
            }

            @Override
            protected void done() {
                refreshGallery();
                try {
                    showImportFailures(get());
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

    private void showImportFailures(List<String> failures) {
        if (!failures.isEmpty()) {
            JTextArea details = new JTextArea(String.join("\n", failures), Math.min(failures.size(), 8), 40);
            details.setEditable(false);
            details.setLineWrap(true);
            details.setWrapStyleWord(true);
            Object[] message = {"Some files could not be imported.", new JScrollPane(details)};
            JOptionPane.showMessageDialog(this, message, "Import Screenshots", JOptionPane.WARNING_MESSAGE);
        }
    }
}
