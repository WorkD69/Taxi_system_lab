import java.util.concurrent.atomic.AtomicBoolean;


// Беспилотное такси работает в отдельном потоке.
// Поддерживает движение к клиенту и в пункт назначения

public class Taxi implements Runnable {
    private final int id;
    private volatile double x, y;         // текущая позиция
    private final AtomicBoolean isBusy = new AtomicBoolean(false);
    private volatile Request currentRequest = null;
    private final Dispatcher dispatcher;


    // Создаёт такси
    // id - идентификатор такси
    // dispatcher - ссылка на диспетчер

    public Taxi(int id, Dispatcher dispatcher) {
        if (dispatcher == null) {
            throw new IllegalArgumentException("dispatcher не может быть null");
        }
        this.id = id;
        this.x = 0.0;
        this.y = 0.0;
        this.dispatcher = dispatcher;
    }

// Назначает заказ такси
// Должен вызываться только диспетчером
// req - заказ

    public synchronized void assign(Request req) {
        if (isBusy.get()) {
            throw new IllegalStateException("Taxi " + id + " уже занят");
        }
        this.currentRequest = req;
        this.isBusy.set(true);
        notify(); // пробуждает run()
    }

     // Завершает текущую поездку и освобождает такси
    private synchronized void completeRide() {
        log("Завершил поездку " + currentRequest);
        this.currentRequest = null;
        this.isBusy.set(false);
    }

     // Возвращает Манхэттенское расстояние до точки (tx, ty)
    public double distanceTo(double tx, double ty) {
        return Math.abs(x - tx) + Math.abs(y - ty);
    }

     // Симулирует движение к цели с задержкой
    private void move(double tx, double ty, long delayMs) {
        log(String.format("движется к (%.1f; %.1f)", tx, ty));
        try {
            this.x = tx;
            this.y = ty;
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
    }

    // Логирование с именем потока и timestamp
    private void log(String message) {
        long elapsed = System.currentTimeMillis() - TaxiSystem.START_TIME;
        System.out.printf("[T+%04dms] %s: %s%n", elapsed,
                Thread.currentThread().getName(), message);
    }

    @Override
    public void run() {
        Thread.currentThread().setName("Taxi-" + id);
        log("запущено на позиции (" + x + ", " + y + ")");

        while (!Thread.currentThread().isInterrupted()) {
            synchronized (this) {
                try {
                    while (!isBusy.get()) {
                        wait();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }

            if (currentRequest == null) continue;

            // Едем к клиенту (1 сек)
            move(currentRequest.fromX(), currentRequest.fromY(), 1000);

            // Клиент садится
            log("открыл двери для клиента " + currentRequest.id());
            try { Thread.sleep(300); } catch (InterruptedException e) { break; }
            log("закрыл двери, едем");

            // Едем к пункту назначения
            double dist = currentRequest.distanceTo(x, y);
            long travelTime = (long) (500 * dist); // 0,5 сек на 1 единицу
            move(currentRequest.toX(), currentRequest.toY(), travelTime);

            // Клиент выходит
            log("прибыл к пункту назначения");
            try { Thread.sleep(300); } catch (InterruptedException e) { break; }
            log("клиент вышел");

            // Завершаем поездку
            completeRide();
            dispatcher.notifyTaxiFree(this);
        }
        log("остановлен.");
    }

    // Геттеры для диспетчера
    public int id() { return id; }
    public boolean isFree() { return !isBusy.get(); }
}