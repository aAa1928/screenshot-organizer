package organizer;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class ScreenshotOrganizer extends JFrame {
    public ScreenshotOrganizer() {
        super("Screenshot Organizer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.add(new JButton("Import Screenshots"));
        JTextField searchField = new JTextField(24);
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setLabelFor(searchField);
        toolbar.add(searchLabel);
        toolbar.add(searchField);

        JPanel gallery = new JPanel(new BorderLayout());
        gallery.setBorder(BorderFactory.createTitledBorder("Gallery"));
        gallery.add(new JLabel("No screenshots yet", JLabel.CENTER), BorderLayout.CENTER);

        JPanel tags = new JPanel();
        tags.setBorder(BorderFactory.createTitledBorder("Tags"));
        tags.setPreferredSize(new Dimension(180, 0));

        add(toolbar, BorderLayout.NORTH);
        add(gallery, BorderLayout.CENTER);
        add(tags, BorderLayout.EAST);

        setSize(800, 500);
        setLocationRelativeTo(null);
    }
}
