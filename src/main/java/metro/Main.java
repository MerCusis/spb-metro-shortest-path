package metro;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Точка входа приложения. На втором этапе загружает метро из csv
 * и выводит статистику
 */
public final class Main {

    private static final Logger log = LogManager.getLogger(Main.class);

    private Main() {
    }

    /**
     * Запускает приложение
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        log.info("Приложение запущено");
        try {
            MetroGraph graph = new MetroLoader().loadDefault();
            printSummary(graph);
        } catch (MetroDataException e) {
            log.error("Не удалось загрузить данные метро", e);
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
    /** Считает станции на каждой линии, сохраняя порядок линий */
    private static Map<String, Long> countByLine(MetroGraph graph) {
        return graph.getStations().stream()
                .collect(Collectors.groupingBy(
                        Station::line, LinkedHashMap::new, Collectors.counting()));
    }
}
