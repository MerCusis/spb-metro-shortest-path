package metro;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Маршрут между станциями
 *
 * @param stations     станции маршрута от начальной до конечной
 * @param totalSeconds общее время в пути в секундах
 */
public record Route(List<Station> stations, int totalSeconds) {
    /**
     * Проверяет данные и делает список станций неизмен
     *
     * @throws IllegalArgumentException если список пуст или время отрицательное
     */
    public Route {
        if (stations == null || stations.isEmpty()) {
            throw new IllegalArgumentException("Маршрут должен содержать хотя бы одну станцию");
        }
        if (totalSeconds < 0) {
            throw new IllegalArgumentException("Время маршрута не может быть отрицательным: " + totalSeconds);
        }
        stations = List.copyOf(stations);
    }

    /**
     * Считает количество пересадок, то есть смен линии вдоль маршрута.
     *
     * @return число пересадок
     */
    public int transferCount() {
        return (int) IntStream.range(1, stations.size())
                .filter(this::isLineChange)
                .count();
    }

    /**
     * Формирует описание маршрута для вывода пользователю
     *
     * @return цепочка станций, время и число пересадок
     */
    public String describe() {
        String path = stations.stream()
                .map(Station::name)
                .collect(Collectors.joining(" -> "));
        return path + System.lineSeparator()
                + "Время: " + totalSeconds / 60 + " мин " + totalSeconds % 60 + " с, "
                + "пересадок: " + transferCount();
    }

    /**
     * Проверяет, что станция с этим индексом находится на другой линии, чем предыдущая.
     */
    private boolean isLineChange(int index) {
        return !stations.get(index).line().equals(stations.get(index - 1).line());
    }
}
