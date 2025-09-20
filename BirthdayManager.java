import java.util.ArrayList;
import java.util.Date;
import java.util.Calendar;
import javax.swing.*;

public class BirthdayManager {
    private ArrayList<Birthday> birthdays;

    public BirthdayManager() {
        birthdays = new ArrayList<>();
    }

    // Add a new birthday
    public void addBirthday(String name, Date birthday) {
        birthdays.add(new Birthday(name, birthday));
    }

    // Check if any birthdays are in the next 3 days
    public void checkForUpcomingBirthdays() {
        Calendar cal = Calendar.getInstance();
        Date currentDate = cal.getTime();

        // Loop through all birthdays and check for upcoming ones
        for (Birthday birthday : birthdays) {
            // Get the birthday of the user
            cal.setTime(birthday.getBirthday());
            // Set the current year to the birthday year
            cal.set(Calendar.YEAR, Calendar.getInstance().get(Calendar.YEAR));
            Date birthdayThisYear = cal.getTime();
            
            // Check if the birthday is within the next 3 days
            if (isBirthdayInNextThreeDays(currentDate, birthdayThisYear)) {
                showBirthdayNotification(birthday);
            }
        }
    }

    // Helper method to check if the birthday is within the next 3 days
    private boolean isBirthdayInNextThreeDays(Date currentDate, Date birthdayDate) {
        long diffInMillis = birthdayDate.getTime() - currentDate.getTime();
        long diffInDays = diffInMillis / (1000 * 60 * 60 * 24); // Convert to days
        return diffInDays <= 3 && diffInDays >= 0;
    }

    // Show a birthday notification to the user
    private void showBirthdayNotification(Birthday birthday) {
        JOptionPane.showMessageDialog(null, "Reminder: " + birthday.getName() + "'s birthday is in 3 days! Buy a gift!");
    }
}
