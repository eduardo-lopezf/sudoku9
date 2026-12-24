package app.sudokunueve.engine;

import java.util.Calendar;
import java.util.Locale;

/** Lo justo de java.time.LocalDate, que no existe antes de Android 8. */
public final class LocalDate {
    private final int year, month, day;

    private LocalDate(int year, int month, int day) {
        this.year = year;
        this.month = month;
        this.day = day;
    }

    public static LocalDate of(int year, int month, int day) { return new LocalDate(year, month, day); }

    public static LocalDate now() {
        Calendar c = Calendar.getInstance();
        return of(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
    }

    /** Fecha en formato aaaa-mm-dd. */
    public static LocalDate parse(String s) {
        String[] p = s.split("-");
        return of(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]));
    }

    public int getYear() { return year; }
    public int getMonthValue() { return month; }
    public int getDayOfMonth() { return day; }

    /** Días desde el 1 de enero de 1970: de él sale el sudoku de cada reto. */
    public long toEpochDay() {
        long y = month <= 2 ? year - 1 : year, era = Math.floorDiv(y, 400L), yoe = y - era * 400;
        long doy = (153L * (month + (month > 2 ? -3 : 9)) + 2) / 5 + day - 1;
        return era * 146097 + yoe * 365 + yoe / 4 - yoe / 100 + doy - 719468;
    }

    /** 1 lunes ... 7 domingo. */
    public int getDayOfWeek() { return (int) Math.floorMod(toEpochDay() + 3, 7L) + 1; }

    public boolean isAfter(LocalDate d) { return toEpochDay() > d.toEpochDay(); }

    @Override
    public boolean equals(Object o) { return o instanceof LocalDate && toEpochDay() == ((LocalDate) o).toEpochDay(); }

    @Override
    public int hashCode() { return (int) toEpochDay(); }

    @Override
    public String toString() { return String.format(Locale.ROOT, "%04d-%02d-%02d", year, month, day); }
}
