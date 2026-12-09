package metro;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MetroGraphTest {

    private MetroGraph graph;
    private Station a;
    private Station b;
    private Station c;

    @BeforeEach
    void setUp() {
        graph = new MetroGraph();
        a = graph.addStation("Девяткино", "Красная");
        b = graph.addStation("Гражданский проспект", "Красная");
        c = graph.addStation("Невский проспект", "Синяя");
    }

    @Test
    void addStation_assignsSequentialIds() {
        assertEquals(0, a.id());
        assertEquals(1, b.id());
        assertEquals(2, c.id());
        assertEquals(3, graph.size());
    }

    @Test
    void addStation_blankName_throws() {
        assertThrows(IllegalArgumentException.class, () -> graph.addStation(" ", "Красная"));
    }

    @Test
    void addStation_nullLine_throws() {
        assertThrows(IllegalArgumentException.class, () -> graph.addStation("Станция", null));
    }

    @Test
    void addEdge_isSymmetric() {
        graph.addEdge(a, b, 120);
        assertEquals(120, graph.getWeight(a, b));
        assertEquals(120, graph.getWeight(b, a));
    }

    @Test
    void addEdge_nonPositiveTime_throws() {
        assertThrows(IllegalArgumentException.class, () -> graph.addEdge(a, b, 0));
        assertThrows(IllegalArgumentException.class, () -> graph.addEdge(a, b, -5));
    }

    @Test
    void addEdge_sameStation_throws() {
        assertThrows(IllegalArgumentException.class, () -> graph.addEdge(a, a, 60));
    }

    @Test
    void addEdge_foreignStation_throws() {
        Station foreign = new Station(99, "Чужая", "Зелёная");
        assertThrows(IllegalArgumentException.class, () -> graph.addEdge(a, foreign, 60));
    }

    @Test
    void hasEdge_falseByDefault_trueAfterAdd() {
        assertFalse(graph.hasEdge(a, b));
        graph.addEdge(a, b, 100);
        assertTrue(graph.hasEdge(a, b));
    }

    @Test
    void addStation_keepsExistingEdges() {
        graph.addEdge(a, b, 120);
        graph.addStation("Академическая", "Красная");
        assertEquals(120, graph.getWeight(a, b));
        assertEquals(4, graph.getMatrix().length);
    }

    @Test
    void findByName_ignoresCase() {
        assertEquals(a, graph.findByName("девяткино").orElseThrow());
        assertTrue(graph.findByName("Несуществующая").isEmpty());
    }

    @Test
    void getStationsByLine_returnsOnlyThatLine() {
        assertEquals(List.of(a, b), graph.getStationsByLine("Красная"));
        assertEquals(List.of(c), graph.getStationsByLine("Синяя"));
    }

    @Test
    void getMatrix_returnsCopy() {
        graph.addEdge(a, b, 120);
        int[][] copy = graph.getMatrix();
        copy[0][1] = 999;
        assertEquals(120, graph.getWeight(a, b));
        assertArrayEquals(new int[]{0, 120, 0}, graph.getMatrix()[0]);
    }
}