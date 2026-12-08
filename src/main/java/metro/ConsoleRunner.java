package metro;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.PrintStream;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Консольный режим приложения: печатает статистику метро и кратчайший маршрут
 * между станциями, названия которых переданы аргументами.
 */
final class ConsoleRunner {

    /** Флаг командной строки, включающий консольный режим. */
    static final String FLAG = "--console";

    private static final Logger log = LogManager.getLogger(ConsoleRunner.class);

    private static final String DEMO_FROM = "Девяткино";
    private static final String DEMO_TO = "Купчино";
    private static final int ROUTE_ARGUMENTS = 2;

    private final PrintStream out;

    /**
     * Создаёт консольный режим с указанным потоком вывода.
     *
     * @param out поток, в который печатается результат
     */
    ConsoleRunner(PrintStream out) {
        this.out = out;
    }

    /**
     * Загружает метро, печатает статистику и маршрут. Ошибки данных и неверные
     * аргументы выводятся сообщением, программа не падает.
     *
     * @param args аргументы командной строки: флаг и, при желании, две станции
     */
    void run(String[] args) {
        try {
            MetroGraph graph = new MetroLoader().loadDefault();
            printSummary(graph);
            String[] names = routeNames(args);
            printRoute(graph, names[0], names[1]);
        } catch (MetroDataException | IllegalArgumentException e) {
            log.error("Ошибка работы приложения: {}", e.getMessage());
            out.println("Ошибка: " + e.getMessage());
        }
    }

    /**
     * Берёт названия станций из аргументов после флага или возвращает демонстрационные.
     *
     * @param args аргументы командной строки
     * @return массив из двух названий: отправление и назначение
     * @throws IllegalArgumentException если передано не две станции
     */
    static String[] routeNames(String[] args) {
        List<String> rest = Arrays.stream(args)
                .filter(arg -> !FLAG.equals(arg))
                .collect(Collectors.toList());
        if (rest.isEmpty()) {
            return new String[]{DEMO_FROM, DEMO_TO};
        }
        if (rest.size() != ROUTE_ARGUMENTS) {
            throw new IllegalArgumentException(
                    "Укажите две станции: " + FLAG + " \"Откуда\" \"Куда\"");
        }
        return new String[]{rest.get(0), rest.get(1)};
    }

    /** Печатает общую статистику графа. */
    private void printSummary(MetroGraph graph) {
        out.println("Станций: " + graph.size());
        out.println("Перегонов и пересадок: " + graph.edgeCount());
        countByLine(graph).forEach((line, count) -> out.println("  " + line + ": " + count));
    }

    /** Считает станции на каждой линии, сохраняя порядок линий. */
    private Map<String, Long> countByLine(MetroGraph graph) {
        return graph.getStations().stream()
                .collect(Collectors.groupingBy(
                        Station::line, LinkedHashMap::new, Collectors.counting()));
    }

    /** Находит и печатает маршрут между станциями с указанными названиями. */
    private void printRoute(MetroGraph graph, String fromName, String toName) {
        Station from = findStation(graph, fromName);
        Station to = findStation(graph, toName);
        Route route = new RouteSearchService(graph).search(from, to);
        out.println("Маршрут: " + from + " -> " + to);
        out.println(route.describe());
    }

    /** Ищет станцию по названию или сообщает, что такой станции нет. */
    private Station findStation(MetroGraph graph, String name) {
        return graph.findByName(name).orElseThrow(
                () -> new MetroDataException("Станция не найдена: " + name));
    }
}