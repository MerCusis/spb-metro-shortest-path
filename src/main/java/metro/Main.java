package metro;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
/**
 * Точка входа приложения. Загружает метро из csv, выводит статистику
 * и демонстрационный маршрут
 *
 */
public final class Main {

    private static final Logger log = LogManager.getLogger(Main.class);
    private static final String DEMO_FROM = "Девяткино";
    private static final String DEMO_TO = "Купчино";
    private Main() {
    }

    /**
     * Запускает приложение.
     * @param args аргументы командной строки (не используются)
     */
    public static void main(String[] args) {
        log.info("Приложение запущено");
        try {
            MetroGraph graph = new MetroLoader().loadDefault();
            printSummary(graph);
            printRoute(graph, DEMO_FROM, DEMO_TO);
        } catch (MetroDataException e) {
            log.error("Ошибка работы приложения", e);
        }
        log.info("Приложение завершено");
    }
    /** Печатает общую статистику */
    private static void printSummary(MetroGraph graph) {
        System.out.println("Станций: " + graph.size());
        System.out.println("Перегонов и пересадок: " + graph.edgeCount());
        countByLine(graph).forEach(
                (line, count) -> System.out.println("  " + line + ": " + count));
    }
    /** Считает станции на каждой линии */
    private static Map<String, Long> countByLine(MetroGraph graph) {
        return graph.getStations().stream()
                .collect(Collectors.groupingBy(
                        Station::line, LinkedHashMap::new, Collectors.counting()));
    }
    /** Находит и печатает маршрут между станциями с указанными названиями */
    private static void printRoute(MetroGraph graph, String fromName, String toName) {
        Station from = findStation(graph, fromName);
        Station to = findStation(graph, toName);
        Route route = new DijkstraPathFinder().findShortestPath(graph, from, to);
        System.out.println("Маршрут: " + fromName + " -> " + toName);
        System.out.println(route.describe());
    }
    /** Ищет станцию по названию или сообщает об ошибке в данных */
    private static Station findStation(MetroGraph graph, String name) {
        return graph.findByName(name).orElseThrow(
                () -> new MetroDataException("Станция не найдена: " + name));
    }
}