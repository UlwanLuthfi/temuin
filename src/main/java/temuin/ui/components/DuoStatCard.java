package temuin.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Kartu statistik KPI interaktif dengan animasi count-up, ikon berwarna, progress mini & hover lift. */
public class DuoStatCard extends DuoCard {
    private final JLabel lblAngka = new JLabel("0");
    private final JLabel lblJudul = new JLabel();
    private final JLabel lblSub = new JLabel();
    private final DuoProgressBar bar;
    private int targetValue = 0;
    private int shownValue = 0;
    private Timer countTimer;

    public DuoStatCard(String judul, String subtitle, DuoTheme.IconType iconType,
                       Color accent, Color softBg, Runnable onClick) {
        super(new BorderLayout(0, 10));
        pad(14, 14);
        accentTop(accent);
        hoverable(onClick != null, accent);

        JPanel top = new JPanel(new BorderLayout(9, 0));
        top.setOpaque(false);

        JComponent iconCircle = new JComponent() {
            { setPreferredSize(new Dimension(38, 38)); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                DuoTheme.enableAA(g2);
                g2.setColor(softBg);
                g2.fillRoundRect(0, 0, 38, 38, 12, 12);
                g2.translate(10, 10);
                DuoTheme.drawIcon(g2, iconType, 18, accent);
                g2.dispose();
            }
        };

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 1));
        titleBox.setOpaque(false);
        lblJudul.setText(judul);
        lblJudul.setFont(DuoTheme.bold(12.5f));
        lblJudul.setForeground(DuoTheme.TEXT_SEC);
        lblSub.setText(subtitle);
        lblSub.setFont(DuoTheme.regular(11f));
        lblSub.setForeground(DuoTheme.TEXT_MUTED);
        titleBox.add(lblJudul);
        titleBox.add(lblSub);

        top.add(iconCircle, BorderLayout.WEST);
        top.add(titleBox, BorderLayout.CENTER);

        lblAngka.setFont(DuoTheme.bold(32f));
        lblAngka.setForeground(DuoTheme.TEXT);

        bar = new DuoProgressBar(accent, 8);

        add(top, BorderLayout.NORTH);
        add(lblAngka, BorderLayout.CENTER);
        add(bar, BorderLayout.SOUTH);

        if (onClick != null) {
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { onClick.run(); }
            });
        }
    }

    public void setMetric(int value, int maxForBar) {
        this.targetValue = Math.max(0, value);
        float ratio = maxForBar <= 0 ? 0f : Math.min(1f, value / (float) maxForBar);
        bar.setProgress(ratio);

        if (countTimer != null && countTimer.isRunning()) countTimer.stop();
        shownValue = 0;
        if (targetValue == 0) {
            lblAngka.setText("0");
            return;
        }
        int step = Math.max(1, targetValue / 14);
        countTimer = new Timer(25, e -> {
            shownValue += step;
            if (shownValue >= targetValue) {
                shownValue = targetValue;
                countTimer.stop();
            }
            lblAngka.setText(String.valueOf(shownValue));
        });
        countTimer.start();
    }
}
