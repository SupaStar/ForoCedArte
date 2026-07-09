package view.components;

import java.awt.Color;
import java.awt.Font;

/**
 * Constantes globales de estilo para toda la aplicación ForoCedArte.
 * Paleta: ámbar/naranja (#F59E0B) sobre fondo muy oscuro (#0F0F0F).
 */
public final class UITheme {

    private UITheme() {}

    // ── Fondos ───────────────────────────────────────────────────────────────
    public static final Color BG_PRIMARY     = new Color(0x0F, 0x0F, 0x0F); // Fondo principal
    public static final Color BG_SURFACE     = new Color(0x1A, 0x1A, 0x1A); // Paneles / cards
    public static final Color BG_ELEVATED    = new Color(0x25, 0x25, 0x25); // Elementos elevados
    public static final Color BG_FIELD       = new Color(0x2A, 0x2A, 0x2A); // Campos de texto

    // ── Texto ─────────────────────────────────────────────────────────────────
    public static final Color TEXT_PRIMARY   = new Color(0xE5, 0xE5, 0xE5);
    public static final Color TEXT_SECONDARY = new Color(0x9C, 0x9C, 0x9C);
    public static final Color TEXT_HINT      = new Color(0x6B, 0x6B, 0x6B);

    // ── Acento ámbar ─────────────────────────────────────────────────────────
    public static final Color ACCENT         = new Color(0xF5, 0x9E, 0x0B); // #F59E0B
    public static final Color ACCENT_HOVER   = new Color(0xFF, 0xB8, 0x36); // más claro en hover
    public static final Color ACCENT_PRESSED = new Color(0xD9, 0x7A, 0x06); // más oscuro al presionar

    // ── Estado ────────────────────────────────────────────────────────────────
    public static final Color SUCCESS        = new Color(0x22, 0xC5, 0x5E);
    public static final Color ERROR          = new Color(0xEF, 0x44, 0x44);
    public static final Color BORDER         = new Color(0x35, 0x35, 0x35);

    // ── Fuentes ───────────────────────────────────────────────────────────────
    public static final Font FONT_TITLE      = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_SUBTITLE   = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY       = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL      = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_LABEL      = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BTN        = new Font("Segoe UI", Font.BOLD, 13);

    // ── Constantes de layout ─────────────────────────────────────────────────
    public static final int PADDING_SM   = 8;
    public static final int PADDING_MD   = 16;
    public static final int PADDING_LG   = 24;
    public static final int CORNER_RADIUS = 8;
}
