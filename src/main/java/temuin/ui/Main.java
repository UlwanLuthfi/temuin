package temuin.ui;

import temuin.ui.components.DuoTheme;

import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) { }

            // Konsistensi warna & tipografi global
            Font base = DuoTheme.regular(13f);
            UIManager.put("Label.font", base);
            UIManager.put("Button.font", DuoTheme.bold(13f));
            UIManager.put("TextField.font", base);
            UIManager.put("ComboBox.font", base);
            UIManager.put("ToolTip.background", DuoTheme.TEXT);
            UIManager.put("ToolTip.foreground", Color.WHITE);
            UIManager.put("ToolTip.font", DuoTheme.bold(11.5f));
            UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(6, 10, 6, 10));
            UIManager.put("Panel.background", DuoTheme.BG);

            new LoginFrame().setVisible(true);
        });
    }
}
