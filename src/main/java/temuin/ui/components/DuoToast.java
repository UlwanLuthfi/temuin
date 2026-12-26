package temuin.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** Toast notification melayang yang smooth untuk feedback instan (simpan, hapus, reward XP). */
public final class DuoToast {
    private DuoToast() { }

    public static void success(Component parent, String message) {
        show(parent, message, DuoTheme.GREEN, DuoTheme.GREEN_DARK, DuoTheme.IconType.CHECK);
    }

    public static void info(Component parent, String message) {
        show(parent, message, DuoTheme.BLUE, DuoTheme.BLUE_DARK, DuoTheme.IconType.SPARKLE);
    }

    public static void error(Component parent, String message) {
        show(parent, message, DuoTheme.RED, DuoTheme.RED_DARK, DuoTheme.IconType.WARNING);
    }

    public static void show(Component parent, String message, Color bg, Color lip, DuoTheme.IconType icon) {
        Window owner = parent instanceof Window w ? w : SwingUtilities.getWindowAncestor(parent);
        if (owner == null || !owner.isDisplayable()) return;

        JWindow toast = new JWindow(owner);
        toast.setBackground(new Color(0, 0, 0, 0));

        JPanel content = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                DuoTheme.enableAA(g2);
                int w = getWidth(), h = getHeight();
                g2.setColor(lip);
                g2.fill(new RoundRectangle2D.Float(0, 4, w, h - 4, 16, 16));
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h - 4, 16, 16));
                g2.dispose();
            }
        };
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(2, 10, 6, 14));

        JLabel ic = new JLabel(DuoTheme.icon(icon, 18, Color.WHITE));
        JLabel lbl = new JLabel(message);
        lbl.setFont(DuoTheme.bold(13f));
        lbl.setForeground(Color.WHITE);
        content.add(ic);
        content.add(lbl);

        toast.setContentPane(content);
        toast.pack();

        int targetX = owner.getX() + owner.getWidth() - toast.getWidth() - 28;
        int startY = owner.getY() + owner.getHeight() - toast.getHeight() - 10;
        int targetY = owner.getY() + owner.getHeight() - toast.getHeight() - 32;
        toast.setLocation(targetX, startY);

        try {
            toast.setOpacity(0f);
        } catch (UnsupportedOperationException ignored) { }
        toast.setVisible(true);

        final int[] step = {0};
        final int inSteps = 12;
        final int holdSteps = 75;
        final int outSteps = 14;

        Timer timer = new Timer(20, null);
        timer.addActionListener(e -> {
            step[0]++;
            if (step[0] <= inSteps) {
                float t = step[0] / (float) inSteps;
                float ease = 1f - (1f - t) * (1f - t);
                toast.setLocation(targetX, Math.round(startY + (targetY - startY) * ease));
                try { toast.setOpacity(Math.min(1f, ease)); } catch (Exception ignored) { }
            } else if (step[0] <= inSteps + holdSteps) {
                // hold visible
            } else if (step[0] <= inSteps + holdSteps + outSteps) {
                float t = (step[0] - inSteps - holdSteps) / (float) outSteps;
                toast.setLocation(targetX, Math.round(targetY - 10 * t));
                try { toast.setOpacity(Math.max(0f, 1f - t)); } catch (Exception ignored) { }
            } else {
                timer.stop();
                toast.dispose();
            }
        });
        timer.start();
    }
}
