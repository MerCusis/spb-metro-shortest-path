package metro;

import java.util.List;

/**
 * Поиск маршрута
 */
public final class RouteSearchService {

    private final MetroGraph graph;
    private final DijkstraPathFinder finder = new DijkstraPathFinder();

    /**
     * Создаёт сервис для указанного графа метро
     *
     * @param graph граф метро (не {@code null})
     * @throws IllegalArgumentException если граф не задан
     */
    public RouteSearchService(MetroGraph graph) {
        if (graph == null) {
            throw new IllegalArgumentException("Граф метро не задан");
        }
        this.graph = graph;
    }

    /**
     * Возвращает все станции для выбора
     *
     * @return неизменяемый список станций
     */
    public List<Station> stations() {
        return graph.getStations();
    }

    /**
     * Ищет кратчайший маршрут между выбранными станциями.
     *
     * @param from станция отправления
     * @param to   станция назначения
     * @return найденный маршрут
     * @throws IllegalArgumentException если одна из станций не выбрана или не принадлежит графу
     */
    public Route search(Station from, Station to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Выберите станцию отправления и станцию назначения");
        }
        return finder.findShortestPath(graph, from, to);
    }
}