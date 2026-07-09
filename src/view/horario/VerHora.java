package view.horario;

import view.components.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Vista de horario general (placeholder estilizado).
 * Se puede expandir en el futuro para mostrar un calendario.
 */
public class VerHora extends JInternalFrame {

    public VerHora() {
        super("Horario General", true, true, false, true);
        setClosable(true);
        setIconifiable(true);
        construir_ui();
        setSize(420, 260);
    }

    private void construir_ui() {
        JPanel contenido = new JPanel(new BorderLayout());
        contenido.setBackground(UITheme.BG_SURFACE);
        contenido.setBorder(new EmptyBorder(30, 30, 30, 30));

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBackground(UITheme.BG_SURFACE);
        center.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel icon = new JLabel("🕐");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(icon);
        center.add(Box.createVerticalStrut(16));

        JLabel titulo = new JLabel("Horario General");
        titulo.setFont(UITheme.FONT_TITLE);
        titulo.setForeground(UITheme.ACCENT);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(titulo);
        center.add(Box.createVerticalStrut(8));

        JLabel desc = new JLabel("Módulo en construcción — próximamente");
        desc.setFont(UITheme.FONT_BODY);
        desc.setForeground(UITheme.TEXT_SECONDARY);
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(desc);

        contenido.add(center, BorderLayout.CENTER);
        setContentPane(contenido);
    }
}
