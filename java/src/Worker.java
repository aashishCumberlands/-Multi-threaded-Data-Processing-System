import java.util.logging.Logger;

public class Worker implements Runnable {
    private final int workerId;
    private final SharedQueue taskQueue;
    private final SharedResults sharedResults;
    private static final Logger logger = Logger.getLogger(Worker.class.getName());

    public Worker(int workerId, SharedQueue taskQueue, SharedResults sharedResults) {
        this.workerId = workerId;
        this.taskQueue = taskQueue;
        this.sharedResults = sharedResults;
    }

    @Override
    public void run() {
        logger.info("Worker-" + workerId + " started.");
        System.out.println("[Worker-" + workerId + "] STARTED - Ready to process tasks.");

        while (true) {
            try {
                Task task = taskQueue.getTask();

                if (task == null) {
                    System.out.println("[Worker-" + workerId + "] No more tasks. Shutting down.");
                    break;
                }

                processTask(task);

            } catch (Exception e) {
                logger.severe("Worker-" + workerId + " encountered an error: " + e.getMessage());
                System.err.println("[Worker-" + workerId + "] ERROR: " + e.getMessage());
            }
        }

        System.out.println("[Worker-" + workerId + "] COMPLETED - All tasks finished.");
    }

    private void processTask(Task task) {
        try {
            System.out.println("[Worker-" + workerId + "] Processing: " + task.getName() + " ...");

            long processingTime = (long) (Math.random() * 1500) + 500;
            Thread.sleep(processingTime);

            String result = "Worker-" + workerId + " processed '" + task.getName()
                    + "' | Data: " + task.getData().toUpperCase()
                    + " | Time: " + processingTime + "ms";

            sharedResults.addResult(result);

            System.out.println("[Worker-" + workerId + "] Completed: " + task.getName()
                    + " (" + processingTime + "ms)");

        } catch (InterruptedException e) {
            logger.warning("Worker-" + workerId + " was interrupted during processing.");
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            logger.severe("Worker-" + workerId + " error: " + e.getMessage());
            System.err.println("[Worker-" + workerId + "] Failed: " + e.getMessage());
        }
    }
}