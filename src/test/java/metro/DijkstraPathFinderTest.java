package metro;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DijkstraPathFinderTest {

    private final DijkstraPathFinder finder = new DijkstraPathFinder();

    private MetroGraph graph;
    private Station a;
    private Station b;
    private Station c;

    @BeforeEach
    void setUp() {
        graph = new MetroGraph();
        a = graph.addStation("A", "Красная");
        b = graph.addStation("B", "Красная");
        c = graph.addStation("C", "Синяя");
    }

    private Station station(MetroGraph metro, String name) {
        return metro.findByName(name).orElseThrow();
    }

    @Test
    void findShortestPath_neighbours() {
        graph.addEdge(a, b, 100);
        Route route = finder.findShortestPath(graph, a, b);
        assertEquals(List.of(a, b), route.stations());
        assertEquals(100, route.totalSeconds());
    }

    @Test
    void findShortestPath_prefersShorterIndirectPath() {
        graph.addEdge(a, b, 100);
        graph.addEdge(b, c, 100);
        graph.addEdge(a, c, 500);
        Route route = finder.findShortestPath(graph, a, c);
        assertEquals(List.of(a, b, c), route.stations());
        assertEquals(200, route.totalSeconds());
    }

    @Test
    void findShortestPath_sameStation_returnsSingleStationRoute() {
        Route route = finder.findShortestPath(graph, a, a);
        assertEquals(List.of(a), route.stations());
        assertEquals(0, route.totalSeconds());
    }

    @Test
    void findShortestPath_disconnectedGraph_throws() {
        graph.addEdge(a, b, 100);
        assertThrows(IllegalStateException.class, () -> finder.findShortestPath(graph, a, c));
    }

    @Test
    void findShortestPath_nullStation_throws() {
        assertThrows(IllegalArgumentException.class, () -> finder.findShortestPath(graph, null, a));
    }

    @Test
    void findShortestPath_foreignStation_throws() {
        Station foreign = new Station(99, "Чужая", "Зелёная");
        assertThrows(IllegalArgumentException.class, () -> finder.findShortestPath(graph, a, foreign));
    }

    @Test
    void findShortestPath_realMetro_routeIsConsistent() {
        MetroGraph metro = new MetroLoader().loadDefault();
        Route route = finder.findShortestPath(metro,
                station(metro, "Девяткино"), station(metro, "Купчино"));
        List<Station> path = route.stations();

        assertTrue(IntStream.range(1, path.size())
                .allMatch(i -> metro.hasEdge(path.get(i - 1), path.get(i))));
        int sum = IntStream.range(1, path.size())
                .map(i -> metro.getWeight(path.get(i - 1), path.get(i)))
                .sum();
        assertEquals(route.totalSeconds(), sum);
    }

    @Test
    void findShortestPath_realMetro_isSymmetric() {
        MetroGraph metro = new MetroLoader().loadDefault();
        Station from = station(metro, "Парнас");
        Station to = station(metro, "Рыбацкое");
        assertEquals(
                finder.findShortestPath(metro, from, to).totalSeconds(),
                finder.findShortestPath(metro, to, from).totalSeconds());
    }

    @Test
    void findShortestPath_realMetro_usesDirectTransfer() {
        MetroGraph metro = new MetroLoader().loadDefault();
        Route route = finder.findShortestPath(metro,
                station(metro, "Невский проспект"), station(metro, "Гостиный двор"));
        assertEquals(240, route.totalSeconds());
        assertEquals(1, route.transferCount());
    }

    @Test
    void findShortestPath_realMetro_choosesDirectTransferOverDetour() {
        MetroGraph metro = new MetroLoader().loadDefault();
        Route route = finder.findShortestPath(metro,
                station(metro, "Сенная площадь"), station(metro, "Спасская"));
        assertEquals(180, route.totalSeconds());
        assertEquals(2, route.stations().size());
    }
}
