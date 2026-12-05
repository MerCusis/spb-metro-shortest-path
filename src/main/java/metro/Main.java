package metro;

import javafx.application.Application;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Точка входа приложения
 * с параметром {@code --console} выводит статистику и маршрут в консоль
 */
public final class Main {

    private static final Logger log = LogManager.getLogger(Main.class);
    private static final String CONSOLE_FLAG = "--console";
    private static final String DEMO_FROM = "Девяткино";
    private static final String DEMO_TO = "Купчино";
    private Main() {
    }

    /**
     * Запускает приложение
     * @param args аргументы командной строки; {@code --console} включает консольный режим
     */
    public static void main(String[] args) {
        log.info("Приложение запущено");
        if (Arrays.asList(args).contains(CONSOLE_FLAG)) {
            runConsole();
        } else {
            Application.launch(MetroApp.class, args);
        }
        log.info("Приложение завершено");
    }
    /** Консольный режим: статистика графа и маршрут */
    private static void runConsole() {
        try {
            MetroGraph graph = new MetroLoader().loadDefault();
            printSummary(graph);
            printRoute(graph, DEMO_FROM, DEMO_TO);
        } catch (MetroDataException e) {
            log.error("Ошибка работы приложения", e);
        }
    }

    /** Печатает общую статистику графа */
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
    /** Находит маршрут между станциями */
    private static void printRoute(MetroGraph graph, String fromName, String toName) {
        Station from = findStation(graph, fromName);
        Station to = findStation(graph, toName);
        Route route = new RouteSearchService(graph).search(from, to);
        System.out.println("Маршрут: " + fromName + " -> " + toName);
        System.out.println(route.describe());
    }
    /** Ищет станцию по названию */
    private static Station findStation(MetroGraph graph, String name) {
        return graph.findByName(name).orElseThrow(
                () -> new MetroDataException("Станция не найдена: " + name));
    }
}