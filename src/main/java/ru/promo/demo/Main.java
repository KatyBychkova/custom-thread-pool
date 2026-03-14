package ru.promo.demo;

import ru.promo.executor.CustomThreadPool;

import java.util.concurrent.TimeUnit;

/**
 * Демонстрация работы пользовательского ThreadPool
 */
public class Main {

    public static void main(String[] args) throws InterruptedException {

        System.out.println("Starting Custom ThreadPool demo...");

        // Создаем пул
        CustomThreadPool pool = new CustomThreadPool(
                2,   // corePoolSize
                4,   // maxPoolSize
                5,   // queueSize
                1,   // minSpareThreads
                5,   // keepAliveTime
                TimeUnit.SECONDS
        );

        // Отправляем задачи
        for (int i = 1; i <= 12; i++) {

            int taskId = i;

            pool.execute(() -> {

                System.out.println("Task " + taskId + " started");

                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                System.out.println("Task " + taskId + " finished");
            });
        }

        // Ждем выполнение
        Thread.sleep(15000);

        System.out.println("Shutting down pool...");

        pool.shutdown();
    }
}