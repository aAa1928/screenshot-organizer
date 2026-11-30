package organizer;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.GraphicsConfiguration;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;

class ScreenshotGallery extends JPanel {
    private final ScreenshotImporter importer;
    private final ScreenshotMetadata metadata;
    private final JList<GalleryEntry> screenshotList = new JList<>();
    private final JLabel galleryMessage = new JLabel();
    private final JButton openButton = new JButton("Open Screenshot");
    private SwingWorker<List<GalleryEntry>, Void> galleryLoader;
    private List<GalleryEntry> screenshots = List.of();
    private String searchQuery = "";
    private String galleryStatus = "Loading screenshots...";
    private boolean opening;

    ScreenshotGallery(ScreenshotImporter importer, ScreenshotMetadata metadata) {
        super(new BorderLayout());
        this.importer = importer;
        this.metadata = metadata;
        setBorder(BorderFactory.createTitledBorder("Gallery"));

        screenshotList.setLayoutOrientation(JList.HORIZONTAL_WRAP);
        screenshotList.setVisibleRowCount(0);
        screenshotList.setFixedCellWidth(176);
        screenshotList.setFixedCellHeight(132);
        screenshotList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        screenshotList.setToolTipText("Ctrl-click to select individual screenshots or Shift-click to select a range.");
        screenshotList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean hasFocus) {
                GalleryEntry entry = (GalleryEntry) value;
                putClientProperty("html.disable", true);
                super.getListCellRendererComponent(list, entry.filename(), index, selected, hasFocus);
                setHorizontalAlignment(CENTER);
                setHorizontalTextPosition(CENTER);
                setVerticalTextPosition(BOTTOM);
                setIcon(entry.thumbnail() == null ? UIManager.getIcon("OptionPane.warningIcon")
                        : entry.thumbnail());
                return this;
            }
        });
        screenshotList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                updateOpenButton();
            }
        });
        screenshotList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event) && event.getClickCount() == 2) {
                    int index = screenshotList.locationToIndex(event.getPoint());
                    if (index >= 0 && screenshotList.getCellBounds(index, index).contains(event.getPoint())) {
                        screenshotList.setSelectedIndex(index);
                        openSelectedScreenshot();
                    }
                }
            }
        });
        screenshotList.registerKeyboardAction(event -> openSelectedScreenshot(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), JComponent.WHEN_FOCUSED);

        openButton.setEnabled(false);
        openButton.addActionListener(event -> openSelectedScreenshot());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(openButton);
        JPanel footer = new JPanel(new BorderLayout(8, 0));
        footer.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 0));
        footer.add(galleryMessage, BorderLayout.CENTER);
        galleryMessage.setText(galleryStatus);
        footer.add(actions, BorderLayout.EAST);

        add(new JScrollPane(screenshotList), BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    void addSelectionListener(Consumer<List<Path>> listener) {
        screenshotList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                listener.accept(selectedFiles());
            }
        });
    }

    private List<Path> selectedFiles() {
        return screenshotList.getSelectedValuesList().stream().map(GalleryEntry::file).toList();
    }

    void setSearchQuery(String query) {
        searchQuery = query.strip().toLowerCase(Locale.ROOT);
        updateSearchResults();
    }

    void updateSearchResults() {
        List<GalleryEntry> results = screenshots;
        if (!searchQuery.isEmpty()) {
            results = screenshots.stream()
                    .filter(entry -> metadata.tagsFor(entry.file()).stream()
                            .anyMatch(tag -> tag.toLowerCase(Locale.ROOT).contains(searchQuery)))
                    .toList();
        }

        // A filter can change the list indices, so restore the selection by file path.
        Set<Path> selected = new HashSet<>(selectedFiles());
        // Let the tag panel see only the final selection after the model is replaced.
        screenshotList.setValueIsAdjusting(true);
        try {
            screenshotList.setListData(results.toArray(GalleryEntry[]::new));
            for (int index = 0; index < results.size(); index++) {
                if (selected.contains(results.get(index).file())) {
                    screenshotList.addSelectionInterval(index, index);
                }
            }
            if (selected.size() == 1) {
                screenshotList.ensureIndexIsVisible(screenshotList.getSelectedIndex());
            }
        } finally {
            screenshotList.setValueIsAdjusting(false);
        }

        if (galleryStatus != null) {
            galleryMessage.setText(galleryStatus);
        } else if (!searchQuery.isEmpty()) {
            galleryMessage.setText(results.isEmpty() ? "No matching screenshots"
                    : results.size() + " of " + screenshots.size() + " screenshots");
        } else {
            galleryMessage.setText(switch (screenshots.size()) {
                case 0 -> "No screenshots yet";
                case 1 -> "1 saved screenshot";
                default -> screenshots.size() + " saved screenshots";
            });
        }
    }

    void refresh() {
        if (galleryLoader != null) {
            galleryLoader.cancel(true);
        }
        galleryLoader = new SwingWorker<>() {
            @Override
            protected List<GalleryEntry> doInBackground() throws IOException {
                List<GalleryEntry> entries = new ArrayList<>();
                for (Path file : importer.listScreenshots()) {
                    if (isCancelled()) {
                        break;
                    }
                    ImageIcon thumbnail;
                    try {
                        thumbnail = ScreenshotImages.thumbnail(file);
                    } catch (IOException | IllegalArgumentException exception) {
                        thumbnail = null;
                    }
                    entries.add(new GalleryEntry(file, thumbnail));
                }
                return entries;
            }

            @Override
            protected void done() {
                // An earlier refresh may finish after a newer one has started.
                if (this != galleryLoader || isCancelled()) {
                    return;
                }
                try {
                    screenshots = get();
                    metadata.includeScreenshots(screenshots.stream().map(GalleryEntry::file).toList());
                    galleryStatus = null;
                } catch (IOException exception) {
                    galleryStatus = "Could not save the collection";
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException exception) {
                    galleryStatus = "Could not load the screenshots";
                }
                updateSearchResults();
            }
        };
        galleryLoader.execute();
    }

    private void updateOpenButton() {
        openButton.setEnabled(!opening && screenshotList.getSelectedIndices().length == 1);
    }

    private void openSelectedScreenshot() {
        if (!openButton.isEnabled()) {
            return;
        }
        GalleryEntry entry = screenshotList.getSelectedValue();
        opening = true;
        updateOpenButton();

        new SwingWorker<BufferedImage, Void>() {
            @Override
            protected BufferedImage doInBackground() throws IOException {
                return ScreenshotImages.read(entry.file());
            }

            @Override
            protected void done() {
                try {
                    showFullSize(entry.filename(), get());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException exception) {
                    boolean missing = Files.notExists(entry.file());
                    String message = missing
                            ? entry.filename() + " is missing from the screenshots folder. The gallery will refresh."
                            : "Could not read " + entry.filename() + ". Check that the file opens in an image viewer.";
                    JOptionPane.showMessageDialog(ScreenshotGallery.this,
                            message, "Open Screenshot", JOptionPane.ERROR_MESSAGE);
                    if (missing) {
                        refresh();
                    }
                } finally {
                    opening = false;
                    updateOpenButton();
                }
            }
        }.execute();
    }

    private void showFullSize(String filename, BufferedImage image) {
        JDialog viewer = new JDialog(SwingUtilities.getWindowAncestor(this), filename,
                Dialog.ModalityType.DOCUMENT_MODAL);
        viewer.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        JLabel picture = new JLabel(new ImageIcon(image), JLabel.LEFT);
        picture.setVerticalAlignment(JLabel.TOP);
        viewer.add(new JScrollPane(picture));

        // Cap the window to the usable screen area. The scroll pane still holds the full-size image.
        GraphicsConfiguration screen = getGraphicsConfiguration();
        Rectangle bounds = screen.getBounds();
        Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(screen);
        int maxWidth = bounds.width - insets.left - insets.right - 40;
        int maxHeight = bounds.height - insets.top - insets.bottom - 40;
        viewer.setSize(Math.min(maxWidth, Math.max(260, image.getWidth() + 40)),
                Math.min(maxHeight, Math.max(180, image.getHeight() + 64)));
        viewer.setLocationRelativeTo(this);
        viewer.setVisible(true);
    }

    private record GalleryEntry(Path file, ImageIcon thumbnail) {
        String filename() {
            return file.getFileName().toString();
        }
    }
}
