package view.profesores;

import view.components.StyledButton;
import view.components.UITheme;
import viewmodel.profesores.VerProfeViewModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Formulario para ver y editar datos de un profesor.
 * Campos públicos para compatibilidad con Busqueda.java.
 * Dark theme con scroll y validaciones inline.
 */
public class VerProfe extends JInternalFrame {

    private final VerProfeViewModel view_model = new VerProfeViewModel();

    // Campos públicos para que Busqueda los pueda precargar
    public JTextField jTextField1;  // nombre
    public JTextField jTextField2;  // teléfono
    public JTextField jTextField3;  // correo
    public JTextField jTextField4;  // dirección
    public JTextField jTextField5;  // carrera
    public JTextArea  jTextArea1;   // antecedentes
    public JTextArea  jTextArea2;   // notas
    public JComboBox<String> jComboBox1; // clase

    private JLabel lbl_feedback;

    public VerProfe() {
        super("Ver / Editar Profesor", true, true, false, true);
        setClosable(true);
        setIconifiable(true);
        construir_ui();
        cargar_clases();
        setSize(560, 600);
    }

    private void construir_ui() {
        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBackground(UITheme.BG_SURFACE);
        contenido.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel lbl_titulo = new JLabel("Ver / Editar Profesor");
        lbl_titulo.setFont(UITheme.FONT_TITLE);
        lbl_titulo.setForeground(UITheme.ACCENT);
        lbl_titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(lbl_titulo);
        contenido.add(Box.createVerticalStrut(16));

        jTextField1 = crear_campo(contenido, "Nombre");
        contenido.add(Box.createVerticalStrut(10));
        jTextField2 = crear_campo(contenido, "Número telefónico");
        contenido.add(Box.createVerticalStrut(10));
        jTextField3 = crear_campo(contenido, "Correo electrónico");
        contenido.add(Box.createVerticalStrut(10));
        jTextField4 = crear_campo(contenido, "Dirección");
        contenido.add(Box.createVerticalStrut(10));
        jTextField5 = crear_campo(contenido, "Carrera profesional");
        contenido.add(Box.createVerticalStrut(10));

        // Antecedentes (JTextArea)
        jTextArea1 = crear_area(contenido, "Antecedentes");
        contenido.add(Box.createVerticalStrut(10));

        // Clase (JComboBox)
        JLabel lbl_clase = new JLabel("Clase asignada");
        lbl_clase.setFont(UITheme.FONT_LABEL);
        lbl_clase.setForeground(UITheme.TEXT_SECONDARY);
        lbl_clase.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(lbl_clase);
        contenido.add(Box.createVerticalStrut(4));
        jComboBox1 = new JComboBox<>();
        jComboBox1.setFont(UITheme.FONT_BODY);
        jComboBox1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        jComboBox1.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(jComboBox1);
        contenido.add(Box.createVerticalStrut(10));

        // Notas (JTextArea)
        jTextArea2 = crear_area(contenido, "Notas / Observaciones");
        contenido.add(Box.createVerticalStrut(14));

        // Feedback
        lbl_feedback = new JLabel(" ");
        lbl_feedback.setFont(UITheme.FONT_SMALL);
        lbl_feedback.setForeground(UITheme.TEXT_SECONDARY);
        lbl_feedback.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(lbl_feedback);
        contenido.add(Box.createVerticalStrut(8));

        // Botón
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

    private JTextField crear_campo(JPanel parent, String etiqueta) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(UITheme.BG_SURFACE);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(etiqueta);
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

    private JTextArea crear_area(JPanel parent, String etiqueta) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(UITheme.BG_SURFACE);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(etiqueta);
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
        jComboBox1.removeAllItems();
        jComboBox1.addItem("— Sin asignación —");
        List<String> nombres = view_model.obtenerNombresClases();
        for (String n : nombres) jComboBox1.addItem(n);
    }

    private void guardar() {
        String nombre = jTextField1.getText().trim();
        if (nombre.isEmpty()) {
            lbl_feedback.setForeground(UITheme.ERROR);
            lbl_feedback.setText("⚠  El nombre no puede estar vacío.");
            return;
        }

        view_model.modificarProfesor(
            nombre,
            jTextField2.getText().trim(),
            jTextField3.getText().trim(),
            jTextField4.getText().trim(),
            jTextField5.getText().trim(),
            jTextArea1.getText().trim(),
            (String) jComboBox1.getSelectedItem(),
            jTextArea2.getText().trim(),
            new VerProfeViewModel.Callback() {
                @Override
                public void onSuccess(String mensaje) {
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
