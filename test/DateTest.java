import app.sudokunueve.engine.LocalDate;
import app.sudokunueve.engine.YearMonth;

/** Las fechas propias deben coincidir con java.time: de ellas salen los retos diarios y el progreso guardado. */
public class DateTest {
    static void check(boolean ok, Object o) { if (!ok) throw new AssertionError(o); }

    public static void main(String[] a) {
        int n = 0;
        for (java.time.LocalDate j = java.time.LocalDate.of(1890, 1, 1); j.getYear() < 2210; j = j.plusDays(1), n++) {
            LocalDate d = LocalDate.parse(j.toString());
            YearMonth m = YearMonth.from(d);
            java.time.YearMonth jm = java.time.YearMonth.from(j);
            check(d.toString().equals(j.toString()) && d.toEpochDay() == j.toEpochDay()
                    && d.getDayOfWeek() == j.getDayOfWeek().getValue() && m.lengthOfMonth() == jm.lengthOfMonth()
                    && m.atDay(1).toString().equals(jm.atDay(1).toString())
                    && m.minusMonths(1).atDay(1).toString().equals(jm.minusMonths(1).atDay(1).toString())
                    && m.plusMonths(1).atDay(1).toString().equals(jm.plusMonths(1).atDay(1).toString()), j);
        }
        check(LocalDate.now().toString().equals(java.time.LocalDate.now().toString()), "hoy");
        System.out.println("OK " + n + " fechas");
    }
}
