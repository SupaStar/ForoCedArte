package view.clases;

import view.components.StyledButton;
import view.components.UITheme;
import viewmodel.clases.NuevaClaseViewModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Formulario para crear una nueva clase.
 * Usa un panel dinámico de horarios en lugar de combos hardcodeados.
 * Al marcar un día se añade una fila con JSpinner de hora inicio/fin.
 */
public class NuevaClase extends JInternalFrame {

    private static final String[] HORAS = {
        "07:00","07:30","08:00","08:30","09:00","09:30","10:00","10:30",
        "11:00","11:30","12:00","12:30","13:00","13:30","14:00","14:30",
        "15:00","15:30","16:00","16:30","17:00","17:30","18:00","18:30",
        "19:00","19:30","20:00","20:30","21:00"
    };

    // Días en orden canónico
    private static final String[] DIAS_NOMBRES = {
        "Lunes","Martes","Miércoles","Jueves","Viernes","Sábado","Domingo"
    };

    private final NuevaClaseViewModel view_model = new NuevaClaseViewModel();

    // Controles superiores
    private JTextField field_nombre;
    private JTextField field_costo;

    // Checkboxes de días
    private final Map<String, JCheckBox> checkboxes_dias = new LinkedHashMap<>();

    // Panel dinámico de horarios y su mapa de filas
    private JPanel horarios_panel;
    private final Map<String, HoraFila> filas_horario = new LinkedHashMap<>();

    // Label de error global
    private JLabel lbl_error;

    public NuevaClase() {
        super("Nueva Clase", true, true, false, true);
        setClosable(true);
        setIconifiable(true);
        construir_ui();
        pack();
        setPreferredSize(new Dimension(600, 520));
        setSize(600, 520);
    }

    // ── UI ────────────────────────────────────────────────────────────────────
    private void construir_ui() {
        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBackground(UITheme.BG_SURFACE);
        contenido.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Título
        JLabel lbl_titulo = new JLabel("Nueva Clase");
        lbl_titulo.setFont(UITheme.FONT_TITLE);
        lbl_titulo.setForeground(UITheme.ACCENT);
        lbl_titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(lbl_titulo);
        contenido.add(Box.createVerticalStrut(20));

        // Nombre
        field_nombre = crear_campo(contenido, "Nombre de la clase");
        contenido.add(Box.createVerticalStrut(12));

        // Costo
        field_costo = crear_campo(contenido, "Costo ($)");
        contenido.add(Box.createVerticalStrut(20));

        // Separador
        contenido.add(crear_separador("Días y Horarios"));
        contenido.add(Box.createVerticalStrut(12));

        // Checkboxes de días
        JPanel dias_panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        dias_panel.setBackground(UITheme.BG_SURFACE);
        dias_panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (String dia : DIAS_NOMBRES) {
            JCheckBox cb = new JCheckBox(dia);
            cb.setFont(UITheme.FONT_BODY);
            cb.setForeground(UITheme.TEXT_PRIMARY);
            cb.setBackground(UITheme.BG_SURFACE);
            cb.setFocusPainted(false);
            cb.addActionListener(e -> actualizar_panel_horarios(dia, cb.isSelected()));
            checkboxes_dias.put(dia, cb);
            dias_panel.add(cb);
        }
        contenido.add(dias_panel);
        contenido.add(Box.createVerticalStrut(16));

        // Panel dinámico de horarios (scroll)
        horarios_panel = new JPanel();
        horarios_panel.setLayout(new BoxLayout(horarios_panel, BoxLayout.Y_AXIS));
        horarios_panel.setBackground(UITheme.BG_ELEVATED);
        horarios_panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1),
            new EmptyBorder(8, 12, 8, 12)
        ));

        JLabel hint = new JLabel("  Selecciona los días para configurar sus horarios");
        hint.setFont(UITheme.FONT_SMALL);
        hint.setForeground(UITheme.TEXT_HINT);
        horarios_panel.add(hint);

        JScrollPane scroll_horarios = new JScrollPane(horarios_panel);
        scroll_horarios.setBackground(UITheme.BG_ELEVATED);
        scroll_horarios.setBorder(BorderFactory.createEmptyBorder());
        scroll_horarios.setPreferredSize(new Dimension(540, 160));
        scroll_horarios.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(scroll_horarios);
        contenido.add(Box.createVerticalStrut(16));

        // Error label
        lbl_error = new JLabel(" ");
        lbl_error.setFont(UITheme.FONT_SMALL);
        lbl_error.setForeground(UITheme.ERROR);
        lbl_error.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(lbl_error);
        contenido.add(Box.createVerticalStrut(8));

        // Botón Guardar
        StyledButton btn_guardar = new StyledButton("Guardar");
        btn_guardar.setAlignmentX(Component.RIGHT_ALIGNMENT);
        btn_guardar.setPreferredSize(new Dimension(140, 38));
        btn_guardar.setMaximumSize(new Dimension(140, 38));
        btn_guardar.addActionListener(e -> guardar());

        JPanel btn_panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btn_panel.setBackground(UITheme.BG_SURFACE);
        btn_panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn_panel.add(btn_guardar);
        contenido.add(btn_panel);

        setContentPane(contenido);
    }

    // ── Helpers de construcción ───────────────────────────────────────────────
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

    private JSeparator crear_separador(String label) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setBackground(UITheme.BG_SURFACE);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_SUBTITLE);
        lbl.setForeground(UITheme.ACCENT);
        p.add(lbl);
        return new JSeparator() {{ setForeground(UITheme.BORDER); }};
    }

    // ── Lógica de panel dinámico ──────────────────────────────────────────────

    /**
     * Añade o quita la fila de horario para el día indicado.
     * Este método reemplaza los 14 if/else de la versión anterior.
     */
    private void actualizar_panel_horarios(String dia, boolean seleccionado) {
        if (seleccionado) {
            // Solo agregar si no existe ya
            if (!filas_horario.containsKey(dia)) {
                HoraFila fila = new HoraFila(dia);
                filas_horario.put(dia, fila);
                // Insertar en el orden canónico
                reconstruir_panel_horarios();
            }
        } else {
            filas_horario.remove(dia);
            reconstruir_panel_horarios();
        }
    }

    private void reconstruir_panel_horarios() {
        horarios_panel.removeAll();

        if (filas_horario.isEmpty()) {
            JLabel hint = new JLabel("  Selecciona los días para configurar sus horarios");
            hint.setFont(UITheme.FONT_SMALL);
            hint.setForeground(UITheme.TEXT_HINT);
            horarios_panel.add(hint);
        } else {
            // Encabezado de columnas
            JPanel header = new JPanel(new GridLayout(1, 3, 8, 0));
            header.setBackground(UITheme.BG_ELEVATED);
            header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
            JLabel h1 = new JLabel("Día");
            JLabel h2 = new JLabel("Inicio");
            JLabel h3 = new JLabel("Fin");
            for (JLabel h : new JLabel[]{h1, h2, h3}) {
                h.setFont(UITheme.FONT_SMALL);
                h.setForeground(UITheme.TEXT_HINT);
                header.add(h);
            }
            horarios_panel.add(header);
            horarios_panel.add(Box.createVerticalStrut(4));

            // Ordenar según el orden canónico de DIAS_NOMBRES
            for (String dia_ord : DIAS_NOMBRES) {
                if (filas_horario.containsKey(dia_ord)) {
                    horarios_panel.add(filas_horario.get(dia_ord).panel);
                    horarios_panel.add(Box.createVerticalStrut(4));
                }
            }
        }

        horarios_panel.revalidate();
        horarios_panel.repaint();
    }

    // ── Guardar ───────────────────────────────────────────────────────────────
    private void guardar() {
        lbl_error.setText(" ");

        String nombre_clase = field_nombre.getText().trim();
        String costo_str    = field_costo.getText().trim();

        // Validaciones
        if (nombre_clase.isEmpty()) {
            mostrar_error("El nombre de la clase no puede estar vacío.");
            field_nombre.requestFocus();
            return;
        }
        if (nombre_clase.length() < 3) {
            mostrar_error("El nombre debe tener al menos 3 caracteres.");
            field_nombre.requestFocus();
            return;
        }

        int costo_clase;
        try {
            costo_clase = Integer.parseInt(costo_str);
            if (costo_clase < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            mostrar_error("El costo debe ser un número entero positivo.");
            field_costo.requestFocus();
            return;
        }

        if (filas_horario.isEmpty()) {
            mostrar_error("Selecciona al menos un día para la clase.");
            return;
        }

        // Construir los strings de días/horarios usando el map (sin if por día)
        StringBuilder dias_sb = new StringBuilder();
        Map<String, String> horarios_map = new LinkedHashMap<>();

        for (String dia_ord : DIAS_NOMBRES) {
            if (filas_horario.containsKey(dia_ord)) {
                HoraFila fila = filas_horario.get(dia_ord);
                String inicio = fila.combo_inicio.getSelectedItem().toString();
                String fin    = fila.combo_fin.getSelectedItem().toString();

                // Validar que fin > inicio
                if (inicio.compareTo(fin) >= 0) {
                    mostrar_error("La hora de fin debe ser posterior al inicio (" + dia_ord + ").");
                    return;
                }

                if (dias_sb.length() > 0) dias_sb.append(",");
                dias_sb.append(dia_ord);
                horarios_map.put(dia_ord, inicio + "-" + fin);
            }
        }

        // Extraer valores para el ViewModel (se conserva el contrato existente)
        String lune  = horarios_map.getOrDefault("Lunes", "");
        String mart  = horarios_map.getOrDefault("Martes", "");
        String mierc = horarios_map.getOrDefault("Miércoles", "");
        String juev  = horarios_map.getOrDefault("Jueves", "");
        String viern = horarios_map.getOrDefault("Viernes", "");
        String saba  = horarios_map.getOrDefault("Sábado", "");
        String domi  = horarios_map.getOrDefault("Domingo", "");

        view_model.agregarClase(nombre_clase, costo_clase, dias_sb.toString(),
                lune, mart, mierc, juev, viern, saba, domi,
                new NuevaClaseViewModel.Callback() {
                    @Override
                    public void onSuccess(String mensaje) {
                        limpiar_formulario();
                        mostrar_exito(mensaje);
                    }

                    @Override
                    public void onError(String msg) {
                        mostrar_error(msg);
                    }
                });
    }

    private void limpiar_formulario() {
        field_nombre.setText("");
        field_costo.setText("");
        for (JCheckBox cb : checkboxes_dias.values()) cb.setSelected(false);
        filas_horario.clear();
        reconstruir_panel_horarios();
        lbl_error.setText(" ");
    }

    private void mostrar_error(String msg) {
        lbl_error.setForeground(UITheme.ERROR);
        lbl_error.setText("⚠  " + msg);
    }

    private void mostrar_exito(String msg) {
        lbl_error.setForeground(UITheme.SUCCESS);
        lbl_error.setText("✓  " + msg);
        Timer t = new Timer(3000, e -> lbl_error.setText(" "));
        t.setRepeats(false);
        t.start();
    }

    // ── Clase interna: fila de horario por día ────────────────────────────────
    private class HoraFila {
        final JPanel panel;
        final JComboBox<String> combo_inicio;
        final JComboBox<String> combo_fin;

        HoraFila(String dia) {
            panel = new JPanel(new GridLayout(1, 3, 8, 0));
            panel.setBackground(UITheme.BG_ELEVATED);
            panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
            panel.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lbl_dia = new JLabel(dia);
            lbl_dia.setFont(UITheme.FONT_BODY);
            lbl_dia.setForeground(UITheme.ACCENT);

            combo_inicio = new JComboBox<>(HORAS);
            combo_inicio.setSelectedItem("10:00");
            combo_inicio.setFont(UITheme.FONT_BODY);

            combo_fin = new JComboBox<>(HORAS);
            combo_fin.setSelectedItem("11:00");
            combo_fin.setFont(UITheme.FONT_BODY);

            panel.add(lbl_dia);
            panel.add(combo_inicio);
            panel.add(combo_fin);
        }
    }
}
