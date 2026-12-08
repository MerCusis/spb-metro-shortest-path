package metro;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Неориентированный взвешенный граф метрополитена.
 * Граф хранится в виде матрицы смежности, вес ребра — время в пути в секундах.
 */
public class MetroGraph {

    /** Значение в матрице, означающее отсутствие прямого перегона. */
    public static final int NO_EDGE = 0;

    private static final Logger log = LogManager.getLogger(MetroGraph.class);

    private final List<Station> stations = new ArrayList<>();
    private int[][] matrix = new int[0][0];

    /**
     * Добавляет станцию в граф и расширяет матрицу смежности.
     *
     * @param name название станции (не пустое)
     * @param line название линии (не пустое)
     * @return созданная станция
     * @throws IllegalArgumentException если название или линия пустые
     */
    public Station addStation(String name, String line) {
        requireNotBlank(name, "Название станции");
        requireNotBlank(line, "Название линии");
        Station station = new Station(stations.size(), name, line);
        stations.add(station);
        growMatrix();
        log.info("Добавлена станция: {}", station);
        return station;
    }

    /**
     * Соединяет две станции перегоном (в обе стороны).
     *
     * @param a       первая станция
     * @param b       вторая станция
     * @param seconds время в пути в секундах (больше нуля)
     * @throws IllegalArgumentException если станции не принадлежат графу, совпадают
     *                                  или время не положительное
     */
    public void addEdge(Station a, Station b, int seconds) {
        requireOwnStation(a);
        requireOwnStation(b);
        if (a.equals(b)) {
            throw new IllegalArgumentException("Нельзя соединить станцию саму с собой: " + a);
        }
        if (seconds <= 0) {
            throw new IllegalArgumentException("Время в пути должно быть положительным: " + seconds);
        }
        matrix[a.id()][b.id()] = seconds;
        matrix[b.id()][a.id()] = seconds;
        log.debug("Добавлен перегон {} - {}: {} с", a, b, seconds);
    }

    /**
     * Возвращает время перегона между станциями.
     *
     * @param a первая станция
     * @param b вторая станция
     * @return время в секундах или {@link #NO_EDGE}, если прямого перегона нет
     * @throws IllegalArgumentException если станция не принадлежит графу
     */
    public int getWeight(Station a, Station b) {
        requireOwnStation(a);
        requireOwnStation(b);
        return matrix[a.id()][b.id()];
    }

    /**
     * Проверяет, есть ли прямой перегон между станциями.
     *
     * @param a первая станция
     * @param b вторая станция
     * @return {@code true}, если станции соединены напрямую
     */
    public boolean hasEdge(Station a, Station b) {
        return getWeight(a, b) != NO_EDGE;
    }

    /**
     * Ищет станцию по названию без учёта регистра.
     *
     * @param name название станции
     * @return найденная станция или пустой {@link Optional}
     */
    public Optional<Station> findByName(String name) {
        return stations.stream()
                .filter(s -> s.name().equalsIgnoreCase(name))
                .findFirst();
    }

    /**
     * Возвращает все станции указанной линии.
     *
     * @param line название линии
     * @return список станций линии (может быть пустым)
     */
    public List<Station> getStationsByLine(String line) {
        return stations.stream()
                .filter(s -> s.line().equalsIgnoreCase(line))
                .collect(Collectors.toList());
    }

    /**
     * Возвращает количество станций в графе.
     *
     * @return число станций
     */
    public int size() {
        return stations.size();
    }

    /**
     * Возвращает количество рёбер (перегонов и пересадок) в графе.
     * Каждое ребро считается один раз, хотя в матрице оно записано дважды.
     *
     * @return число рёбер
     */
    public long edgeCount() {
        long filledCells = Arrays.stream(matrix)
                .flatMapToInt(Arrays::stream)
                .filter(w -> w != NO_EDGE)
                .count();
        return filledCells / 2;
    }

    /**
     * Возвращает список всех станций, доступный только для чтения.
     *
     * @return неизменяемый список станций
     */
    public List<Station> getStations() {
        return Collections.unmodifiableList(stations);
    }

    /**
     * Возвращает копию матрицы смежности.
     *
     * @return копия матрицы, изменение которой не влияет на граф
     */
    public int[][] getMatrix() {
        return Arrays.stream(matrix)
                .map(int[]::clone)
                .toArray(int[][]::new);
    }

    /**
     * Формирует текстовое представление матрицы смежности.
     *
     * @return матрица в виде многострочного текста
     */
    public String matrixToString() {
        return Arrays.stream(matrix)
                .map(this::rowToString)
                .collect(Collectors.joining(System.lineSeparator()));
    }

    /**
     * Проверяет, что станция принадлежит этому графу.
     *
     * @param station проверяемая станция (может быть {@code null})
     * @return {@code true}, если станция есть в графе
     */
    public boolean contains(Station station) {
        return station != null
                && station.id() >= 0
                && station.id() < stations.size()
                && stations.get(station.id()).equals(station);
    }

    /** Форматирует одну строку матрицы в столбцы фиксированной ширины. */
    private String rowToString(int[] row) {
        return Arrays.stream(row)
                .mapToObj(w -> String.format("%5d", w))
                .collect(Collectors.joining());
    }

    /** Увеличивает матрицу на одну станцию, сохраняя прежние значения. */
    private void growMatrix() {
        int n = stations.size();
        int[][] bigger = new int[n][n];
        for (int i = 0; i < n - 1; i++) {
            System.arraycopy(matrix[i], 0, bigger[i], 0, n - 1);
        }
        matrix = bigger;
    }

    /** Проверяет, что строка не пустая, иначе бросает исключение. */
    private void requireNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " не должно быть пустым");
        }
    }

    /** Проверяет, что станция принадлежит графу, иначе бросает исключение. */
    private void requireOwnStation(Station station) {
        if (!contains(station)) {
            throw new IllegalArgumentException("Станция не принадлежит графу: " + station);
        }
    }
}

