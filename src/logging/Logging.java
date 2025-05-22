package logging;

public class Logging {
    private static final CSVLogger logger = new CSVLogger(generateLogFilename());

    public static void info(String message) {
        logger.log("INFO", message);
    }

    public static void warning(String message) {
        logger.log("WARNING", message);
    }

    public static void error(String message) {
        logger.log("ERROR", message);
    }

    private static String generateLogFilename() {
        String timestamp = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        return "log_" + timestamp + ".csv";
    }
}
