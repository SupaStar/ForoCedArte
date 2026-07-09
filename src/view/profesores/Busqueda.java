package view.profesores;

import view.components.UITheme;
import viewmodel.profesores.BusquedaProfViewModel;
import view.frames.Inicio;
import model.profesores.Profesor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Búsqueda de profesores para ver/editar sus datos.
 * Dark theme con tabla filtrable en tiempo real.
 */
public class Busqueda extends JInternalFrame {

    private final BusquedaProfViewModel view_model = new BusquedaProfViewModel();

    private JTextField field_busqueda;
    private JTable tabla_profesores;

    public Busqueda() {
        super("Buscar Profesor", true, true, false, true);
        setClosable(true);
        setIconifiable(true);
        construir_ui();
        cargar_tabla("");
        setSize(480, 360);
    }

    private void construir_ui() {
        JPanel contenido = new JPanel(new BorderLayout(0, 12));
        contenido.setBackground(UITheme.BG_SURFACE);
        contenido.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Panel superior (Título + Búsqueda)
        JPanel top_panel = new JPanel();
        top_panel.setLayout(new BoxLayout(top_panel, BoxLayout.Y_AXIS));
        top_panel.setBackground(UITheme.BG_SURFACE);

        JLabel lbl_titulo = new JLabel("Buscar Profesor");
        lbl_titulo.setFont(UITheme.FONT_TITLE);
        lbl_titulo.setForeground(UITheme.ACCENT);
        lbl_titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        top_panel.add(lbl_titulo);
        top_panel.add(Box.createVerticalStrut(12));

        JPanel search = new JPanel(new BorderLayout(8, 0));
        search.setBackground(UITheme.BG_SURFACE);
        search.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel("Nombre:");
        lbl.setFont(UITheme.FONT_LABEL);
        lbl.setForeground(UITheme.TEXT_SECONDARY);
        search.add(lbl, BorderLayout.WEST);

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
        tabla_profesores = new JTable();
        tabla_profesores.setFont(UITheme.FONT_BODY);
        tabla_profesores.setBackground(UITheme.BG_ELEVATED);
        tabla_profesores.setForeground(UITheme.TEXT_PRIMARY);
        tabla_profesores.setGridColor(UITheme.BORDER);
        tabla_profesores.setRowHeight(28);
        tabla_profesores.setSelectionBackground(UITheme.ACCENT);
        tabla_profesores.setSelectionForeground(new Color(0x0F, 0x0F, 0x0F));
        tabla_profesores.getTableHeader().setFont(UITheme.FONT_LABEL);
        tabla_profesores.getTableHeader().setBackground(UITheme.BG_SURFACE);
        tabla_profesores.getTableHeader().setForeground(UITheme.TEXT_SECONDARY);
        tabla_profesores.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                abrir_ver_profe();
            }
        });

        JScrollPane scroll = new JScrollPane(tabla_profesores);
        scroll.setBackground(UITheme.BG_ELEVATED);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        contenido.add(scroll, BorderLayout.CENTER);

        // Footer en el Sur
        JLabel hint = new JLabel("  Haz clic en un profesor para ver y editar sus datos");
        hint.setFont(UITheme.FONT_SMALL);
        hint.setForeground(UITheme.TEXT_HINT);
        contenido.add(hint, BorderLayout.SOUTH);

        setContentPane(contenido);
    }

    private void cargar_tabla(String filtro) {
        DefaultTableModel modelo = new DefaultTableModel(new String[]{"Nombre del Profesor"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        List<String> nombres = view_model.buscarNombresProfesores(filtro);
        for (String n : nombres) modelo.addRow(new Object[]{n});
        tabla_profesores.setModel(modelo);
    }

    private void abrir_ver_profe() {
        int fila = tabla_profesores.getSelectedRow();
        if (fila < 0) return;
        String nombre = String.valueOf(tabla_profesores.getValueAt(fila, 0));

        Profesor prof = view_model.obtenerDetallesProfesor(nombre);
        if (prof != null) {
            VerProfe ver = new VerProfe();
            ver.jTextField1.setText(prof.getNombre());
            ver.jTextField2.setText(prof.getNumtel());
            ver.jTextField3.setText(prof.getCorreo());
            ver.jTextField4.setText(prof.getDireccion());
            ver.jTextField5.setText(prof.getCarrera());
            ver.jTextArea1.setText(prof.getAntecedentes());
            ver.jTextArea2.setText(prof.getNotas());
            ver.jComboBox1.setSelectedItem(prof.getClase());

            Inicio.abrir_frame_externo(ver);
            dispose();
        }
    }
}
