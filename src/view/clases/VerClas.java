package view.clases;

import model.clases.Clase;
import view.components.StyledButton;
import view.components.UITheme;
import viewmodel.clases.VerClasViewModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Formulario para ver y editar clases existentes.
 * Usa el mismo panel dinámico de horarios que NuevaClase,
 * eliminando los 15 combos hardcodeados y los 7 bloques if/else duplicados.
 */
public class VerClas extends JInternalFrame {

    private static final String[] HORAS = {
        "07:00","07:30","08:00","08:30","09:00","09:30","10:00","10:30",
        "11:00","11:30","12:00","12:30","13:00","13:30","14:00","14:30",
        "15:00","15:30","16:00","16:30","17:00","17:30","18:00","18:30",
        "19:00","19:30","20:00","20:30","21:00"
    };

    private static final String[] DIAS_NOMBRES = {
        "Lunes","Martes","Miércoles","Jueves","Viernes","Sábado","Domingo"
    };

    // Mapa dia -> nombre almacenado en BD
    private static final Map<String, String> DIAS_BD = new LinkedHashMap<>() {{
        put("Lunes",     "Lunes");
        put("Martes",    "Martes");
        put("Miércoles", "Miercoles");
        put("Jueves",    "Jueves");
        put("Viernes",   "Viernes");
        put("Sábado",    "Sabado");
        put("Domingo",   "Domingo");
    }};

    private final VerClasViewModel view_model = new VerClasViewModel();

    private JComboBox<String> combo_clase;
    private JTextField field_costo;
    private final Map<String, JCheckBox> checkboxes = new LinkedHashMap<>();
    private JPanel horarios_panel;
    private final Map<String, HoraFila> filas = new LinkedHashMap<>();
    private JLabel lbl_feedback;
    private boolean cargando = false; // evita reacciones durante carga programática

    public VerClas() {
        super("Ver / Editar Clases", true, true, false, true);
        setClosable(true);
        setIconifiable(true);
        construir_ui();
        cargar_clases_combo();
        setSize(620, 560);
    }

    private void construir_ui() {
        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBackground(UITheme.BG_SURFACE);
        contenido.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel lbl_titulo = new JLabel("Ver / Editar Clases");
        lbl_titulo.setFont(UITheme.FONT_TITLE);
        lbl_titulo.setForeground(UITheme.ACCENT);
        lbl_titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(lbl_titulo);
        contenido.add(Box.createVerticalStrut(16));

        // Selector de clase
        JLabel lbl_sel = new JLabel("Selecciona la clase a editar");
        lbl_sel.setFont(UITheme.FONT_LABEL);
        lbl_sel.setForeground(UITheme.TEXT_SECONDARY);
        lbl_sel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(lbl_sel);
        contenido.add(Box.createVerticalStrut(4));

        combo_clase = new JComboBox<>();
        combo_clase.setFont(UITheme.FONT_BODY);
        combo_clase.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        combo_clase.setAlignmentX(Component.LEFT_ALIGNMENT);
        combo_clase.addActionListener(e -> {
            if (!cargando) cargar_datos_clase();
        });
        contenido.add(combo_clase);
        contenido.add(Box.createVerticalStrut(16));

        // Costo
        JPanel p_costo = new JPanel();
        p_costo.setLayout(new BoxLayout(p_costo, BoxLayout.Y_AXIS));
        p_costo.setBackground(UITheme.BG_SURFACE);
        p_costo.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lbl_costo = new JLabel("Costo ($)");
        lbl_costo.setFont(UITheme.FONT_LABEL);
        lbl_costo.setForeground(UITheme.TEXT_SECONDARY);
        p_costo.add(lbl_costo);
        p_costo.add(Box.createVerticalStrut(4));
        field_costo = new JTextField();
        field_costo.setFont(UITheme.FONT_BODY);
        field_costo.setBackground(UITheme.BG_FIELD);
        field_costo.setForeground(UITheme.TEXT_PRIMARY);
        field_costo.setCaretColor(UITheme.ACCENT);
        field_costo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        field_costo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        field_costo.setAlignmentX(Component.LEFT_ALIGNMENT);
        p_costo.add(field_costo);
        contenido.add(p_costo);
        contenido.add(Box.createVerticalStrut(16));

        // Checkboxes días
        JLabel lbl_dias = new JLabel("Días");
        lbl_dias.setFont(UITheme.FONT_SUBTITLE);
        lbl_dias.setForeground(UITheme.ACCENT);
        lbl_dias.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(lbl_dias);
        contenido.add(Box.createVerticalStrut(8));

        JPanel dias_panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        dias_panel.setBackground(UITheme.BG_SURFACE);
        dias_panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (String dia : DIAS_NOMBRES) {
            JCheckBox cb = new JCheckBox(dia);
            cb.setFont(UITheme.FONT_BODY);
            cb.setForeground(UITheme.TEXT_PRIMARY);
            cb.setBackground(UITheme.BG_SURFACE);
            cb.setFocusPainted(false);
            cb.addActionListener(e -> {
                if (!cargando) actualizar_panel(dia, cb.isSelected());
            });
            checkboxes.put(dia, cb);
            dias_panel.add(cb);
        }
        contenido.add(dias_panel);
        contenido.add(Box.createVerticalStrut(12));

        // Panel dinámico de horarios
        horarios_panel = new JPanel();
        horarios_panel.setLayout(new BoxLayout(horarios_panel, BoxLayout.Y_AXIS));
        horarios_panel.setBackground(UITheme.BG_ELEVATED);
        horarios_panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1),
            new EmptyBorder(8, 12, 8, 12)
        ));
        JScrollPane scroll_h = new JScrollPane(horarios_panel);
        scroll_h.setBackground(UITheme.BG_ELEVATED);
        scroll_h.setBorder(BorderFactory.createEmptyBorder());
        scroll_h.setPreferredSize(new Dimension(560, 140));
        scroll_h.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(scroll_h);
        contenido.add(Box.createVerticalStrut(14));

        // Feedback
        lbl_feedback = new JLabel(" ");
        lbl_feedback.setFont(UITheme.FONT_SMALL);
        lbl_feedback.setForeground(UITheme.TEXT_SECONDARY);
        lbl_feedback.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(lbl_feedback);
        contenido.add(Box.createVerticalStrut(8));

        // Botón guardar
        StyledButton btn = new StyledButton("Guardar cambios");
        btn.setPreferredSize(new Dimension(160, 36));
        btn.setMaximumSize(new Dimension(160, 36));
        btn.addActionListener(e -> guardar());
        JPanel btn_row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btn_row.setBackground(UITheme.BG_SURFACE);
        btn_row.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn_row.add(btn);
        contenido.add(btn_row);

        JScrollPane scroll_main = new JScrollPane(contenido);
        scroll_main.setBackground(UITheme.BG_SURFACE);
        scroll_main.setBorder(BorderFactory.createEmptyBorder());
        scroll_main.getVerticalScrollBar().setUnitIncrement(16);
        setContentPane(scroll_main);
    }

    private void cargar_clases_combo() {
        cargando = true;
        combo_clase.removeAllItems();
        combo_clase.addItem("— Selecciona una clase —");
        List<String> nombres = view_model.obtenerNombresClases();
        for (String n : nombres) combo_clase.addItem(n);
        cargando = false;
    }

    private void cargar_datos_clase() {
        String seleccion = (String) combo_clase.getSelectedItem();
        if (seleccion == null || seleccion.startsWith("—")) {
            resetear_form();
            return;
        }

        Clase clase = view_model.obtenerDetallesClase(seleccion);
        if (clase == null) return;

        cargando = true;

        field_costo.setText(String.valueOf(clase.getCosto()));

        // Desmarcar todos y limpiar filas
        for (JCheckBox cb : checkboxes.values()) cb.setSelected(false);
        filas.clear();

        // Parsear días guardados
        String dias_csv = clase.getDias();
        if (dias_csv != null && !dias_csv.isBlank()) {
            for (String dia_bd : dias_csv.split(",")) {
                dia_bd = dia_bd.trim();
                // Encontrar el nombre de UI correspondiente
                for (Map.Entry<String, String> entry : DIAS_BD.entrySet()) {
                    if (entry.getValue().equalsIgnoreCase(dia_bd)) {
                        String dia_ui = entry.getKey();
                        JCheckBox cb = checkboxes.get(dia_ui);
                        if (cb != null) cb.setSelected(true);

                        // Obtener horario guardado del campo del día
                        String horario = obtener_horario_campo(clase, entry.getValue());
                        HoraFila fila = new HoraFila(dia_ui);
                        if (horario != null && horario.contains("-")) {
                            String[] partes = horario.split("-", 2);
                            fila.combo_inicio.setSelectedItem(partes[0].trim());
                            fila.combo_fin.setSelectedItem(partes[1].trim());
                        }
                        filas.put(dia_ui, fila);
                        break;
                    }
                }
            }
        }

        cargando = false;
        reconstruir_panel();
    }

    private String obtener_horario_campo(Clase clase, String dia_bd) {
        switch (dia_bd) {
            case "Lunes":     return clase.getLunes();
            case "Martes":    return clase.getMartes();
            case "Miercoles": return clase.getMiercoles();
            case "Jueves":    return clase.getJueves();
            case "Viernes":   return clase.getViernes();
            case "Sabado":    return clase.getSabado();
            case "Domingo":   return clase.getDomingo();
            default:          return "";
        }
    }

    private void resetear_form() {
        field_costo.setText("");
        for (JCheckBox cb : checkboxes.values()) cb.setSelected(false);
        filas.clear();
        reconstruir_panel();
    }

    private void actualizar_panel(String dia, boolean seleccionado) {
        if (seleccionado && !filas.containsKey(dia)) {
            filas.put(dia, new HoraFila(dia));
        } else if (!seleccionado) {
            filas.remove(dia);
        }
        reconstruir_panel();
    }

    private void reconstruir_panel() {
        horarios_panel.removeAll();
        if (filas.isEmpty()) {
            JLabel hint = new JLabel("  Selecciona los días para configurar sus horarios");
            hint.setFont(UITheme.FONT_SMALL);
            hint.setForeground(UITheme.TEXT_HINT);
            horarios_panel.add(hint);
        } else {
            JPanel header = new JPanel(new GridLayout(1, 3, 8, 0));
            header.setBackground(UITheme.BG_ELEVATED);
            header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
            for (String h : new String[]{"Día","Inicio","Fin"}) {
                JLabel lbl = new JLabel(h);
                lbl.setFont(UITheme.FONT_SMALL);
                lbl.setForeground(UITheme.TEXT_HINT);
                header.add(lbl);
            }
            horarios_panel.add(header);
            horarios_panel.add(Box.createVerticalStrut(4));
            for (String dia : DIAS_NOMBRES) {
                if (filas.containsKey(dia)) {
                    horarios_panel.add(filas.get(dia).panel);
                    horarios_panel.add(Box.createVerticalStrut(4));
                }
            }
        }
        horarios_panel.revalidate();
        horarios_panel.repaint();
    }

    private void guardar() {
        String nombre = (String) combo_clase.getSelectedItem();
        if (nombre == null || nombre.startsWith("—")) {
            mostrar_error("Selecciona una clase.");
            return;
        }

        int costo;
        try {
            costo = Integer.parseInt(field_costo.getText().trim());
            if (costo < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            mostrar_error("El costo debe ser un número entero positivo.");
            return;
        }

        if (filas.isEmpty()) {
            mostrar_error("Selecciona al menos un día.");
            return;
        }

        StringBuilder dias_sb = new StringBuilder();
        Map<String, String> horarios = new LinkedHashMap<>();
        for (String dia : DIAS_NOMBRES) {
            if (filas.containsKey(dia)) {
                HoraFila f = filas.get(dia);
                String ini = f.combo_inicio.getSelectedItem().toString();
                String fin = f.combo_fin.getSelectedItem().toString();
                if (ini.compareTo(fin) >= 0) {
                    mostrar_error("La hora de fin debe ser posterior al inicio (" + dia + ").");
                    return;
                }
                String dia_bd = DIAS_BD.get(dia);
                if (dias_sb.length() > 0) dias_sb.append(",");
                dias_sb.append(dia_bd);
                horarios.put(dia_bd, ini + "-" + fin);
            }
        }

        view_model.modificarClase(
            nombre, costo, dias_sb.toString(),
            horarios.getOrDefault("Lunes", ""),
            horarios.getOrDefault("Martes", ""),
            horarios.getOrDefault("Miercoles", ""),
            horarios.getOrDefault("Jueves", ""),
            horarios.getOrDefault("Viernes", ""),
            horarios.getOrDefault("Sabado", ""),
            horarios.getOrDefault("Domingo", ""),
            new VerClasViewModel.Callback() {
                @Override
                public void onSuccess(String mensaje) {
                    lbl_feedback.setForeground(UITheme.SUCCESS);
                    lbl_feedback.setText("✓  " + mensaje);
                    resetear_form();
                    cargar_clases_combo();
                    Timer t = new Timer(3000, e -> lbl_feedback.setText(" "));
                    t.setRepeats(false);
                    t.start();
                }

                @Override
                public void onError(String msg) {
                    mostrar_error(msg);
                }
            }
        );
    }

    private void mostrar_error(String msg) {
        lbl_feedback.setForeground(UITheme.ERROR);
        lbl_feedback.setText("⚠  " + msg);
    }

    // ── Fila de horario ───────────────────────────────────────────────────────
    private class HoraFila {
        final JPanel panel;
        final JComboBox<String> combo_inicio;
        final JComboBox<String> combo_fin;

        HoraFila(String dia) {
            panel = new JPanel(new GridLayout(1, 3, 8, 0));
            panel.setBackground(UITheme.BG_ELEVATED);
            panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
            panel.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lbl = new JLabel(dia);
            lbl.setFont(UITheme.FONT_BODY);
            lbl.setForeground(UITheme.ACCENT);

            combo_inicio = new JComboBox<>(HORAS);
            combo_inicio.setSelectedItem("10:00");
            combo_inicio.setFont(UITheme.FONT_BODY);

            combo_fin = new JComboBox<>(HORAS);
            combo_fin.setSelectedItem("11:00");
            combo_fin.setFont(UITheme.FONT_BODY);

            panel.add(lbl);
            panel.add(combo_inicio);
            panel.add(combo_fin);
        }
    }
}
