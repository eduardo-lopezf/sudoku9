package app.sudokunueve;

/** Colores de cada tema. */
final class Palette {
    static final String[] NAMES = {"Papel", "Bosque", "Arena", "Ciruela", "Noche"};
    /** Grado que desbloquea cada tema: kyū, nidan, yondan y godan. Papel está disponible desde el principio. */
    static final int[] GRADE = {-1, 1, 3, 5, 6};
    /** El primer tema oscuro que se desbloquea. */
    static final int PLUM = 3;

    final int bg, surface, text, muted, accent, onAccent, peer, same, line, error, mark;
    final boolean dark;

    private Palette(boolean dark, int bg, int surface, int text, int muted, int accent, int onAccent,
                    int peer, int same, int line, int error, int mark) {
        this.dark = dark;
        this.bg = bg;
        this.surface = surface;
        this.text = text;
        this.muted = muted;
        this.accent = accent;
        this.onAccent = onAccent;
        this.peer = peer;
        this.same = same;
        this.line = line;
        this.error = error;
        this.mark = mark;
    }

    private static final Palette[] ALL = {
        new Palette(false, 0xFFF3F1EC, 0xFFFFFFFF, 0xFF22252B, 0xFF62666E, 0xFF0F6E6B, 0xFFFFFFFF,
                0xFFE6F1F0, 0xFFA9D6D2, 0xFFC4C6C8, 0xFFC0272D, 0xFFFFD77A),
        new Palette(false, 0xFFE4ECE2, 0xFFFAFDF8, 0xFF1D2A1F, 0xFF55655A, 0xFF2E6B3C, 0xFFFFFFFF,
                0xFFE1EEDF, 0xFFACD3AC, 0xFFBCCABB, 0xFFB3261E, 0xFFFFD77A),
        new Palette(false, 0xFFEFE3CF, 0xFFFFF9EE, 0xFF35291A, 0xFF75634A, 0xFF9A4B16, 0xFFFFFFFF,
                0xFFF6E8D0, 0xFFEBC593, 0xFFD5C3A6, 0xFFB3261E, 0xFFBFE0C0),
        new Palette(true, 0xFF251B2B, 0xFF33263B, 0xFFF3EAF6, 0xFFB9A8C2, 0xFFE0A3E8, 0xFF31133A,
                0xFF43324D, 0xFF73507F, 0xFF5B4866, 0xFFFF8F88, 0xFF8A6A14),
        new Palette(true, 0xFF101418, 0xFF1A2026, 0xFFE6EAEE, 0xFF98A3AD, 0xFF7CC4E8, 0xFF06283A,
                0xFF252F38, 0xFF38617A, 0xFF3D4852, 0xFFFF8A80, 0xFF80610F),
    };

    private static final int[] MARKS = {0xFFB5D0F7, 0xFFC6E8AE, 0xFFFBC9A8, 0xFFE4C4F2},
            DARK_MARKS = {0xFF2C5088, 0xFF3B6430, 0xFF80491F, 0xFF6A3F86};
    static final String[] MARK_NAMES = {"Azul", "Verde", "Naranja", "Violeta"};

    /** Color de una marca, de 1 a 4. */
    int marker(int k) { return (dark ? DARK_MARKS : MARKS)[k - 1]; }

    static boolean dark(int i) { return get(i).dark; }

    static Palette get(int i) { return ALL[i >= 0 && i < ALL.length ? i : 0]; }
}
