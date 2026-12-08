import com.adith.reminder.occasion.AnnualDates;
import java.nio.file.*;
import java.time.*;

/** Runs the shared JUnit CSV vectors when Maven dependencies are unavailable. */
public class DateRulesSmoke {
    public static void main(String[] args) throws Exception {
        int passed = 0;
        for (String row : Files.readAllLines(Path.of(args[0])).subList(1, Files.readAllLines(Path.of(args[0])).size())) {
            String[] v = row.split(",");
            try {
                var actual = AnnualDates.next(Integer.parseInt(v[0]), Integer.parseInt(v[1]), LocalDate.parse(v[2]));
                if (!actual.toString().equals(v[3])) throw new AssertionError(row + " -> " + actual);
            } catch (DateTimeException e) { if (!v[3].equals("ERROR")) throw e; }
            passed++;
        }
        if (AnnualDates.years(null, LocalDate.of(2027, 1, 2)) != null) throw new AssertionError("Unknown year");
        if (AnnualDates.years(2002, LocalDate.of(2027, 1, 2)) != 25) throw new AssertionError("Age at next occurrence");
        System.out.println((passed + 2) + " date-rule checks passed against production AnnualDates.java");
    }
}
