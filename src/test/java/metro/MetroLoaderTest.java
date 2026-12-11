package metro;

import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.util.ArrayDeque;
import java.util.Deque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MetroLoaderTest {

    private static final String STATIONS_HEADER = "name;line;seconds\n";
    private static final String TRANSFERS_HEADER = "from;to;seconds\n";

    private final MetroLoader loader = new MetroLoader();

    private MetroGraph load(String stations, String transfers) {
        return loader.load(new StringReader(stations), new StringReader(transfers));
    }

    private void assertLoadFails(String stations, String transfers) {
        assertThrows(MetroDataException.class, () -> load(stations, transfers));
    }

    @Test
    void load_buildsLineEdgesAndTransfers() {
        MetroGraph graph = load(
                STATIONS_HEADER + "A;Красная;0\nB;Красная;100\nC;Синяя;0\n",
                TRANSFERS_HEADER + "B;C;200\n");
        Station a = graph.findByName("A").orElseThrow();
        Station b = graph.findByName("B").orElseThrow();
        Station c = graph.findByName("C").orElseThrow();

        assertEquals(3, graph.size());
        assertEquals(100, graph.getWeight(a, b));
        assertEquals(200, graph.getWeight(b, c));
        assertFalse(graph.hasEdge(a, c));
        assertEquals(2, graph.edgeCount());
    }

    @Test
    void load_skipsHeaderBlankAndCommentLines() {
        MetroGraph graph = load(
                STATIONS_HEADER + "\n# комментарий\nA;Красная;0\n",
                TRANSFERS_HEADER);
        assertEquals(1, graph.size());
    }

    @Test
    void load_duplicateStation_throws() {
        assertLoadFails(STATIONS_HEADER + "A;Красная;0\nA;Синяя;0\n", TRANSFERS_HEADER);
    }

    @Test
    void load_wrongColumnCount_throws() {
        assertLoadFails(STATIONS_HEADER + "A;Красная\n", TRANSFERS_HEADER);
    }

    @Test
    void load_nonNumericTime_throws() {
        assertLoadFails(STATIONS_HEADER + "A;Красная;abc\n", TRANSFERS_HEADER);
    }

    @Test
    void load_firstStationWithTime_throws() {
        assertLoadFails(STATIONS_HEADER + "A;Красная;50\n", TRANSFERS_HEADER);
    }

    @Test
    void load_timeAcrossLines_throws() {
        assertLoadFails(STATIONS_HEADER + "A;Красная;0\nB;Синяя;100\n", TRANSFERS_HEADER);
    }

    @Test
    void load_unknownStationInTransfers_throws() {
        assertLoadFails(STATIONS_HEADER + "A;Красная;0\n", TRANSFERS_HEADER + "A;X;100\n");
    }

    @Test
    void load_zeroTransferTime_throws() {
        assertLoadFails(
                STATIONS_HEADER + "A;Красная;0\nB;Синяя;0\n",
                TRANSFERS_HEADER + "A;B;0\n");
    }

    @Test
    void loadDefault_loadsFullMetro() {
        MetroGraph graph = loader.loadDefault();
        assertEquals(74, graph.size());
        assertEquals(78, graph.edgeCount());
    }

    @Test
    void loadDefault_graphIsConnected() {
        MetroGraph graph = loader.loadDefault();
        assertEquals(graph.size(), countReachableFromFirst(graph));
    }

    @Test
    void loadDefault_hasNevskyGostinyTransfer() {
        MetroGraph graph = loader.loadDefault();
        Station nevsky = graph.findByName("Невский проспект").orElseThrow();
        Station gostiny = graph.findByName("Гостиный двор").orElseThrow();
        assertTrue(graph.hasEdge(nevsky, gostiny));
        assertEquals(240, graph.getWeight(nevsky, gostiny));
    }

    /** Обход графа в ширину: сколько станций достижимо из первой. */
    private int countReachableFromFirst(MetroGraph graph) {
        int[][] matrix = graph.getMatrix();
        boolean[] visited = new boolean[graph.size()];
        Deque<Integer> queue = new ArrayDeque<>();
        queue.add(0);
        visited[0] = true;
        int count = 1;
        while (!queue.isEmpty()) {
            int current = queue.poll();
            for (int next = 0; next < matrix.length; next++) {
                if (matrix[current][next] != MetroGraph.NO_EDGE && !visited[next]) {
                    visited[next] = true;
                    count++;
                    queue.add(next);
                }
            }
        }
        return count;
    }
}