import java.io.IOException;
import java.util.concurrent.*;


    // Главный класс системы такси
    // Запускает такси, диспетчера, генератор клиентов

public class TaxiSystem {
    // Время старта системы — для единого timestamp в логах
    public static final long START_TIME = System.currentTimeMillis();

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Система управления беспилотными такси");
        System.out.println("Нажмите Enter для остановки\n");

        final int TAXI_COUNT = 3;
        final int QUEUE_CAPACITY = 10;

        BlockingQueue<Request> requestQueue = new ArrayBlockingQueue<>(QUEUE_CAPACITY);
        ConcurrentHashMap<Integer, Taxi> taxis = new ConcurrentHashMap<>();

        // Создаём диспетчера первым
        Dispatcher dispatcher = new Dispatcher(requestQueue, taxis);

        // Создаём такси
        for (int i = 1; i <= TAXI_COUNT; i++) {
            Taxi taxi = new Taxi(i, dispatcher);
            taxis.put(i, taxi);
        }

        ClientGenerator clientGen = new ClientGenerator(requestQueue);
        ExecutorService executor = Executors.newCachedThreadPool();
        executor.submit(dispatcher);
        executor.submit(clientGen);
        for (Taxi t : taxis.values()) {
            executor.submit(t);
        }

        // Ждём команды на остановку
        try {

            System.in.read();
        } catch (IOException ignored) {
            // Игнорируем — остановка по Ctrl + C тоже допустима
        }

        // Завершение работы
        System.out.println("\nОстановка системы.");
        clientGen.stop();
        dispatcher.stop();
        executor.shutdown();
        if (!executor.awaitTermination(2, TimeUnit.SECONDS)) {
            System.out.println("Принудительное завершение.");
            executor.shutdownNow();
        }
        System.out.println("Система остановлена.");
    }
}