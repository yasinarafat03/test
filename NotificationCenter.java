import java.time.format.DateTimeFormatter;
import java.util.*;

public class NotificationCenter {
    private static final Map<String, List<String>> CACHE = new HashMap<>();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static synchronized void refresh(String user) {
        List<Reminder> rs = ReminderManager.getAll(user);
        List<String> msgs = new ArrayList<>();
        for (Reminder r : rs) {
            String when = r.getDate().format(FMT);
            String type = r.getType().name();   // BIRTHDAY / ANNIVERSARY / CUSTOM
            String name = r.getName();          // custom title from table

            String typePretty =
                    "BIRTHDAY".equals(type) ? "Birthday" :
                    "ANNIVERSARY".equals(type) ? "Anniversary" : "";

            String line = typePretty.isEmpty()
                    ? (name + " • " + when)               // hide CUSTOM prefix
                    : (typePretty + " • " + name + " • " + when);

            msgs.add(line);
        }
        CACHE.put(user, msgs);
    }

    public static synchronized List<String> allMessages(String user) {
        if (!CACHE.containsKey(user)) refresh(user);
        return new ArrayList<>(CACHE.getOrDefault(user, Collections.emptyList()));
    }

    public static synchronized int count(String user) {
        if (!CACHE.containsKey(user)) refresh(user);
        return CACHE.getOrDefault(user, Collections.emptyList()).size();
    }
}
