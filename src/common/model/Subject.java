// common/model/Subject.java
package common.model;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Subject {
    private String name;
    private String form;
    private double price;
    private String dayOfWeek;     // To store just the day, e.g., "Tuesday"
    private String lessonTime;    // To store just the time, e.g., "3:00 - 4:00"
    private String tutor;

    // The constructor now expects the day and time to be passed separately
    public Subject(String name, String form, double price, String day, String time, String tutor) {
        this.name = name;
        this.form = form;
        this.price = price;
        this.dayOfWeek = day;
        this.lessonTime = time;
        this.tutor = tutor;
    }

    public String getName() { return name; }
    public String getForm() { return form; }
    public double getPrice() { return price; }
    public String getTutor() { return tutor; }

    // Corrected getters
    public String getDayOfWeek() { return dayOfWeek; }
    public String getLessonTimeOnly() { return lessonTime; } // Renamed to accurately reflect its content

    // You can keep a getTime() if you need to combine them, but the table uses getLessonTimeOnly()
    public String getTime() {
        return dayOfWeek + " " + lessonTime; // Combines day and time for full string
    }
}