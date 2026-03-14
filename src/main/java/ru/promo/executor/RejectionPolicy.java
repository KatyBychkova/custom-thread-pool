package ru.promo.executor;

/**
 * Политика отказа при перегрузке пула потоков.
 * Если очередь заполнена и все потоки заняты,
 * задача выполняется в текущем потоке.
 */
public class RejectionPolicy {

    /**
     * Метод обработки отклоненной задачи
     */
    public void reject(Runnable task) {

        System.out.println("[Rejected] Task " + task + " was rejected due to overload!");

        // Выполняем задачу в текущем потоке
        task.run();
    }
}