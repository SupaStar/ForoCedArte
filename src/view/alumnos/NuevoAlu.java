package view.alumnos;

import view.components.StyledButton;
import view.components.UITheme;
import viewmodel.alumnos.NuevoAluViewModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Formulario para registrar un nuevo alumno.
 * Dark theme + validaciones visuales en línea.
 */
public class NuevoAlu extends JInternalFrame {

    private final NuevoAluViewModel view_model = new NuevoAluViewModel();

    private JTextField field_nombre;
    private JTextField field_edad;
    private JLabel lbl_feedback;

    public NuevoAlu() {
        super("Nuevo Alumno", true, true, false, true);
        setClosable(true);
        setIconifiable(true);
        construir_ui();
        setSize(420, 300);
    }

    private void construir_ui() {
        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBackground(UITheme.BG_SURFACE);
        contenido.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Título
        JLabel lbl_titulo = new JLabel("Nuevo Alumno");
        lbl_titulo.setFont(UITheme.FONT_TITLE);
        lbl_titulo.setForeground(UITheme.ACCENT);
        lbl_titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(lbl_titulo);
        contenido.add(Box.createVerticalStrut(20));

        // Nombre
        field_nombre = crear_campo(contenido, "Nombre completo");
        contenido.add(Box.createVerticalStrut(12));

        // Edad
        field_edad = crear_campo(contenido, "Edad");
        contenido.add(Box.createVerticalStrut(16));

        // Feedback
        lbl_feedback = new JLabel(" ");
        lbl_feedback.setFont(UITheme.FONT_SMALL);
        lbl_feedback.setForeground(UITheme.TEXT_SECONDARY);
        lbl_feedback.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(lbl_feedback);
        contenido.add(Box.createVerticalStrut(8));

        // Botón
        StyledButton btn = new StyledButton("Agregar");
        btn.setAlignmentX(Component.RIGHT_ALIGNMENT);
        btn.setPreferredSize(new Dimension(130, 36));
        btn.setMaximumSize(new Dimension(130, 36));
        btn.addActionListener(e -> agregar());

        JPanel btn_row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btn_row.setBackground(UITheme.BG_SURFACE);
        btn_row.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn_row.add(btn);
        contenido.add(btn_row);

        setContentPane(contenido);
    }

    private JTextField crear_campo(JPanel parent, String etiqueta) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UITheme.BG_SURFACE);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(UITheme.FONT_LABEL);
        lbl.setForeground(UITheme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lbl);
        panel.add(Box.createVerticalStrut(4));

        JTextField field = new JTextField();
        field.setFont(UITheme.FONT_BODY);
        field.setBackground(UITheme.BG_FIELD);
        field.setForeground(UITheme.TEXT_PRIMARY);
        field.setCaretColor(UITheme.ACCENT);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(field);
        parent.add(panel);
        return field;
    }

    private void agregar() {
        String nombre = field_nombre.getText().trim();
        String edad   = field_edad.getText().trim();

        if (nombre.isEmpty() || nombre.length() < 3) {
            mostrar_feedback("⚠  El nombre debe tener al menos 3 caracteres.", UITheme.ERROR);
            field_nombre.requestFocus();
            return;
        }
        if (edad.isEmpty()) {
            mostrar_feedback("⚠  La edad no puede estar vacía.", UITheme.ERROR);
            field_edad.requestFocus();
            return;
        }
        try {
            int edad_int = Integer.parseInt(edad);
            if (edad_int <= 0 || edad_int > 120) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            mostrar_feedback("⚠  Ingresa una edad válida (número entre 1 y 120).", UITheme.ERROR);
            field_edad.requestFocus();
            return;
        }

        view_model.agregarAlumno(nombre, edad, new NuevoAluViewModel.Callback() {
            @Override
            public void onSuccess(String mensaje) {
                field_nombre.setText("");
                field_edad.setText("");
                mostrar_feedback("✓  " + mensaje, UITheme.SUCCESS);
            }

            @Override
            public void onError(String msg) {
                mostrar_feedback("⚠  " + msg, UITheme.ERROR);
            }
        });
    }

    private void mostrar_feedback(String msg, Color color) {
        lbl_feedback.setForeground(color);
        lbl_feedback.setText(msg);
        if (color == UITheme.SUCCESS) {
            Timer t = new Timer(3000, e -> lbl_feedback.setText(" "));
            t.setRepeats(false);
            t.start();
        }
    }
}
