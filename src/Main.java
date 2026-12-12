import ui.LoginForm;
import javax.swing.SwingUtilities;
import com.formdev.flatlaf.themes.FlatMacLightLaf; // 1. Updated import for Mac Light

public class Main {
    public static void main(String[] args) {
        // 2. Turn on the sleek macOS style light theme
        FlatMacLightLaf.setup(); 

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginForm().setVisible(true);
            }
        });
    }
}