package metro;

import javafx.application.Application;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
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
     *
     * @param args аргументы командной строки; {@code --console} включает консольный режим
     */
    public static void main(String[] args) {
        log.info("Приложение запущено");
        if (Arrays.asList(args).contains(CONSOLE_FLAG)) {
            runConsole(args);
        } else {
            Application.launch(MetroApp.class, args);
        }
        log.info("Приложение завершено");
    }

    /**
     * Консольный режим: статистика и маршрут (по аргументам или демонстрационный).
     */
    private static void runConsole(String[] args) {
        try {
            MetroGraph graph = new MetroLoader().loadDefault();
            printSummary(graph);
            String[] names = routeNames(args);
            printRoute(graph, names[0], names[1]);
        } catch (MetroDataException | IllegalArgumentException e) {
            log.error("Ошибка работы приложения: {}", e.getMessage());
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    /**
     * Берёт названия станций из аргументов после флага или возвращает демонстрационные.
     */
    private static String[] routeNames(String[] args) {
        List<String> rest = Arrays.stream(args)
                .filter(arg -> !CONSOLE_FLAG.equals(arg))
                .collect(Collectors.toList());
        if (rest.isEmpty()) {
            return new String[]{DEMO_FROM, DEMO_TO};
        }
        if (rest.size() != 2) {
            throw new IllegalArgumentException(
                    "Укажите две станции: --console \"Откуда\" \"Куда\"");
        }
        return new String[]{rest.get(0), rest.get(1)};
    }

    /**
     * Печатает общую статистику графа
     */
    private static void printSummary(MetroGraph graph) {
        System.out.println("Станций: " + graph.size());
        System.out.println("Перегонов и пересадок: " + graph.edgeCount());
        countByLine(graph).forEach(
                (line, count) -> System.out.println("  " + line + ": " + count));
    }

    /**
     * Считает станции на каждой линии
     */
    private static Map<String, Long> countByLine(MetroGraph graph) {
        return graph.getStations().stream()
                .collect(Collectors.groupingBy(
                        Station::line, LinkedHashMap::new, Collectors.counting()));
    }

    /**
     * Находит и печатает маршрут между станциями с указанными названиями.
     */
    private static void printRoute(MetroGraph graph, String fromName, String toName) {
        Station from = findStation(graph, fromName);
        Station to = findStation(graph, toName);
        Route route = new RouteSearchService(graph).search(from, to);
        System.out.println("Маршрут: " + from + " -> " + to);
        System.out.println(route.describe());
    }

    /**
     * Ищет станцию по названию
     */
    private static Station findStation(MetroGraph graph, String name) {
        return graph.findByName(name).orElseThrow(
                () -> new MetroDataException("Станция не найдена: " + name));
    }
}