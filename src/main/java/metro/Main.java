package metro;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Точка входа приложения. На первом этапе выводит демонстрационную матрицу смежности.
 */
public final class Main {

    private static final Logger log = LogManager.getLogger(Main.class);

    private Main() {
    }

    /**
     * Запускает приложение.
     *
     * @param args аргументы командной строки (не используются)
     */
    public static void main(String[] args) {
        log.info("Приложение запущено");
        try {
            MetroGraph graph = buildDemoGraph();
            printGraph(graph);
        } catch (IllegalArgumentException e) {
            log.error("Не удалось построить граф метро", e);
        }
        log.info("Приложение завершено");
    }

    private static MetroGraph buildDemoGraph() {
        MetroGraph graph = new MetroGraph();
        Station a = graph.addStation("Девяткино", "Красная");
        Station b = graph.addStation("Гражданский проспект", "Красная");
        Station c = graph.addStation("Академическая", "Красная");
        graph.addEdge(a, b, 120);
        graph.addEdge(b, c, 100);
        return graph;
    }

    private static void printGraph(MetroGraph graph) {
        System.out.println("Станции: " + graph.getStations());
        System.out.println("Матрица смежности (сек):");
        System.out.println(graph.matrixToString());
    }
}
