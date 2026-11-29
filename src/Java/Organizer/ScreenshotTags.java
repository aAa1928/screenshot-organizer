package organizer;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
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
    private Path selectedScreenshot;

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

    void showTags(Path screenshot) {
        if (Objects.equals(selectedScreenshot, screenshot)) {
            return;
        }
        selectedScreenshot = screenshot;
        newTag.setText("");
        refreshTags();
    }

    private void refreshTags() {
        List<String> tags = selectedScreenshot == null ? List.of() : metadata.tagsFor(selectedScreenshot);
        tagList.setListData(tags.toArray(String[]::new));
        if (!metadata.isAvailable()) {
            message.setText("Could not load saved tags");
        } else if (selectedScreenshot == null) {
            message.setText("Select a screenshot");
        } else {
            message.setText(tags.isEmpty() ? "No tags yet" : " ");
        }
        updateControls();
    }

    private void updateControls() {
        boolean hasScreenshot = metadata.isAvailable() && selectedScreenshot != null;
        boolean hasTag = hasScreenshot && !tagList.isSelectionEmpty();
        newTag.setEnabled(hasScreenshot);
        addButton.setEnabled(hasScreenshot);
        editButton.setEnabled(hasTag);
        removeButton.setEnabled(hasTag);
    }

    private void addTag() {
        if (selectedScreenshot != null && saveTag(newTag.getText(), -1)) {
            newTag.setText("");
        }
    }

    private void editTag() {
        Path screenshot = selectedScreenshot;
        int index = tagList.getSelectedIndex();
        String replacement = JOptionPane.showInputDialog(this, "Edit tag", tagList.getSelectedValue());
        if (replacement != null && screenshot.equals(selectedScreenshot)) {
            saveTag(replacement, index);
        }
    }

    private boolean saveTag(String input, int replaceIndex) {
        String tag = input.strip();
        if (tag.isEmpty()) {
            message.setText("Enter a tag.");
            return false;
        }

        List<String> tags = new ArrayList<>(metadata.tagsFor(selectedScreenshot));
        for (int index = 0; index < tags.size(); index++) {
            if (index != replaceIndex && tags.get(index).equalsIgnoreCase(tag)) {
                message.setText("That tag already exists.");
                return false;
            }
        }

        int index = replaceIndex;
        if (replaceIndex < 0) {
            index = tags.size();
            tags.add(tag);
        } else {
            tags.set(replaceIndex, tag);
        }
        if (!storeTags(tags)) {
            return false;
        }
        tagList.setSelectedIndex(index);
        tagList.ensureIndexIsVisible(index);
        tagsChanged.run();
        return true;
    }

    private void removeTag() {
        List<String> tags = new ArrayList<>(metadata.tagsFor(selectedScreenshot));
        tags.remove(tagList.getSelectedIndex());
        if (storeTags(tags)) {
            tagsChanged.run();
        }
    }

    private boolean storeTags(List<String> tags) {
        try {
            metadata.saveTags(selectedScreenshot, tags);
            refreshTags();
            return true;
        } catch (IOException exception) {
            message.setText("Can't save. Check folder access.");
            return false;
        }
    }
}
