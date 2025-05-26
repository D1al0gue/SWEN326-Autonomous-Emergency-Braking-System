package edu.rit.swen326.logging;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LogEntry {
    private final String timestamp;
    private final String level;
    private final String message;

    public LogEntry(String level, String message) {
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
        this.level = level;
        this.message = message;
    }

    public String toCSV() {
        return String.format("\"%s\",\"%s\",\"%s\"", timestamp, level, message.replace("\"", "\"\""));
    }
}
