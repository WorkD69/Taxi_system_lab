// Запрос пассажира на поездку.
// Идёт расчёт Манхэттенского расстояния

public final class Request {
    private final int id;
    private final double fromX, fromY;
    private final double toX, toY;
    private final long timestamp;

    private static volatile int nextId = 1;

    // Создаёт новый запрос с уникальным ID и текущим timestamp
    // fromX координата X отправления
    // fromY координата Y отправления
    // toX координата X назначения
    // toY координата Y назначения

    public Request(double fromX, double fromY, double toX, double toY) {
        this.id = nextId++;
        this.fromX = fromX;
        this.fromY = fromY;
        this.toX = toX;
        this.toY = toY;
        this.timestamp = System.currentTimeMillis();
    }

    // Геттеры
    public int id() { return id; }
    public double fromX() { return fromX; }
    public double fromY() { return fromY; }
    public double toX() { return toX; }
    public double toY() { return toY; }


    // Возвращает Манхэттенское расстояние до точки (x, y)
    public double distanceTo(double x, double y) {
        return Math.abs(x - fromX) + Math.abs(y - fromY);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Request that = (Request) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return String.format("Request#%d[%.1f;%.1f >> %.1f;%.1f]", id,
                fromX, fromY, toX, toY);
    }
}