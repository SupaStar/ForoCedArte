package view.frames;

import com.formdev.flatlaf.FlatDarkLaf;
import view.alumnos.BuscarAlu;
import view.alumnos.NuevoAlu;
import view.alumnos.VerAlu;
import view.clases.ElimClas;
import view.clases.NuevaClase;
import view.clases.VerClas;
import view.components.ModuleCard;
import view.components.UITheme;
import view.horario.VerHora;
import view.pagos.BusFich;
import view.profesores.Busqueda;
import view.profesores.NuevoProf;
import view.profesores.VerProfe;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

/**
 * Ventana principal del sistema Foro Cultural CedArte.
 * Rediseñada con FlatLaf Dark + dashboard de cards modulares.
 */
public class Inicio extends JFrame {

    public static JDesktopPane jDesktopPane1;
    private static Inicio instancia;
    private JPanel dashboard;

    public Inicio() {
        instancia = this;
        configurar_ventana();
        construir_ui();
    }

    private void configurar_ventana() {
        setTitle("Foro Cultural CedArte");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        setSize(1300, 800);
        setLocationRelativeTo(null);

        URL url = getClass().getResource("/Imagenes/logo.png");
        if (url != null) {
            setIconImage(new ImageIcon(url).getImage());
        }
    }

    private void construir_ui() {
        // Panel raíz con fondo oscuro
        JPanel root_panel = new JPanel(new BorderLayout());
        root_panel.setBackground(UITheme.BG_PRIMARY);
        setContentPane(root_panel);

        // ── Encabezado ────────────────────────────────────────────────────────
        JPanel header = construir_header();
        root_panel.add(header, BorderLayout.NORTH);

        // ── Desktop pane (para InternalFrames) + Dashboard overlay ───────────
        jDesktopPane1 = new JDesktopPane() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(UITheme.BG_PRIMARY);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        jDesktopPane1.setBackground(UITheme.BG_PRIMARY);

        // Dashboard de cards (panel flotante sobre el desktop)
        dashboard = construir_dashboard();

        // Usar un LayeredPane para superponer el dashboard sobre el desktop
        JLayeredPane layered = new JLayeredPane();
        layered.setLayout(new OverlayLayout(layered));
        layered.add(jDesktopPane1, JLayeredPane.DEFAULT_LAYER);
        layered.add(dashboard, JLayeredPane.PALETTE_LAYER);

        root_panel.add(layered, BorderLayout.CENTER);
    }

    // ── Header con logo + título + botón salir ────────────────────────────────
    private JPanel construir_header() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.BG_SURFACE);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, UITheme.ACCENT));
        header.setPreferredSize(new Dimension(0, 60));

        // Logo + Título
        JPanel logo_panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        logo_panel.setBackground(UITheme.BG_SURFACE);
        logo_panel.setAlignmentY(Component.CENTER_ALIGNMENT);

        URL logo_url = getClass().getResource("/Imagenes/logo.png");
        if (logo_url != null) {
            ImageIcon logo_icon = new ImageIcon(logo_url);
            Image logo_img = logo_icon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            JLabel logo_lbl = new JLabel(new ImageIcon(logo_img));
            logo_lbl.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
            logo_panel.add(logo_lbl);
        }

        JLabel title_lbl = new JLabel("Foro Cultural CedArte");
        title_lbl.setFont(UITheme.FONT_TITLE);
        title_lbl.setForeground(UITheme.ACCENT);
        logo_panel.add(title_lbl);

        header.add(logo_panel, BorderLayout.WEST);

        // Botón salir
        JPanel right_panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 12));
        right_panel.setBackground(UITheme.BG_SURFACE);
        JButton btn_salir = new JButton("Salir");
        btn_salir.setFont(UITheme.FONT_BTN);
        btn_salir.setForeground(UITheme.TEXT_PRIMARY);
        btn_salir.setBackground(new Color(0x3A, 0x1A, 0x1A));
        btn_salir.setBorderPainted(false);
        btn_salir.setFocusPainted(false);
        btn_salir.setOpaque(true);
        btn_salir.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn_salir.addActionListener(e -> confirmar_salir());
        right_panel.add(btn_salir);
        header.add(right_panel, BorderLayout.EAST);

        return header;
    }

    // ── Dashboard con cards ───────────────────────────────────────────────────
    private JPanel construir_dashboard() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        wrapper.setAlignmentX(Component.CENTER_ALIGNMENT);
        wrapper.setAlignmentY(Component.CENTER_ALIGNMENT);

        JPanel container = new JPanel();
        container.setOpaque(false);
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        // Subtítulo del dashboard
        JLabel subtitle = new JLabel("¿Qué deseas hacer hoy?");
        subtitle.setFont(UITheme.FONT_SUBTITLE);
        subtitle.setForeground(UITheme.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        container.add(subtitle);
        container.add(Box.createVerticalStrut(24));

        // Grid de cards 3 columnas
        JPanel grid = new JPanel(new GridLayout(3, 3, 16, 16));
        grid.setOpaque(false);

        grid.add(new ModuleCard("", "Nueva Clase",    "Crear un nuevo grupo o clase",       this::abrir_nueva_clase));
        grid.add(new ModuleCard("", "Ver / Editar Clase", "Modificar clases existentes",    this::abrir_ver_clase));
        grid.add(new ModuleCard("", "Eliminar Clase", "Dar de baja una clase",              this::abrir_elim_clase));

        grid.add(new ModuleCard("", "Nuevo Profesor", "Registrar un nuevo docente",        this::abrir_nuevo_prof));
        grid.add(new ModuleCard("", "Buscar Profesor", "Ver y editar datos del profesor",   this::abrir_buscar_prof));
        grid.add(new ModuleCard("", "Horario",         "Ver el horario general",            this::abrir_horario));

        grid.add(new ModuleCard("", "Nuevo Alumno",   "Registrar un alumno nuevo",          this::abrir_nuevo_alu));
        grid.add(new ModuleCard("", "Asignar Clases", "Asignar clases a un alumno",         this::abrir_asig_alu));
        grid.add(new ModuleCard("", "Ficha de Pago",  "Imprimir ficha de pago de alumno",   this::abrir_pagos));

        container.add(grid);
        wrapper.add(container);
        return wrapper;
    }

    // ── Métodos de apertura de módulos ────────────────────────────────────────
    private void abrir_frame(JInternalFrame frame) {
        if (!frame.isVisible()) {
            dashboard.setVisible(false);
            jDesktopPane1.add(frame);
            frame.addInternalFrameListener(new javax.swing.event.InternalFrameAdapter() {
                @Override
                public void internalFrameClosed(javax.swing.event.InternalFrameEvent e) {
                    boolean algun_frame_visible = false;
                    for (JInternalFrame f : jDesktopPane1.getAllFrames()) {
                        if (f.isVisible() && f != frame) {
                            algun_frame_visible = true;
                            break;
                        }
                    }
                    if (!algun_frame_visible) {
                        dashboard.setVisible(true);
                        dashboard.revalidate();
                        dashboard.repaint();
                    }
                }
            });
            frame.toFront();
            frame.setVisible(true);
        }
    }

    public static void abrir_frame_externo(JInternalFrame frame) {
        if (instancia != null) {
            instancia.abrir_frame(frame);
        }
    }

    private void abrir_nueva_clase()   { abrir_frame(new NuevaClase()); }
    private void abrir_ver_clase()     { abrir_frame(new VerClas()); }
    private void abrir_elim_clase()    { abrir_frame(new ElimClas()); }
    private void abrir_nuevo_prof()    { abrir_frame(new NuevoProf()); }
    private void abrir_buscar_prof()   { abrir_frame(new Busqueda()); }
    private void abrir_horario()       { abrir_frame(new VerHora()); }
    private void abrir_nuevo_alu()     { abrir_frame(new NuevoAlu()); }
    private void abrir_asig_alu()      { abrir_frame(new BuscarAlu()); }
    private void abrir_pagos()         { abrir_frame(new BusFich()); }

    private void confirmar_salir() {
        Object[] opciones = {"Salir", "Cancelar"};
        int eleccion = JOptionPane.showOptionDialog(
            this, "¿Deseas cerrar el sistema?", "Confirmar salida",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE,
            null, opciones, "Salir"
        );
        if (eleccion == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    /**
     * Punto de entrada principal.
     */
    public static void main(String[] args) {
        // Configurar UIManager antes de instanciar el LookAndFeel
        UIManager.put("Component.arc", 8);
        UIManager.put("Button.arc", 8);
        UIManager.put("TextComponent.arc", 6);
        UIManager.put("defaultFont", UITheme.FONT_BODY);

        FlatDarkLaf.setup();

        // Ajustes de color global de acento (ámbar)
        UIManager.put("Component.focusColor", UITheme.ACCENT);
        UIManager.put("Component.focusedBorderColor", UITheme.ACCENT);
        UIManager.put("Button.focusedBorderColor", UITheme.ACCENT);
        UIManager.put("CheckBox.icon.checkmarkColor", UITheme.ACCENT);
        UIManager.put("ComboBox.selectionBackground", UITheme.ACCENT);

        EventQueue.invokeLater(() -> new Inicio().setVisible(true));
    }
}
