package view.pagos;

import view.components.UITheme;
import viewmodel.pagos.BusFichViewModel;

import Conexion.Conexion;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.util.HashMap;
import java.util.List;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

/**
 * Formulario para imprimir la ficha de pago de un alumno.
 * Dark theme con tabla estilizada.
 */
public class BusFich extends JInternalFrame {

    private final BusFichViewModel view_model = new BusFichViewModel();

    private JTextField field_busqueda;
    private JTable tabla_alumnos;
    private JLabel lbl_feedback;

    public BusFich() {
        super("Ficha de Pago", true, true, false, true);
        setClosable(true);
        setIconifiable(true);
        construir_ui();
        cargar_alumnos("");
        setSize(540, 420);
    }

    private void construir_ui() {
        JPanel contenido = new JPanel(new BorderLayout(0, 12));
        contenido.setBackground(UITheme.BG_SURFACE);
        contenido.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Panel superior (Título + Búsqueda)
        JPanel top_panel = new JPanel();
        top_panel.setLayout(new BoxLayout(top_panel, BoxLayout.Y_AXIS));
        top_panel.setBackground(UITheme.BG_SURFACE);

        JLabel lbl_titulo = new JLabel("Imprimir Ficha de Pago");
        lbl_titulo.setFont(UITheme.FONT_TITLE);
        lbl_titulo.setForeground(UITheme.ACCENT);
        lbl_titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        top_panel.add(lbl_titulo);
        top_panel.add(Box.createVerticalStrut(12));

        JPanel search = new JPanel(new BorderLayout(8, 0));
        search.setBackground(UITheme.BG_SURFACE);
        search.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel("Alumno:");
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
                cargar_alumnos(field_busqueda.getText());
            }
        });
        search.add(field_busqueda, BorderLayout.CENTER);
        top_panel.add(search);

        contenido.add(top_panel, BorderLayout.NORTH);

        // Tabla en el Centro (ocupa todo el espacio restante)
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
                imprimir_ficha();
            }
        });

        JScrollPane scroll = new JScrollPane(tabla_alumnos);
        scroll.setBackground(UITheme.BG_ELEVATED);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        contenido.add(scroll, BorderLayout.CENTER);

        // Footer en el Sur
        lbl_feedback = new JLabel("  Haz clic en un alumno para generar su ficha");
        lbl_feedback.setFont(UITheme.FONT_SMALL);
        lbl_feedback.setForeground(UITheme.TEXT_HINT);
        contenido.add(lbl_feedback, BorderLayout.SOUTH);

        setContentPane(contenido);
    }

    private void cargar_alumnos(String filtro) {
        DefaultTableModel modelo = new DefaultTableModel(new String[]{"Nombre del Alumno"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        List<String> nombres = view_model.buscarNombresAlumnos(filtro);
        for (String n : nombres) modelo.addRow(new Object[]{n});
        tabla_alumnos.setModel(modelo);
    }

    private void imprimir_ficha() {
        int fila = tabla_alumnos.getSelectedRow();
        if (fila < 0) return;
        String nombre_alumno = String.valueOf(tabla_alumnos.getValueAt(fila, 0));

        Object[] opciones = {"Imprimir", "Cancelar"};
        int resp = JOptionPane.showOptionDialog(
            this,
            "¿Generar ficha de pago para:\n\"" + nombre_alumno + "\"?",
            "Confirmar impresión",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE,
            null, opciones, "Imprimir"
        );

        if (resp == JOptionPane.YES_OPTION) {
            try {
                Connection db_conn = Conexion.getConnection();
                HashMap<String, Object> parametros = new HashMap<>();
                parametros.put("nombre", nombre_alumno);
                JasperReport jr = JasperCompileManager.compileReport(
                    getClass().getResourceAsStream("/Reportes/reporte.jrxml")
                );
                JasperPrint jp = JasperFillManager.fillReport(jr, parametros, db_conn);
                JasperViewer jv = new JasperViewer(jp, false);
                jv.setVisible(true);
            } catch (Exception e) {
                lbl_feedback.setForeground(UITheme.ERROR);
                lbl_feedback.setText("⚠  Error al generar reporte: " + e.getMessage());
            }
        }
    }
}
