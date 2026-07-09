package view.clases;

import view.components.StyledButton;
import view.components.UITheme;
import viewmodel.clases.ElimClasViewModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Formulario para eliminar una clase del sistema.
 * Dark theme con combo estilizado y confirmación rediseñada.
 */
public class ElimClas extends JInternalFrame {

    private final ElimClasViewModel view_model = new ElimClasViewModel();

    private JComboBox<String> combo_clases;
    private JLabel lbl_feedback;

    public ElimClas() {
        super("Eliminar Clase", true, true, false, true);
        setClosable(true);
        setIconifiable(true);
        construir_ui();
        cargar_clases();
        setSize(420, 220);
    }

    private void construir_ui() {
        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBackground(UITheme.BG_SURFACE);
        contenido.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel lbl_titulo = new JLabel("Eliminar Clase");
        lbl_titulo.setFont(UITheme.FONT_TITLE);
        lbl_titulo.setForeground(UITheme.ACCENT);
        lbl_titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(lbl_titulo);
        contenido.add(Box.createVerticalStrut(20));

        JLabel lbl_clase = new JLabel("Selecciona la clase a eliminar:");
        lbl_clase.setFont(UITheme.FONT_LABEL);
        lbl_clase.setForeground(UITheme.TEXT_SECONDARY);
        lbl_clase.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(lbl_clase);
        contenido.add(Box.createVerticalStrut(6));

        combo_clases = new JComboBox<>();
        combo_clases.setFont(UITheme.FONT_BODY);
        combo_clases.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        combo_clases.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(combo_clases);
        contenido.add(Box.createVerticalStrut(16));

        lbl_feedback = new JLabel(" ");
        lbl_feedback.setFont(UITheme.FONT_SMALL);
        lbl_feedback.setForeground(UITheme.TEXT_SECONDARY);
        lbl_feedback.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(lbl_feedback);
        contenido.add(Box.createVerticalStrut(8));

        StyledButton btn_eliminar = new StyledButton("Eliminar");
        btn_eliminar.setBackground(new Color(0xEF, 0x44, 0x44));
        btn_eliminar.setForeground(Color.WHITE);
        btn_eliminar.setAlignmentX(Component.RIGHT_ALIGNMENT);
        btn_eliminar.setPreferredSize(new Dimension(130, 36));
        btn_eliminar.setMaximumSize(new Dimension(130, 36));
        btn_eliminar.addActionListener(e -> confirmar_eliminar());

        JPanel btn_row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btn_row.setBackground(UITheme.BG_SURFACE);
        btn_row.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn_row.add(btn_eliminar);
        contenido.add(btn_row);

        setContentPane(contenido);
    }

    private void cargar_clases() {
        combo_clases.removeAllItems();
        combo_clases.addItem("— Selecciona una clase —");
        List<String> nombres = view_model.obtenerNombresClases();
        for (String n : nombres) combo_clases.addItem(n);
    }

    private void confirmar_eliminar() {
        String nombre = (String) combo_clases.getSelectedItem();
        if (nombre == null || nombre.startsWith("—")) {
            lbl_feedback.setForeground(UITheme.ERROR);
            lbl_feedback.setText("⚠  Selecciona una clase antes de eliminar.");
            return;
        }

        Object[] opciones = {"Eliminar", "Cancelar"};
        int resp = JOptionPane.showOptionDialog(
            this,
            "¿Deseas eliminar la clase:\n\"" + nombre + "\"?\nEsta acción no se puede deshacer.",
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE,
            null, opciones, "Cancelar"
        );

        if (resp == JOptionPane.YES_OPTION) {
            view_model.eliminarClase(nombre, new ElimClasViewModel.Callback() {
                @Override
                public void onSuccess(String mensaje) {
                    lbl_feedback.setForeground(UITheme.SUCCESS);
                    lbl_feedback.setText("✓  " + mensaje);
                    cargar_clases();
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
