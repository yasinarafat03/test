import java.time.LocalDate;
import java.util.*;

public class ReminderManager {
    private static final Map<String, List<Reminder>> DATA = new HashMap<>();

    public static synchronized List<Reminder> getAll(String user) {
        return new ArrayList<>(DATA.getOrDefault(user, new ArrayList<>()));
    }

    public static synchronized void replaceAll(String user, List<Reminder> newList) {
        DATA.put(user, new ArrayList<>(newList));
        NotificationCenter.refresh(user);
    }

    public static synchronized void add(String user, Reminder r) {
        List<Reminder> list = DATA.computeIfAbsent(user, k -> new ArrayList<>());
        list.add(r);
        NotificationCenter.refresh(user);
    }

    public static synchronized boolean removeAt(String user, int index) {
        List<Reminder> list = DATA.get(user);
        if (list == null || index < 0 || index >= list.size()) return false;
        list.remove(index);
        NotificationCenter.refresh(user);
        return true;
    }

    // Parses one row into a Reminder
    public static Reminder from(String typeTxt, String name, String dateTxt) {
        if (name == null || name.isBlank() || dateTxt == null || dateTxt.isBlank()) return null;
        Reminder.Type t;
        try { t = Reminder.Type.valueOf(typeTxt.trim().toUpperCase()); }
        catch (Exception e) { t = Reminder.Type.CUSTOM; }
        LocalDate d = LocalDate.parse(dateTxt.trim());
        return new Reminder(t, name.trim(), d); // <- keep your custom NAME as-is
    }
}
