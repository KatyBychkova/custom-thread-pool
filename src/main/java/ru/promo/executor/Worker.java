package ru.promo.executor;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Рабочий поток пула.
 * Получает задачи из очереди и выполняет их.
 */
public class Worker implements Runnable {

    private final BlockingQueue<Runnable> taskQueue;

    private final long keepAliveTime;

    private final TimeUnit timeUnit;

    private volatile boolean running = true;

    public Worker(BlockingQueue<Runnable> taskQueue,
                  long keepAliveTime,
                  TimeUnit timeUnit) {

        this.taskQueue = taskQueue;
        this.keepAliveTime = keepAliveTime;
        this.timeUnit = timeUnit;
    }

    public void stopWorker() {
        running = false;
    }

    @Override
    public void run() {

        Thread currentThread = Thread.currentThread();

        try {

            while (running) {

                // Ждем задачу
                Runnable task = taskQueue.poll(keepAliveTime, timeUnit);

                if (task == null) {

                    System.out.println("[Worker] "
                            + currentThread.getName()
                            + " idle timeout, stopping.");

                    break;
                }

                System.out.println("[Worker] "
                        + currentThread.getName()
                        + " executes task");

                task.run();
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

        } finally {

            System.out.println("[Worker] "
                    + currentThread.getName()
                    + " terminated.");
        }
    }
}