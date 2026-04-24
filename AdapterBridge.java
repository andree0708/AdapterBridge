import javax.swing.*;
import java.awt.*;

public class AdapterBridge {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                CentroEntretenimientoFrame frame = new CentroEntretenimientoFrame();
                frame.setVisible(true);
            }
        });
    }
}