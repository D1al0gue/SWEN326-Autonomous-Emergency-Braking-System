package edu.rit.swen326.logging;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class CSVLogger {
    private final BufferedWriter writer;

    public CSVLogger(String filePath) {
        try {
            this.writer = new BufferedWriter(new FileWriter(filePath));
        } catch (IOException e) {
            throw new RuntimeException("Failed to open log file: " + e.getMessage());
        }
    }

    public void log(String level, String message) {
        try {
            LogEntry entry = new LogEntry(level, message);
            writer.write(entry.toCSV());
            writer.newLine();
            writer.flush(); // Ensure it's written
        } catch (IOException e) {
            System.err.println("Error writing log to file: " + e.getMessage());
        }
    }

    public void close() {
        try {
            writer.close();
        } catch (IOException e) {
            System.err.println("Error closing log file: " + e.getMessage());
        }
    }
}
