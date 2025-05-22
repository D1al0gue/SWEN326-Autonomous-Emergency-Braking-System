package logging;

public class Logging {
    private static final CSVLogger logger = new CSVLogger("log.csv");

    public static void info(String message) {
        logger.log("INFO", message);
    }

    public static void warning(String message) {
        logger.log("WARNING", message);
    }

    public static void error(String message) {
        logger.log("ERROR", message);
    }
}
