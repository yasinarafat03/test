import java.time.LocalDate;

public class Reminder {
    public enum Type { BIRTHDAY, ANNIVERSARY, CUSTOM }

    private Type type;
    private String name;
    private LocalDate date;

    public Reminder(Type type, String name, LocalDate date) {
        this.type = type; this.name = name; this.date = date;
    }

    public Type getType() { return type; }
    public String getName() { return name; }
    public LocalDate getDate() { return date; }

    public void setType(Type type) { this.type = type; }
    public void setName(String name) { this.name = name; }
    public void setDate(LocalDate date) { this.date = date; }

    @Override public String toString() { return type + ": " + name + " — " + date; }
}
