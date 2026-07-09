package view.alumnos;

import view.components.StyledButton;
import view.components.UITheme;
import viewmodel.alumnos.AsigAluViewModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Formulario para asignar clases a un alumno.
 * Reemplaza los 7 JComboBox fijos por un panel dual de JList con selección
 * múltiple sin límite (N clases).
 */
public class AsigAlu extends JInternalFrame {

    private final AsigAluViewModel view_model = new AsigAluViewModel();

    // Etiqueta pública que BuscarAlu escribe con el nombre del alumno
    public JLabel lbl_nombre_alumno;

    // Modelos de las dos listas
    private final DefaultListModel<String> modelo_disponibles = new DefaultListModel<>();
    private final DefaultListModel<String> modelo_asignadas   = new DefaultListModel<>();

    // Listas visuales
    private JList<String> lista_disponibles;
    private JList<String> lista_asignadas;

    // Label de feedback
    private JLabel lbl_feedback;

    public AsigAlu() {
        super("Asignar Clases", true, true, false, true);
        setClosable(true);
        setIconifiable(true);
        construir_ui();
        cargar_clases_disponibles();
        setSize(580, 440);
    }

    // ── UI ────────────────────────────────────────────────────────────────────
    private void construir_ui() {
        JPanel contenido = new JPanel(new BorderLayout(0, 16));
        contenido.setBackground(UITheme.BG_SURFACE);
        contenido.setBorder(new EmptyBorder(20, 24, 20, 24));

        // ── Encabezado: alumno ────────────────────────────────────────────────
        JPanel header_panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        header_panel.setBackground(UITheme.BG_SURFACE);

        JLabel lbl_titulo = new JLabel("Asignar Clases");
        lbl_titulo.setFont(UITheme.FONT_TITLE);
        lbl_titulo.setForeground(UITheme.ACCENT);
        header_panel.add(lbl_titulo);

        JLabel lbl_sep = new JLabel(" —  Alumno:");
        lbl_sep.setFont(UITheme.FONT_BODY);
        lbl_sep.setForeground(UITheme.TEXT_SECONDARY);
        header_panel.add(lbl_sep);

        lbl_nombre_alumno = new JLabel("(sin selección)");
        lbl_nombre_alumno.setFont(UITheme.FONT_SUBTITLE);
        lbl_nombre_alumno.setForeground(UITheme.TEXT_PRIMARY);
        header_panel.add(lbl_nombre_alumno);

        contenido.add(header_panel, BorderLayout.NORTH);

        // ── Centro: panel dual de listas ──────────────────────────────────────
        JPanel dual_panel = new JPanel(new GridBagLayout());
        dual_panel.setBackground(UITheme.BG_SURFACE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(4, 4, 4, 4);

        // Lista izquierda: disponibles
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1; gbc.weighty = 0;
        JLabel lbl_disp = new JLabel("Clases disponibles");
        lbl_disp.setFont(UITheme.FONT_LABEL);
        lbl_disp.setForeground(UITheme.TEXT_SECONDARY);
        dual_panel.add(lbl_disp, gbc);

        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 1;
        JLabel lbl_asig = new JLabel("Clases asignadas");
        lbl_asig.setFont(UITheme.FONT_LABEL);
        lbl_asig.setForeground(UITheme.ACCENT);
        dual_panel.add(lbl_asig, gbc);

        lista_disponibles = construir_lista(modelo_disponibles);
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 1; gbc.weighty = 1;
        dual_panel.add(new JScrollPane(lista_disponibles), gbc);

        // Botones centrales
        JPanel btn_col = new JPanel();
        btn_col.setLayout(new BoxLayout(btn_col, BoxLayout.Y_AXIS));
        btn_col.setBackground(UITheme.BG_SURFACE);
        btn_col.setBorder(new EmptyBorder(0, 8, 0, 8));

        JButton btn_agregar  = crear_btn_mini(">", "Agregar clase");
        JButton btn_quitar   = crear_btn_mini("<", "Quitar clase");
        JButton btn_agregar_todos = crear_btn_mini(">>", "Agregar todas");
        JButton btn_quitar_todos  = crear_btn_mini("<<", "Quitar todas");

        btn_agregar.addActionListener(e -> mover_seleccion(lista_disponibles, modelo_disponibles, modelo_asignadas));
        btn_quitar.addActionListener(e  -> mover_seleccion(lista_asignadas, modelo_asignadas, modelo_disponibles));
        btn_agregar_todos.addActionListener(e -> mover_todos(modelo_disponibles, modelo_asignadas));
        btn_quitar_todos.addActionListener(e  -> mover_todos(modelo_asignadas, modelo_disponibles));

        btn_col.add(Box.createVerticalGlue());
        btn_col.add(btn_agregar_todos);
        btn_col.add(Box.createVerticalStrut(8));
        btn_col.add(btn_agregar);
        btn_col.add(Box.createVerticalStrut(16));
        btn_col.add(btn_quitar);
        btn_col.add(Box.createVerticalStrut(8));
        btn_col.add(btn_quitar_todos);
        btn_col.add(Box.createVerticalGlue());

        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0; gbc.weighty = 1;
        dual_panel.add(btn_col, gbc);

        lista_asignadas = construir_lista(modelo_asignadas);
        gbc.gridx = 2; gbc.gridy = 1; gbc.weightx = 1; gbc.weighty = 1;
        dual_panel.add(new JScrollPane(lista_asignadas), gbc);

        contenido.add(dual_panel, BorderLayout.CENTER);

        // ── Pie: feedback + botón asignar ─────────────────────────────────────
        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setBackground(UITheme.BG_SURFACE);

        lbl_feedback = new JLabel(" ");
        lbl_feedback.setFont(UITheme.FONT_SMALL);
        lbl_feedback.setForeground(UITheme.TEXT_SECONDARY);
        footer.add(lbl_feedback, BorderLayout.CENTER);

        StyledButton btn_asignar = new StyledButton("Asignar");
        btn_asignar.setPreferredSize(new Dimension(130, 36));
        btn_asignar.addActionListener(e -> asignar());
        footer.add(btn_asignar, BorderLayout.EAST);

        contenido.add(footer, BorderLayout.SOUTH);
        setContentPane(contenido);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private JList<String> construir_lista(DefaultListModel<String> model) {
        JList<String> lista = new JList<>(model);
        lista.setFont(UITheme.FONT_BODY);
        lista.setBackground(UITheme.BG_ELEVATED);
        lista.setForeground(UITheme.TEXT_PRIMARY);
        lista.setSelectionBackground(UITheme.ACCENT);
        lista.setSelectionForeground(new Color(0x0F, 0x0F, 0x0F));
        lista.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        lista.setFixedCellHeight(28);
        lista.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER),
            new EmptyBorder(4, 8, 4, 8)
        ));
        return lista;
    }

    private JButton crear_btn_mini(String texto, String tooltip) {
        JButton btn = new JButton(texto);
        btn.setFont(UITheme.FONT_SMALL);
        btn.setToolTipText(tooltip);
        btn.setFocusPainted(false);
        btn.setBackground(UITheme.BG_ELEVATED);
        btn.setForeground(UITheme.ACCENT);
        btn.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(50, 28));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        return btn;
    }

    // ── Carga de datos ────────────────────────────────────────────────────────
    private void cargar_clases_disponibles() {
        List<String> clases = view_model.obtenerNombresClases();
        modelo_disponibles.clear();
        for (String c : clases) {
            modelo_disponibles.addElement(c);
        }
    }

    /**
     * Carga las clases ya asignadas al alumno y las separa de las disponibles.
     * Llamado desde BuscarAlu cuando selecciona un alumno.
     */
    public void cargar_clases_alumno(String nombre_alumno) {
        lbl_nombre_alumno.setText(nombre_alumno);

        // Obtener clases ya asignadas
        List<String> ya_asignadas = view_model.obtenerListaClasesAlumno(nombre_alumno);

        // Resetear modelos
        modelo_asignadas.clear();
        cargar_clases_disponibles();

        // Mover las ya asignadas al lado derecho
        for (String clase : ya_asignadas) {
            if (!clase.isBlank()) {
                modelo_disponibles.removeElement(clase);
                modelo_asignadas.addElement(clase);
            }
        }
    }

    // ── Movimiento entre listas ───────────────────────────────────────────────
    private void mover_seleccion(JList<String> origen, DefaultListModel<String> modelo_origen,
                                  DefaultListModel<String> modelo_destino) {
        List<String> seleccion = origen.getSelectedValuesList();
        if (seleccion.isEmpty()) return;
        for (String item : seleccion) {
            modelo_origen.removeElement(item);
            modelo_destino.addElement(item);
        }
    }

    private void mover_todos(DefaultListModel<String> origen, DefaultListModel<String> destino) {
        List<String> todos = new ArrayList<>();
        for (int i = 0; i < origen.size(); i++) todos.add(origen.getElementAt(i));
        origen.clear();
        for (String item : todos) destino.addElement(item);
    }

    // ── Guardar asignación ────────────────────────────────────────────────────
    private void asignar() {
        String nombre_alumno = lbl_nombre_alumno.getText();
        if (nombre_alumno.equals("(sin selección)") || nombre_alumno.isBlank()) {
            lbl_feedback.setForeground(UITheme.ERROR);
            lbl_feedback.setText("⚠  No hay alumno seleccionado.");
            return;
        }
        if (modelo_asignadas.isEmpty()) {
            lbl_feedback.setForeground(UITheme.ERROR);
            lbl_feedback.setText("⚠  Agrega al menos una clase antes de asignar.");
            return;
        }

        // Construir string CSV de clases asignadas
        List<String> clases_lista = new ArrayList<>();
        for (int i = 0; i < modelo_asignadas.size(); i++) {
            clases_lista.add(modelo_asignadas.getElementAt(i));
        }
        String clases_csv = String.join(",", clases_lista);

        view_model.asignarClases(nombre_alumno, clases_csv, new AsigAluViewModel.Callback() {
            @Override
            public void onSuccess(String mensaje) {
                lbl_feedback.setForeground(UITheme.SUCCESS);
                lbl_feedback.setText("✓  " + mensaje);
                Timer t = new Timer(3000, ev -> lbl_feedback.setText(" "));
                t.setRepeats(false);
                t.start();
            }

            @Override
            public void onError(String msg) {
                lbl_feedback.setForeground(UITheme.ERROR);
                lbl_feedback.setText("⚠  " + msg);
            }
        });
    }
}
