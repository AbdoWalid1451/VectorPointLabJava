package models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** One row of the calculation history. */
public record HistoryEntry(String lab, String operation, String inputs, String result, LocalDateTime timestamp) {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    public HistoryEntry(String lab, String operation, String inputs, String result) {
        this(lab, operation, inputs, result, LocalDateTime.now());
    }

    public String timeText() {
        return timestamp.format(TIME);
    }
}
