import gui.LoginFrame;
import javax.swing.SwingUtilities;

/** Program entry point. Owner: Member 1. Opens the login screen. */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
