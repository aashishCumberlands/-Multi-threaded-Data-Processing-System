import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;
import java.util.logging.FileHandler;
import java.util.logging.SimpleFormatter;
import java.io.IOException;

public class DataProcessingSystem {
    private static final int NUM_WORKERS = 4;
    private static final int NUM_TASKS = 12;
    private static final Logger logger = Logger.getLogger(DataProcessingSystem.class.getName());

    public static void main(String[] args) {
        setupLogging();

        System.out.println("========================================");
        System.out.println("   DATA PROCESSING SYSTEM - JAVA");
        System.out.println("========================================");
        System.out.println("Workers: " + NUM_WORKERS + " | Tasks: " + NUM_TASKS);
        System.out.println("========================================");
        System.out.println();

        logger.info("Data Processing System starting...");

        SharedQueue taskQueue = new SharedQueue();
        SharedResults sharedResults = new SharedResults();

        System.out.println("--- Loading Tasks Into Queue ---");
        for (int i = 1; i <= NUM_TASKS; i++) {
            String taskName = "Task-" + i;
            String taskData = generateTaskData(i);
            taskQueue.addTask(new Task(i, taskName, taskData));
            System.out.println("  Added: " + taskName);
        }
        System.out.println("--- All " + NUM_TASKS + " Tasks Loaded ---");
        System.out.println();

        ExecutorService executor = Executors.newFixedThreadPool(NUM_WORKERS);

        System.out.println("--- Launching Worker Threads ---");
        System.out.println();

        for (int i = 1; i <= NUM_WORKERS; i++) {
            executor.submit(new Worker(i, taskQueue, sharedResults));
        }

        taskQueue.shutdown();

        executor.shutdown();
        try {
            if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                logger.warning("Timeout reached. Forcing shutdown.");
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            logger.severe("Main thread interrupted: " + e.getMessage());
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }

        System.out.println();
        System.out.println("========================================");
        System.out.println("   PROCESSING COMPLETE");
        System.out.println("========================================");
        System.out.println("Total results: " + sharedResults.size() + "/" + NUM_TASKS);
        System.out.println();
        System.out.println("--- Results ---");

        for (String result : sharedResults.getResults()) {
            System.out.println("  > " + result);
        }

        sharedResults.writeToFile("results_output.txt");
        System.out.println();
        System.out.println("Results saved to: results_output.txt");
        System.out.println("Log saved to: data_processing.log");
        System.out.println("========================================");

        logger.info("Data Processing System finished successfully.");
    }

    private static String generateTaskData(int taskIndex) {
        String[] dataTypes = {
            "sensor_reading_alpha", "network_packet_beta", "log_entry_gamma",
            "transaction_delta", "telemetry_epsilon", "metric_zeta",
            "signal_eta", "payload_theta", "record_iota", "stream_kappa",
            "event_lambda", "batch_mu"
        };
        return dataTypes[(taskIndex - 1) % dataTypes.length] + "_" + taskIndex;
    }

    private static void setupLogging() {
        try {
            FileHandler fileHandler = new FileHandler("data_processing.log", false);
            fileHandler.setFormatter(new SimpleFormatter());
            Logger rootLogger = Logger.getLogger("");
            rootLogger.addHandler(fileHandler);
            logger.info("Logging initialized.");
        } catch (IOException e) {
            System.err.println("Failed to set up logging: " + e.getMessage());
        }
    }
}