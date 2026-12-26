package temuin.ui;

import temuin.ui.components.DuoTheme;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

/** Abstract class untuk semua halaman: setiap halaman wajib bisa memuat ulang datanya. */
public abstract class HalamanPanel extends JPanel {
    private Consumer<String> navigator;

    protected HalamanPanel() {
        super(new BorderLayout(14, 14));
        setBackground(DuoTheme.BG);
        setBorder(BorderFactory.createEmptyBorder(18, 22, 20, 22));
    }

    /** Dipanggil setiap kali halaman ditampilkan. */
    public abstract void muatData();

    /** Dipasang oleh MainFrame agar panel dapat navigasi antar halaman. */
    public void setNavigator(Consumer<String> navigator) {
        this.navigator = navigator;
    }

    protected void navigateTo(String pageName) {
        if (navigator != null) navigator.accept(pageName);
    }
}
