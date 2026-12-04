package metro;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;
/**
 * Поиск кратчайшего по времени пути в графе метро алгоритмом Дейкстры.
 * Алгоритм работает непосредственно с матрицей смежности, сложность O(n²).
 * Предполагается, что граф связный (все станции достижимы друг из друга).
 */
public final class DijkstraPathFinder {

    private static final Logger log = LogManager.getLogger(DijkstraPathFinder.class);

    private static final int INFINITY = Integer.MAX_VALUE;
    private static final int NONE = -1;

    /** Результат работы алгоритма: расстояния до всех станций и предыдущие станции пути. */
    private record ShortestPaths(int[] distance, int[] previous) {
    }

    /**
     * Находит кратчайший по времени маршрут между двумя станциями
     * @param graph граф метро
     * @param from  станция отправления
     * @param to    станция назначения
     * @return кратчайший маршрут с общим временем в пути
     * @throws IllegalArgumentException если станция не принадлежит графу
     * @throws IllegalStateException    если граф не связный и станции недостижимы друг из друга
     */
    public Route findShortestPath(MetroGraph graph, Station from, Station to) {
        requireInGraph(graph, from, "Станция отправления");
        requireInGraph(graph, to, "Станция назначения");

        ShortestPaths paths = computePaths(graph.getMatrix(), from.id());
        int total = paths.distance()[to.id()];
        if (total == INFINITY) {
            throw new IllegalStateException("Граф не связный: нет пути между " + from + " и " + to);
        }

        Route route = new Route(restorePath(graph, paths.previous(), to.id()), total);
        log.info("Найден маршрут {} -> {}: {} с, станций: {}",
                from.name(), to.name(), total, route.stations().size());
        return route;
    }
    /** Проверяет, что станция принадлежит графу. */
    private void requireInGraph(MetroGraph graph, Station station, String role) {
        if (!graph.contains(station)) {
            throw new IllegalArgumentException(role + " не принадлежит графу: " + station);
        }
    }
    /** Основной цикл алгоритма: считает кратчайшие расстояния от начальной станции до всех. */
    private ShortestPaths computePaths(int[][] matrix, int source) {
        int n = matrix.length;
        int[] distance = new int[n];
        int[] previous = new int[n];
        boolean[] visited = new boolean[n];
        Arrays.fill(distance, INFINITY);
        Arrays.fill(previous, NONE);
        distance[source] = 0;

        for (int step = 0; step < n; step++) {
            int current = closestUnvisited(distance, visited);
            if (current == NONE) {
                break;
            }
            visited[current] = true;
            relaxNeighbours(matrix, current, distance, previous, visited);
        }
        return new ShortestPaths(distance, previous);
    }
    /** Выбирает непосещённую станцию с минимальным известным расстоянием. */
    private int closestUnvisited(int[] distance, boolean[] visited) {
        return IntStream.range(0, distance.length)
                .filter(i -> !visited[i] && distance[i] != INFINITY)
                .boxed()
                .min(Comparator.comparingInt(i -> distance[i]))
                .orElse(NONE);
    }
    /** Пробует улучшить расстояния до соседей текущей станции. */
    private void relaxNeighbours(int[][] matrix, int current, int[] distance,
                                 int[] previous, boolean[] visited) {
        for (int next = 0; next < matrix.length; next++) {
            int weight = matrix[current][next];
            if (weight == MetroGraph.NO_EDGE || visited[next]) {
                continue;
            }
            int candidate = distance[current] + weight;
            if (candidate < distance[next]) {
                distance[next] = candidate;
                previous[next] = current;
            }
        }
    }
    /** Восстанавливает цепочку станций от начальной до конечной по массиву предыдущих. */
    private List<Station> restorePath(MetroGraph graph, int[] previous, int target) {
        List<Station> path = new ArrayList<>();
        for (int at = target; at != NONE; at = previous[at]) {
            path.add(graph.getStations().get(at));
        }
        Collections.reverse(path);
        return path;
    }
}
