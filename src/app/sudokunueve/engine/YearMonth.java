package app.sudokunueve.engine;

/** Lo justo de java.time.YearMonth, que no existe antes de Android 8. */
public final class YearMonth {
    private static final String[] NAMES = {"enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto",
            "septiembre", "octubre", "noviembre", "diciembre"};

    /** Meses desde el año 0. */
    private final int n;

    private YearMonth(int n) { this.n = n; }

    public static YearMonth of(int year, int month) { return new YearMonth(year * 12 + month - 1); }
    public static YearMonth from(LocalDate d) { return of(d.getYear(), d.getMonthValue()); }
    public static YearMonth now() { return from(LocalDate.now()); }

    public int getYear() { return Math.floorDiv(n, 12); }
    public int getMonthValue() { return Math.floorMod(n, 12) + 1; }
    public YearMonth plusMonths(int m) { return new YearMonth(n + m); }
    public YearMonth minusMonths(int m) { return new YearMonth(n - m); }
    public LocalDate atDay(int d) { return LocalDate.of(getYear(), getMonthValue(), d); }
    public int lengthOfMonth() { return (int) (plusMonths(1).atDay(1).toEpochDay() - atDay(1).toEpochDay()); }
    public boolean isBefore(YearMonth o) { return n < o.n; }
    public boolean isAfter(YearMonth o) { return n > o.n; }
    public String name() { return Tr.t(NAMES[getMonthValue() - 1]); }

    @Override
    public boolean equals(Object o) { return o instanceof YearMonth && n == ((YearMonth) o).n; }

    @Override
    public int hashCode() { return n; }
}
