package edu.rit.swen326.logging;

public class Logging {
    private static final CSVLogger logger = new CSVLogger(generateLogFilename());

    public static void log(LogLevel level, String message) {
        logger.log(level.name(), message);
    }

    public static void info(String message) {
        log(LogLevel.INFO, message);
    }

    public static void warning(String message) {
        log(LogLevel.WARNING, message);
    }

    public static void error(String message) {
        log(LogLevel.ERROR, message);
    }

    private static String generateLogFilename() {
        String timestamp = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        return "log_" + timestamp + ".csv";
    }
}
