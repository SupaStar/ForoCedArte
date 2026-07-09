package view.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Botón estilizado con fondo ámbar, texto oscuro y efecto hover/pressed.
 * Reemplaza los JButton genéricos en todos los formularios.
 */
public class StyledButton extends JButton {

    private Color current_bg = UITheme.ACCENT;

    public StyledButton(String text) {
        super(text);
        applyStyle();
    }

    private void applyStyle() {
        setFont(UITheme.FONT_BTN);
        setForeground(new Color(0x0F, 0x0F, 0x0F));
        setBackground(UITheme.ACCENT);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(120, 36));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                current_bg = UITheme.ACCENT_HOVER;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                current_bg = UITheme.ACCENT;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                current_bg = UITheme.ACCENT_PRESSED;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                current_bg = UITheme.ACCENT_HOVER;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(current_bg);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), UITheme.CORNER_RADIUS, UITheme.CORNER_RADIUS);
        g2.dispose();
        super.paintComponent(g);
    }
}
