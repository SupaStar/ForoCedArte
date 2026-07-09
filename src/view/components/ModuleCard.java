package view.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Card clickable del dashboard principal.
 * Muestra icono + título + descripción con efecto hover iluminado.
 */
public class ModuleCard extends JPanel {

    private Color current_bg = UITheme.BG_SURFACE;
    private final Runnable on_click;
    private final String title;
    private final String description;
    private final String icon_text; // emoji o texto corto de ícono

    public ModuleCard(String icon_text, String title, String description, Runnable on_click) {
        this.icon_text = icon_text;
        this.title = title;
        this.description = description;
        this.on_click = on_click;

        setOpaque(false);
        setPreferredSize(new Dimension(220, 140));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                current_bg = UITheme.BG_ELEVATED;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                current_bg = UITheme.BG_SURFACE;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                current_bg = new Color(0x30, 0x30, 0x30);
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                current_bg = UITheme.BG_ELEVATED;
                repaint();
                if (on_click != null) on_click.run();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fondo redondeado
        g2.setColor(current_bg);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);

        // Borde sutil con acento
        g2.setColor(UITheme.BORDER);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);

        // Línea de acento superior
        g2.setColor(UITheme.ACCENT);
        g2.setStroke(new BasicStroke(3f));
        g2.drawLine(14, 0, getWidth() - 14, 0);

        // Punto de acento decorativo (vectorial, 100% compatible)
        g2.setColor(UITheme.ACCENT);
        g2.fillOval(getWidth() / 2 - 5, 24, 10, 10);

        // Título
        g2.setFont(UITheme.FONT_SUBTITLE);
        g2.setColor(UITheme.TEXT_PRIMARY);
        FontMetrics fm_title = g2.getFontMetrics();
        int title_x = (getWidth() - fm_title.stringWidth(title)) / 2;
        g2.drawString(title, title_x, 62);

        // Descripción
        g2.setFont(UITheme.FONT_SMALL);
        g2.setColor(UITheme.TEXT_SECONDARY);
        FontMetrics fm_desc = g2.getFontMetrics();
        // Wrap si es muy largo
        String[] words = description.split(" ");
        StringBuilder line1 = new StringBuilder();
        StringBuilder line2 = new StringBuilder();
        for (String word : words) {
            if (fm_desc.stringWidth(line1 + word + " ") < getWidth() - 20) {
                line1.append(word).append(" ");
            } else {
                line2.append(word).append(" ");
            }
        }
        int desc_x1 = (getWidth() - fm_desc.stringWidth(line1.toString().trim())) / 2;
        g2.drawString(line1.toString().trim(), desc_x1, 88);
        if (!line2.toString().trim().isEmpty()) {
            int desc_x2 = (getWidth() - fm_desc.stringWidth(line2.toString().trim())) / 2;
            g2.drawString(line2.toString().trim(), desc_x2, 106);
        }

        g2.dispose();
    }
}
