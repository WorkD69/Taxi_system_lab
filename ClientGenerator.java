import java.util.Random;
import java.util.concurrent.BlockingQueue;


// Генератор клиентов — отдельный поток
// Создаёт случайные заказы в диапазоне [-10, 10]

public class ClientGenerator implements Runnable {
    private final BlockingQueue<Request> requestQueue;
    private final Random rand = new Random();
    private volatile boolean running = true;


    // requestQueue - очередь заказов
    public ClientGenerator(BlockingQueue<Request> requestQueue) {
        this.requestQueue = requestQueue;
    }

    public void stop() {
        this.running = false;
    }

    private void log(String message) {
        long elapsed = System.currentTimeMillis() - TaxiSystem.START_TIME;
        System.out.printf("[T+%04dms] %s: %s%n", elapsed,
                Thread.currentThread().getName(), message);
    }

    @Override
    public void run() {
        Thread.currentThread().setName("ClientGen");
        log("запущен");

        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                double fromX = rand.nextDouble() * 20 - 10;
                double fromY = rand.nextDouble() * 20 - 10;
                double toX = rand.nextDouble() * 20 - 10;
                double toY = rand.nextDouble() * 20 - 10;

                Request req = new Request(fromX, fromY, toX, toY);
                requestQueue.put(req); // блокирующая вставка
                log("создал заказ " + req.id());

                Thread.sleep(1000 + rand.nextInt(1000)); // 1 – 2 сек
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        log("остановлен");
    }
}