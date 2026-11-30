package organizer;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

class ScreenshotTags extends JPanel {
    private final ScreenshotMetadata metadata;
    private final Runnable tagsChanged;
    private final JList<String> tagList = new JList<>();
    private final JLabel message = new JLabel("Select a screenshot");
    private final JTextField newTag = new JTextField();
    private final JButton addButton = new JButton("Add");
    private final JButton editButton = new JButton("Edit");
    private final JButton removeButton = new JButton("Remove");
    private List<Path> selectedScreenshots = List.of();

    ScreenshotTags(ScreenshotMetadata metadata, Runnable tagsChanged) {
        super(new BorderLayout(0, 6));
        this.metadata = metadata;
        this.tagsChanged = tagsChanged;
        setBorder(BorderFactory.createTitledBorder("Tags"));
        setPreferredSize(new Dimension(230, 0));

        DefaultListCellRenderer renderer = new DefaultListCellRenderer();
        renderer.putClientProperty("html.disable", true);
        tagList.setCellRenderer(renderer);
        tagList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tagList.addListSelectionListener(event -> updateControls());
        add(new JScrollPane(tagList), BorderLayout.CENTER);
        add(message, BorderLayout.NORTH);

        JLabel newTagLabel = new JLabel("New tag");
        newTagLabel.setLabelFor(newTag);
        newTag.addActionListener(event -> addTag());
        addButton.addActionListener(event -> addTag());
        editButton.addActionListener(event -> editTag());
        removeButton.addActionListener(event -> removeTag());

        JPanel buttons = new JPanel(new GridLayout(1, 3, 4, 0));
        for (JButton button : List.of(addButton, editButton, removeButton)) {
            button.setMargin(new Insets(2, 6, 2, 6));
            buttons.add(button);
        }

        JPanel editor = new JPanel(new BorderLayout(0, 4));
        editor.add(newTagLabel, BorderLayout.NORTH);
        editor.add(newTag, BorderLayout.CENTER);
        editor.add(buttons, BorderLayout.SOUTH);
        add(editor, BorderLayout.SOUTH);
        refreshTags();
    }

    void showTags(List<Path> screenshots) {
        if (selectedScreenshots.equals(screenshots)) {
            return;
        }
        selectedScreenshots = screenshots;
        newTag.setText("");
        refreshTags();
    }

    private Path singleScreenshot() {
        return selectedScreenshots.size() == 1 ? selectedScreenshots.getFirst() : null;
    }

    private void refreshTags() {
        // The tag list describes one screenshot. With multiple selected, Add still works for the group.
        Path screenshot = singleScreenshot();
        List<String> tags = screenshot == null ? List.of() : metadata.tagsFor(screenshot);
        tagList.setListData(tags.toArray(String[]::new));
        if (!metadata.isAvailable()) {
            message.setText("Could not load saved tags");
        } else if (selectedScreenshots.isEmpty()) {
            message.setText("Select a screenshot");
        } else if (screenshot == null) {
            message.setText(selectedScreenshots.size() + " screenshots selected");
        } else {
            message.setText(tags.isEmpty() ? "No tags yet" : " ");
        }
        updateControls();
    }

    private void updateControls() {
        boolean canAdd = metadata.isAvailable() && !selectedScreenshots.isEmpty();
        boolean hasTag = canAdd && singleScreenshot() != null && !tagList.isSelectionEmpty();
        newTag.setEnabled(canAdd);
        addButton.setEnabled(canAdd);
        editButton.setEnabled(hasTag);
        removeButton.setEnabled(hasTag);
    }

    private void addTag() {
        if (!addButton.isEnabled()) {
            return;
        }

        String tag = newTag.getText().strip();
        if (tag.isEmpty()) {
            message.setText("Enter a tag.");
            return;
        }

        int added;
        try {
            added = metadata.addTag(selectedScreenshots, tag);
        } catch (IOException exception) {
            showSaveError();
            return;
        }

        boolean single = singleScreenshot() != null;
        if (added == 0) {
            message.setText(single ? "That tag already exists." : "All selected already have this tag.");
            return;
        }

        newTag.setText("");
        refreshTags();
        if (single) {
            selectTag(tagList.getModel().getSize() - 1);
        } else {
            message.setText("Tagged " + added + " of " + selectedScreenshots.size() + " selected");
        }
        tagsChanged.run();
    }

    private void editTag() {
        Path screenshot = singleScreenshot();
        int index = tagList.getSelectedIndex();
        String replacement = JOptionPane.showInputDialog(this, "Edit tag", tagList.getSelectedValue());
        // A gallery refresh can change the selection while the dialog is open.
        if (replacement == null || !screenshot.equals(singleScreenshot())) {
            return;
        }

        String tag = replacement.strip();
        if (tag.isEmpty()) {
            message.setText("Enter a tag.");
            return;
        }

        List<String> tags = new ArrayList<>(metadata.tagsFor(screenshot));
        for (int other = 0; other < tags.size(); other++) {
            if (other != index && tags.get(other).equalsIgnoreCase(tag)) {
                message.setText("That tag already exists.");
                return;
            }
        }

        tags.set(index, tag);
        if (storeTags(screenshot, tags)) {
            selectTag(index);
            tagsChanged.run();
        }
    }

    private void selectTag(int index) {
        tagList.setSelectedIndex(index);
        tagList.ensureIndexIsVisible(index);
    }

    private void removeTag() {
        Path screenshot = singleScreenshot();
        List<String> tags = new ArrayList<>(metadata.tagsFor(screenshot));
        tags.remove(tagList.getSelectedIndex());
        if (storeTags(screenshot, tags)) {
            tagsChanged.run();
        }
    }

    private boolean storeTags(Path screenshot, List<String> tags) {
        try {
            metadata.saveTags(screenshot, tags);
            refreshTags();
            return true;
        } catch (IOException exception) {
            showSaveError();
            return false;
        }
    }

    private void showSaveError() {
        message.setText("Can't save. Check folder access.");
    }
}
