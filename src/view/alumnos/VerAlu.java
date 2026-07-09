package view.alumnos;

import view.components.UITheme;
import viewmodel.alumnos.VerAluViewModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Formulario para eliminar alumnos (con búsqueda en tabla).
 * Dark theme + confirmación de eliminación rediseñada.
 */
public class VerAlu extends JInternalFrame {

    private final VerAluViewModel view_model = new VerAluViewModel();

    private JTextField field_busqueda;
    private JTable tabla_alumnos;
    private JLabel lbl_feedback;

    public VerAlu() {
        super("Ver / Eliminar Alumnos", true, true, false, true);
        setClosable(true);
        setIconifiable(true);
        construir_ui();
        cargar_tabla("");
        setSize(560, 440);
    }

    private void construir_ui() {
        JPanel contenido = new JPanel(new BorderLayout(0, 12));
        contenido.setBackground(UITheme.BG_SURFACE);
        contenido.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Panel superior (Título + Búsqueda)
        JPanel top_panel = new JPanel();
        top_panel.setLayout(new BoxLayout(top_panel, BoxLayout.Y_AXIS));
        top_panel.setBackground(UITheme.BG_SURFACE);

        JLabel lbl_titulo = new JLabel("Eliminar Alumnos");
        lbl_titulo.setFont(UITheme.FONT_TITLE);
        lbl_titulo.setForeground(UITheme.ACCENT);
        lbl_titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        top_panel.add(lbl_titulo);
        top_panel.add(Box.createVerticalStrut(12));

        JPanel search = new JPanel(new BorderLayout(8, 0));
        search.setBackground(UITheme.BG_SURFACE);
        search.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl_nombre = new JLabel("Nombre:");
        lbl_nombre.setFont(UITheme.FONT_LABEL);
        lbl_nombre.setForeground(UITheme.TEXT_SECONDARY);
        search.add(lbl_nombre, BorderLayout.WEST);

        field_busqueda = new JTextField();
        field_busqueda.setFont(UITheme.FONT_BODY);
        field_busqueda.setBackground(UITheme.BG_FIELD);
        field_busqueda.setForeground(UITheme.TEXT_PRIMARY);
        field_busqueda.setCaretColor(UITheme.ACCENT);
        field_busqueda.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        field_busqueda.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                cargar_tabla(field_busqueda.getText());
            }
        });
        search.add(field_busqueda, BorderLayout.CENTER);
        top_panel.add(search);

        contenido.add(top_panel, BorderLayout.NORTH);

        // Tabla en el Centro
        tabla_alumnos = new JTable();
        tabla_alumnos.setFont(UITheme.FONT_BODY);
        tabla_alumnos.setBackground(UITheme.BG_ELEVATED);
        tabla_alumnos.setForeground(UITheme.TEXT_PRIMARY);
        tabla_alumnos.setGridColor(UITheme.BORDER);
        tabla_alumnos.setRowHeight(28);
        tabla_alumnos.setSelectionBackground(UITheme.ACCENT);
        tabla_alumnos.setSelectionForeground(new Color(0x0F, 0x0F, 0x0F));
        tabla_alumnos.getTableHeader().setFont(UITheme.FONT_LABEL);
        tabla_alumnos.getTableHeader().setBackground(UITheme.BG_SURFACE);
        tabla_alumnos.getTableHeader().setForeground(UITheme.TEXT_SECONDARY);
        tabla_alumnos.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                confirmar_eliminar();
            }
        });

        JScrollPane scroll = new JScrollPane(tabla_alumnos);
        scroll.setBackground(UITheme.BG_ELEVATED);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        contenido.add(scroll, BorderLayout.CENTER);

        // Footer en el Sur
        lbl_feedback = new JLabel("  Haz clic en un alumno para eliminarlo");
        lbl_feedback.setFont(UITheme.FONT_SMALL);
        lbl_feedback.setForeground(UITheme.TEXT_HINT);
        contenido.add(lbl_feedback, BorderLayout.SOUTH);

        setContentPane(contenido);
    }

    private void cargar_tabla(String filtro) {
        DefaultTableModel modelo = new DefaultTableModel(new String[]{"Nombre del Alumno"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        List<String> nombres = view_model.buscarNombresAlumnos(filtro);
        for (String n : nombres) modelo.addRow(new Object[]{n});
        tabla_alumnos.setModel(modelo);
    }

    private void confirmar_eliminar() {
        int fila = tabla_alumnos.getSelectedRow();
        if (fila < 0) return;
        String nombre = String.valueOf(tabla_alumnos.getValueAt(fila, 0));

        Object[] opciones = {"Eliminar", "Cancelar"};
        int resp = JOptionPane.showOptionDialog(
            this,
            "¿Deseas eliminar al alumno:\n\"" + nombre + "\"?",
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE,
            null, opciones, "Cancelar"
        );

        if (resp == JOptionPane.YES_OPTION) {
            view_model.eliminarAlumno(nombre, new VerAluViewModel.Callback() {
                @Override
                public void onSuccess(String mensaje) {
                    lbl_feedback.setForeground(UITheme.SUCCESS);
                    lbl_feedback.setText("✓  " + mensaje);
                    cargar_tabla(field_busqueda.getText());
                }

                @Override
                public void onError(String msg) {
                    lbl_feedback.setForeground(UITheme.ERROR);
                    lbl_feedback.setText("⚠  " + msg);
                }
            });
        }
    }
}
