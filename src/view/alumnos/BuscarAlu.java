package view.alumnos;

import view.components.UITheme;
import viewmodel.alumnos.BuscarAluViewModel;
import view.frames.Inicio;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Buscador de alumnos para asignar clases.
 * Muestra una tabla con resultados filtrados por nombre.
 * Al hacer clic en un alumno, abre AsigAlu con sus clases ya cargadas.
 */
public class BuscarAlu extends JInternalFrame {

    private final AsigAlu asig_view = new AsigAlu();
    private final BuscarAluViewModel view_model = new BuscarAluViewModel();

    private JTextField field_busqueda;
    private JTable tabla_alumnos;
    private JLabel lbl_titulo;

    public BuscarAlu() {
        super("Buscar Alumno", true, true, false, true);
        setClosable(true);
        setIconifiable(true);
        construir_ui();
        cargar_tabla("");
        setSize(560, 440);
    }

    private void construir_ui() {
        JPanel contenido = new JPanel(new BorderLayout(0, 16));
        contenido.setBackground(UITheme.BG_SURFACE);
        contenido.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Panel superior (Título + Búsqueda)
        JPanel top_panel = new JPanel();
        top_panel.setLayout(new BoxLayout(top_panel, BoxLayout.Y_AXIS));
        top_panel.setBackground(UITheme.BG_SURFACE);

        lbl_titulo = new JLabel("Buscar Alumno para Asignar Clases");
        lbl_titulo.setFont(UITheme.FONT_TITLE);
        lbl_titulo.setForeground(UITheme.ACCENT);
        lbl_titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        top_panel.add(lbl_titulo);
        top_panel.add(Box.createVerticalStrut(12));

        JPanel search_panel = new JPanel(new BorderLayout(8, 0));
        search_panel.setBackground(UITheme.BG_SURFACE);
        search_panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl_nombre = new JLabel("Nombre:");
        lbl_nombre.setFont(UITheme.FONT_LABEL);
        lbl_nombre.setForeground(UITheme.TEXT_SECONDARY);
        search_panel.add(lbl_nombre, BorderLayout.WEST);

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
            public void keyReleased(java.awt.event.KeyEvent evt) {
                cargar_tabla(field_busqueda.getText());
            }
        });
        search_panel.add(field_busqueda, BorderLayout.CENTER);
        top_panel.add(search_panel);

        contenido.add(top_panel, BorderLayout.NORTH);

        // ── Tabla de resultados ───────────────────────────────────────────────
        tabla_alumnos = new JTable();
        tabla_alumnos.setFont(UITheme.FONT_BODY);
        tabla_alumnos.setBackground(UITheme.BG_ELEVATED);
        tabla_alumnos.setForeground(UITheme.TEXT_PRIMARY);
        tabla_alumnos.setGridColor(UITheme.BORDER);
        tabla_alumnos.setRowHeight(28);
        tabla_alumnos.setSelectionBackground(UITheme.ACCENT);
        tabla_alumnos.setSelectionForeground(new Color(0x0F, 0x0F, 0x0F));
        tabla_alumnos.setShowGrid(true);
        tabla_alumnos.getTableHeader().setFont(UITheme.FONT_LABEL);
        tabla_alumnos.getTableHeader().setBackground(UITheme.BG_SURFACE);
        tabla_alumnos.getTableHeader().setForeground(UITheme.TEXT_SECONDARY);
        tabla_alumnos.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                abrir_asig_alu();
            }
        });

        JScrollPane scroll = new JScrollPane(tabla_alumnos);
        scroll.setBackground(UITheme.BG_ELEVATED);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        contenido.add(scroll, BorderLayout.CENTER);

        setContentPane(contenido);
    }

    private void cargar_tabla(String filtro) {
        DefaultTableModel modelo = new DefaultTableModel(new String[]{"Nombre del Alumno"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        List<String> nombres = view_model.buscarNombresAlumnos(filtro);
        for (String nombre : nombres) {
            modelo.addRow(new Object[]{nombre});
        }
        tabla_alumnos.setModel(modelo);
    }

    private void abrir_asig_alu() {
        int fila = tabla_alumnos.getSelectedRow();
        if (fila < 0) return;

        String nombre_alumno = String.valueOf(tabla_alumnos.getValueAt(fila, 0));
        // Cargar clases en la vista de asignación
        asig_view.cargar_clases_alumno(nombre_alumno);

        Inicio.abrir_frame_externo(asig_view);
        dispose();
    }
}
