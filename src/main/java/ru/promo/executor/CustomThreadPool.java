package ru.promo.executor;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/**
 * Основная реализация пользовательского ThreadPool.
 * Управляет потоками, очередью задач и политикой отказа.
 */
public class CustomThreadPool implements CustomExecutor {

    // Минимальное количество потоков
    private final int corePoolSize;

    // Максимальное количество потоков
    private final int maxPoolSize;

    // Максимальный размер очереди
    private final int queueSize;

    // Минимальное количество резервных потоков
    private final int minSpareThreads;

    // Время простоя потока перед завершением
    private final long keepAliveTime;

    // Единица времени
    private final TimeUnit timeUnit;

    // Очередь задач
    private final BlockingQueue<Runnable> taskQueue;

    // Список рабочих потоков
    private final List<Thread> workers = new ArrayList<>();

    // Фабрика потоков
    private final CustomThreadFactory threadFactory;

    // Политика отказа
    private final RejectionPolicy rejectionPolicy;

    // Флаг завершения пула
    private volatile boolean isShutdown = false;

    /**
     * Конструктор пула потоков
     */
    public CustomThreadPool(int corePoolSize,
                            int maxPoolSize,
                            int queueSize,
                            int minSpareThreads,
                            long keepAliveTime,
                            TimeUnit timeUnit) {

        this.corePoolSize = corePoolSize;
        this.maxPoolSize = maxPoolSize;
        this.queueSize = queueSize;
        this.minSpareThreads = minSpareThreads;
        this.keepAliveTime = keepAliveTime;
        this.timeUnit = timeUnit;

        this.taskQueue = new ArrayBlockingQueue<>(queueSize);

        this.threadFactory = new CustomThreadFactory("MyPool");
        this.rejectionPolicy = new RejectionPolicy();

        // Создаем базовые потоки
        for (int i = 0; i < corePoolSize; i++) {
            addWorker();
        }
    }

    /**
     * Создание нового рабочего потока
     */
    private synchronized void addWorker() {

        Worker worker = new Worker(taskQueue, keepAliveTime, timeUnit);

        Thread thread = threadFactory.newThread(worker);

        workers.add(thread);

        thread.start();
    }

    /**
     * Отправка задачи на выполнение
     */
    @Override
    public void execute(Runnable command) {

        if (isShutdown) {
            throw new IllegalStateException("ThreadPool already shutdown");
        }

        // Проверяем количество свободных потоков
        long idleWorkers = workers.stream()
                .filter(t -> t.getState() == Thread.State.WAITING)
                .count();

        // Если резервных потоков меньше нужного — создаем новый
        if (idleWorkers < minSpareThreads && workers.size() < maxPoolSize) {

            System.out.println("[Pool] Low spare threads, creating new worker");

            addWorker();
        }

        // Пытаемся добавить задачу в очередь
        boolean offered = taskQueue.offer(command);

        if (offered) {

            System.out.println("[Pool] Task accepted into queue: " + command);

        } else {

            // Если очередь переполнена — создаем поток (если можно)
            if (workers.size() < maxPoolSize) {

                System.out.println("[Pool] Queue full, creating new worker");

                addWorker();

                taskQueue.offer(command);

            } else {

                // Если достигнут максимум потоков — отказ
                rejectionPolicy.reject(command);
            }
        }
    }

    /**
     * Отправка Callable задачи
     */
    @Override
    public <T> Future<T> submit(Callable<T> callable) {

        FutureTask<T> futureTask = new FutureTask<>(callable);

        execute(futureTask);

        return futureTask;
    }

    /**
     * Мягкое завершение работы
     */
    @Override
    public void shutdown() {

        System.out.println("[Pool] Shutdown initiated");

        isShutdown = true;
    }

    /**
     * Немедленное завершение
     */
    @Override
    public void shutdownNow() {

        System.out.println("[Pool] Immediate shutdown");

        isShutdown = true;

        for (Thread worker : workers) {
            worker.interrupt();
        }
    }
}