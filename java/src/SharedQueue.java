import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SharedQueue {
    private final Queue<Task> queue;
    private final ReentrantLock lock;
    private final Condition notEmpty;
    private volatile boolean isShutdown;
    private static final Logger logger = Logger.getLogger(SharedQueue.class.getName());

    public SharedQueue() {
        this.queue = new LinkedList<>();
        this.lock = new ReentrantLock();
        this.notEmpty = lock.newCondition();
        this.isShutdown = false;
    }

    public void addTask(Task task) {
        lock.lock();
        try {
            queue.add(task);
            if (logger.isLoggable(Level.INFO)) {
                logger.info("Task added to queue: " + task.getName());
            }
            notEmpty.signalAll();
        } finally {
            lock.unlock();
        }
    }

    public Task getTask() {
        lock.lock();
        try {
            while (queue.isEmpty() && !isShutdown) {
                try {
                    notEmpty.await();
                } catch (InterruptedException e) {
                    logger.warning("Thread interrupted while waiting for task.");
                    Thread.currentThread().interrupt();
                    return null;
                }
            }
            if (queue.isEmpty()) {
                return null;
            }
            Task task = queue.poll();
            if (logger.isLoggable(Level.INFO)) {
                logger.info("Task retrieved from queue: " + task.getName());
            }
            return task;
        } finally {
            lock.unlock();
        }
    }

    public void shutdown() {
        lock.lock();
        try {
            isShutdown = true;
            notEmpty.signalAll();
            logger.info("SharedQueue has been shut down.");
        } finally {
            lock.unlock();
        }
    }

    public int size() {
        lock.lock();
        try {
            return queue.size();
        } finally {
            lock.unlock();
        }
    }

    public boolean isShutdown() {
        return isShutdown;
    }
}