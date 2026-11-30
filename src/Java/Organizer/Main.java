package organizer;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Create the window on Swing's event dispatch thread, which handles UI events.
        SwingUtilities.invokeLater(() -> new ScreenshotOrganizer().setVisible(true));
    }
}
