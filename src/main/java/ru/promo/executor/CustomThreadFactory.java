package ru.promo.executor;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Фабрика создания потоков для пользовательского ThreadPool.
 *
 * Использование ThreadFactory позволяет:
 * - централизованно управлять созданием потоков
 * - задавать имена потокам
 * - добавлять логирование
 */
public class CustomThreadFactory implements ThreadFactory {

    // Счетчик потоков для генерации уникальных имен
    private final AtomicInteger threadCounter = new AtomicInteger(1);

    // Имя пула потоков
    private final String poolName;

    /**
     * Конструктор фабрики потоков.
     *
     * @param poolName имя пула (используется в названии потоков)
     */
    public CustomThreadFactory(String poolName) {
        this.poolName = poolName;
    }

    /**
     * Метод создания нового потока.
     *
     * Этот метод вызывается каждый раз,
     * когда пулу необходимо создать новый поток.
     *
     * @param r задача, которую будет выполнять поток
     * @return новый поток
     */
    @Override
    public Thread newThread(Runnable r) {

        // Формируем уникальное имя потока
        String threadName = poolName + "-worker-" + threadCounter.getAndIncrement();

        // Логируем создание потока
        System.out.println("[ThreadFactory] Creating new thread: " + threadName);

        // Создаем новый поток
        return new Thread(r, threadName);
    }
}