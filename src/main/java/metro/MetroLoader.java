package metro;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Строит граф метро из csv файлов со станциями и пересадками
 */
public final class MetroLoader {

    private static final Logger log = LogManager.getLogger(MetroLoader.class);

    private static final String STATIONS_FILE = "stations.csv";
    private static final String TRANSFERS_FILE = "transfers.csv";
    private static final String STATIONS_RESOURCE = "/data/" + STATIONS_FILE;
    private static final String TRANSFERS_RESOURCE = "/data/" + TRANSFERS_FILE;
    private static final int COLUMNS = 3;

    /**
     * Загружает граф метро из файлов, встроенных в приложение
     *
     * @return граф метро
     * @throws MetroDataException если файлов нет или содержат ошибки
     */
    public MetroGraph loadDefault() {
        try (Reader stations = openResource(STATIONS_RESOURCE);
             Reader transfers = openResource(TRANSFERS_RESOURCE)) {
            return load(stations, transfers);
        } catch (IOException e) {
            throw new MetroDataException("Не удалось закрыть файлы данных метро", e);
        }
    }

    /**
     * Строит граф метро из источников данных
     *
     * @param stationsReader  данные станций (формат: название;линия;секунды до предыдущей)
     * @param transfersReader данные пересадок (формат: станция;станция;секунды)
     * @return граф метро
     * @throws MetroDataException если есть ошибки в данных
     */
    public MetroGraph load(Reader stationsReader, Reader transfersReader) {
        try {
            return buildGraph(stationsReader, transfersReader);
        } catch (IllegalArgumentException e) {
            throw new MetroDataException("Некорректные данные метро: " + e.getMessage(), e);
        }
    }

    /**
     * Создаёт граф и наполняет его станциями пересадками.
     */
    private MetroGraph buildGraph(Reader stationsReader, Reader transfersReader) {
        MetroGraph graph = new MetroGraph();
        addStations(graph, CsvParser.parse(stationsReader, COLUMNS, STATIONS_FILE));
        addTransfers(graph, CsvParser.parse(transfersReader, COLUMNS, TRANSFERS_FILE));
        log.info("Загружено станций: {}, рёбер: {}", graph.size(), graph.edgeCount());
        return graph;
    }

    /**
     * Открывает файл из ресурсов приложения.
     */
    private Reader openResource(String path) {
        InputStream stream = MetroLoader.class.getResourceAsStream(path);
        if (stream == null) {
            throw new MetroDataException("Файл данных не найден: " + path);
        }
        return new InputStreamReader(stream, StandardCharsets.UTF_8);
    }

    /**
     * Добавляет станции и соединяет соседние станции одной линии.
     */
    private void addStations(MetroGraph graph, List<String[]> rows) {
        Station previous = null;
        for (String[] row : rows) {
            Station current = addStation(graph, row);
            int seconds = parseSeconds(row[2]);
            if (seconds > 0) {
                linkOnSameLine(graph, previous, current, seconds);
            }
            previous = current;
        }
    }

    /**
     * Добавляет одну станцию, запрещая повторы названий.
     */
    private Station addStation(MetroGraph graph, String[] row) {
        if (graph.findByName(row[0]).isPresent()) {
            throw new MetroDataException("Станция указана повторно: " + row[0]);
        }
        return graph.addStation(row[0], row[1]);
    }

    /**
     * Соединяет станцию с предыдущей, проверяя, что они на одной линии.
     */
    private void linkOnSameLine(MetroGraph graph, Station previous, Station current, int seconds) {
        if (previous == null || !previous.line().equals(current.line())) {
            throw new MetroDataException("У станции «" + current.name()
                    + "» указано время до предыдущей, но предыдущей станции на этой линии нет");
        }
        graph.addEdge(previous, current, seconds);
    }

    /**
     * Добавляет все пересадки.
     */
    private void addTransfers(MetroGraph graph, List<String[]> rows) {
        rows.forEach(row -> addTransfer(graph, row));
    }

    /**
     * Добавляет одну пересадку между двумя станциями.
     */
    private void addTransfer(MetroGraph graph, String[] row) {
        Station from = findStation(graph, row[0]);
        Station to = findStation(graph, row[1]);
        graph.addEdge(from, to, parseSeconds(row[2]));
    }

    /**
     * Ищет станцию по названию, сообщает об ошибке в данных.
     */
    private Station findStation(MetroGraph graph, String name) {
        return graph.findByName(name).orElseThrow(
                () -> new MetroDataException("В файле пересадок неизвестная станция: " + name));
    }

    /**
     * Преобразует текст в неотрицательное число секунд.
     */
    private int parseSeconds(String value) {
        try {
            int seconds = Integer.parseInt(value);
            if (seconds < 0) {
                throw new MetroDataException("Время не может быть отрицательным: " + value);
            }
            return seconds;
        } catch (NumberFormatException e) {
            throw new MetroDataException("Время должно быть целым числом: " + value, e);
        }
    }
}
