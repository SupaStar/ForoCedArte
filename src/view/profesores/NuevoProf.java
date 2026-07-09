package view.profesores;

import view.components.StyledButton;
import view.components.UITheme;
import viewmodel.profesores.NuevoProfViewModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Formulario para registrar un nuevo profesor.
 * Dark theme con scroll, validaciones inline.
 */
public class NuevoProf extends JInternalFrame {

    private final NuevoProfViewModel view_model = new NuevoProfViewModel();

    private JTextField field_nombre;
    private JTextField field_tel;
    private JTextField field_correo;
    private JTextField field_dir;
    private JTextField field_carrera;
    private JTextArea  area_antecedentes;
    private JComboBox<String> combo_clase;
    private JTextArea  area_notas;
    private JLabel lbl_feedback;

    public NuevoProf() {
        super("Nuevo Profesor", true, true, false, true);
        setClosable(true);
        setIconifiable(true);
        construir_ui();
        cargar_clases();
        setSize(560, 580);
    }

    private void construir_ui() {
        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBackground(UITheme.BG_SURFACE);
        contenido.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel lbl_titulo = new JLabel("Nuevo Profesor");
        lbl_titulo.setFont(UITheme.FONT_TITLE);
        lbl_titulo.setForeground(UITheme.ACCENT);
        lbl_titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(lbl_titulo);
        contenido.add(Box.createVerticalStrut(16));

        field_nombre   = crear_campo(contenido, "Nombre completo");
        contenido.add(Box.createVerticalStrut(10));
        field_tel      = crear_campo(contenido, "Número telefónico");
        contenido.add(Box.createVerticalStrut(10));
        field_correo   = crear_campo(contenido, "Correo electrónico");
        contenido.add(Box.createVerticalStrut(10));
        field_dir      = crear_campo(contenido, "Dirección");
        contenido.add(Box.createVerticalStrut(10));
        field_carrera  = crear_campo(contenido, "Carrera profesional");
        contenido.add(Box.createVerticalStrut(10));

        area_antecedentes = crear_area(contenido, "Antecedentes");
        contenido.add(Box.createVerticalStrut(10));

        // Clase
        JLabel lbl_clase = new JLabel("Clase asignada");
        lbl_clase.setFont(UITheme.FONT_LABEL);
        lbl_clase.setForeground(UITheme.TEXT_SECONDARY);
        lbl_clase.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(lbl_clase);
        contenido.add(Box.createVerticalStrut(4));
        combo_clase = new JComboBox<>();
        combo_clase.setFont(UITheme.FONT_BODY);
        combo_clase.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        combo_clase.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(combo_clase);
        contenido.add(Box.createVerticalStrut(10));

        area_notas = crear_area(contenido, "Notas / Observaciones");
        contenido.add(Box.createVerticalStrut(14));

        lbl_feedback = new JLabel(" ");
        lbl_feedback.setFont(UITheme.FONT_SMALL);
        lbl_feedback.setForeground(UITheme.TEXT_SECONDARY);
        lbl_feedback.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(lbl_feedback);
        contenido.add(Box.createVerticalStrut(8));

        StyledButton btn = new StyledButton("Guardar");
        btn.setPreferredSize(new Dimension(130, 36));
        btn.setMaximumSize(new Dimension(130, 36));
        btn.addActionListener(e -> guardar());
        JPanel btn_row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btn_row.setBackground(UITheme.BG_SURFACE);
        btn_row.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn_row.add(btn);
        contenido.add(btn_row);

        JScrollPane scroll = new JScrollPane(contenido);
        scroll.setBackground(UITheme.BG_SURFACE);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        setContentPane(scroll);
    }

    private JTextField crear_campo(JPanel parent, String label) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(UITheme.BG_SURFACE);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_LABEL);
        lbl.setForeground(UITheme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lbl);
        p.add(Box.createVerticalStrut(4));

        JTextField f = new JTextField();
        f.setFont(UITheme.FONT_BODY);
        f.setBackground(UITheme.BG_FIELD);
        f.setForeground(UITheme.TEXT_PRIMARY);
        f.setCaretColor(UITheme.ACCENT);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(f);
        parent.add(p);
        return f;
    }

    private JTextArea crear_area(JPanel parent, String label) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(UITheme.BG_SURFACE);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_LABEL);
        lbl.setForeground(UITheme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lbl);
        p.add(Box.createVerticalStrut(4));

        JTextArea ta = new JTextArea(4, 20);
        ta.setFont(UITheme.FONT_BODY);
        ta.setBackground(UITheme.BG_FIELD);
        ta.setForeground(UITheme.TEXT_PRIMARY);
        ta.setCaretColor(UITheme.ACCENT);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        JScrollPane sp = new JScrollPane(ta);
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        p.add(sp);
        parent.add(p);
        return ta;
    }

    private void cargar_clases() {
        combo_clase.removeAllItems();
        combo_clase.addItem("— Sin asignación —");
        List<String> nombres = view_model.obtenerNombresClases();
        for (String n : nombres) combo_clase.addItem(n);
    }

    private void guardar() {
        String nombre = field_nombre.getText().trim();
        if (nombre.isEmpty() || nombre.length() < 3) {
            lbl_feedback.setForeground(UITheme.ERROR);
            lbl_feedback.setText("⚠  El nombre debe tener al menos 3 caracteres.");
            return;
        }

        String tel = field_tel.getText().trim();
        if (!tel.isEmpty() && !tel.matches("\\d{7,15}")) {
            lbl_feedback.setForeground(UITheme.ERROR);
            lbl_feedback.setText("⚠  El teléfono debe contener solo dígitos (7-15).");
            return;
        }

        view_model.agregarProfesor(
            nombre,
            tel,
            field_correo.getText().trim(),
            field_dir.getText().trim(),
            field_carrera.getText().trim(),
            area_antecedentes.getText().trim(),
            (String) combo_clase.getSelectedItem(),
            area_notas.getText().trim(),
            new NuevoProfViewModel.Callback() {
                @Override
                public void onSuccess(String mensaje) {
                    field_nombre.setText("");
                    field_tel.setText("");
                    field_correo.setText("");
                    field_dir.setText("");
                    field_carrera.setText("");
                    area_antecedentes.setText("");
                    area_notas.setText("");
                    combo_clase.setSelectedIndex(0);
                    lbl_feedback.setForeground(UITheme.SUCCESS);
                    lbl_feedback.setText("✓  " + mensaje);
                    Timer t = new Timer(3000, e -> lbl_feedback.setText(" "));
                    t.setRepeats(false);
                    t.start();
                }

                @Override
                public void onError(String msg) {
                    lbl_feedback.setForeground(UITheme.ERROR);
                    lbl_feedback.setText("⚠  " + msg);
                }
            }
        );
    }
}
