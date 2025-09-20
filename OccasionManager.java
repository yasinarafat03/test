import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class OccasionManager {
    private static final Map<String, LocalDate> occasions = new HashMap<>();

    static {
        // Example occasions (modify as needed)
        occasions.put("Eid", LocalDate.of(2025, 3, 31));
        occasions.put("Pohela Boishakh", LocalDate.of(2025, 4, 14));
        occasions.put("Christmas", LocalDate.of(2025, 12, 25));
        occasions.put("New Year", LocalDate.of(2026, 1, 1));
    }

    // Returns the first occasion within the next 7 days, or null if none
    public static String checkUpcomingOccasion() {
        LocalDate today = LocalDate.now();
        for (Map.Entry<String, LocalDate> entry : occasions.entrySet()) {
            LocalDate date = entry.getValue();
            if (!date.isBefore(today) && date.isBefore(today.plusDays(7))) {
                return entry.getKey() + " (" + date + ")";
            }
        }
        return null;
    }
}
