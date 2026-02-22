import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SharedResults {
    private final List<String> results;
    private static final Logger logger = Logger.getLogger(SharedResults.class.getName());

    public SharedResults() {
        this.results = Collections.synchronizedList(new ArrayList<>());
    }

    public void addResult(String result) {
        results.add(result);
        if (logger.isLoggable(Level.INFO)) {
            logger.info("Result stored: " + result);
        }
    }

    public List<String> getResults() {
        return Collections.unmodifiableList(new ArrayList<>(results));
    }

    public void writeToFile(String filename) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            writer.write("========================================");
            writer.newLine();
            writer.write("   DATA PROCESSING SYSTEM - RESULTS");
            writer.newLine();
            writer.write("========================================");
            writer.newLine();
            writer.newLine();

            synchronized (results) {
                for (int i = 0; i < results.size(); i++) {
                    writer.write((i + 1) + ". " + results.get(i));
                    writer.newLine();
                }
            }

            writer.newLine();
            writer.write("========================================");
            writer.newLine();
            writer.write("Total results processed: " + results.size());
            writer.newLine();
            writer.write("========================================");

            logger.info("Results successfully written to file: " + filename);
        } catch (IOException e) {
            logger.severe("Error writing results to file: " + e.getMessage());
        }
    }

    public int size() {
        return results.size();
    }
}