package metro;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RouteSearchServiceTest {

    private MetroGraph graph;
    private RouteSearchService service;
    private Station a;
    private Station b;


    @BeforeEach
    void setUp() {
        graph = new MetroGraph();
        a = graph.addStation("A", "Красная");
        b = graph.addStation("B", "Красная");
        graph.addEdge(a, b, 100);
        service = new RouteSearchService(graph);
    }

    @Test
    void search_returnsRoute() {
        assertEquals(100, service.search(a, b).totalSeconds());
    }

    @Test
    void search_missingFrom_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.search(null, b));
    }

    @Test
    void search_missingTo_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.search(a, null));
    }

    @Test
    void constructor_nullGraph_throws() {
        assertThrows(IllegalArgumentException.class, () -> new RouteSearchService(null));
    }
}
