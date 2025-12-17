import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;


// Диспетчер — отдельный поток, распределяющий заказы между такси
// Выбирает ближайшее свободное такси (Манхэттен)

public class Dispatcher implements Runnable {
    private final BlockingQueue<Request> requestQueue;
    private final ConcurrentHashMap<Integer, Taxi> taxis;
    private volatile boolean running = true;


    // Создаёт диспетчера
    // requestQueue - очередь заказов
    // taxis - карта такси по ID

    public Dispatcher(BlockingQueue<Request> requestQueue,
                      ConcurrentHashMap<Integer, Taxi> taxis) {
        this.requestQueue = requestQueue;
        this.taxis = taxis;
    }

    // Останавливает диспетчера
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
        Thread.currentThread().setName("Dispatcher");
        log("запущен");

        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                Request req = requestQueue.take(); // блокирующая
                log("получил заказ " + req);

                Taxi nearest = findNearestFreeTaxi(req);
                if (nearest != null) {
                    nearest.assign(req);
                    log("назначил заказ " + req.id() + " такси #" + nearest.id());
                } else {
                    log("нет свободных такси — возвращаю в очередь");
                    requestQueue.offer(req); // кладём обратно
                    Thread.sleep(500);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        log("остановлен");
    }


    // Ищет ближайшее свободное такси по Манхэттену
    private Taxi findNearestFreeTaxi(Request req) {
        Taxi best = null;
        double minDist = Double.MAX_VALUE;
        for (Taxi taxi : taxis.values()) {
            if (taxi.isFree()) {
                double dist = taxi.distanceTo(req.fromX(), req.fromY());
                if (dist < minDist) {
                    minDist = dist;
                    best = taxi;
                }
            }
        }
        return best;
    }

    // Вызывается такси при освобождении
    public void notifyTaxiFree(Taxi taxi) {
        log("Такси #" + taxi.id() + " освободилось и готово к новому заказу");
    }
}