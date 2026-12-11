
package onTheRoad;

import java.util.ArrayList;

/**
 * Runs automated tests for the graph algorithms without external
 * testing libraries.
 */
public class GraphAlgorithmsTest {

    /**
     * Runs all graph algorithm tests.
     *
     * @param args command-line arguments, not used
     */
    public static void main(String[] args) {
        testShortestPath();
        testSameStartAndEnd();
        testUnreachableVertex();
        testStrongConnectivity();
        testEdgeReversal();
        testInvalidVertex();
        testNegativeEdgeWeight();

        System.out.println("All GraphAlgorithms tests passed.");
    }

    /**
     * Tests that Dijkstra finds the minimum-weight path.
     */
    private static void testShortestPath() {
        EdgeWeightedDigraph graph = new EdgeWeightedDigraph(4);

        graph.addEdge(new DirectedEdge(0, 1, 10));
        graph.addEdge(new DirectedEdge(0, 2, 2));
        graph.addEdge(new DirectedEdge(2, 1, 1));
        graph.addEdge(new DirectedEdge(1, 3, 2));
        graph.addEdge(new DirectedEdge(2, 3, 10));

        ArrayList<DirectedEdge> path =
                GraphAlgorithms.getShortestPath(graph, 0, 3);

        assertEquals(3, path.size(), "Shortest path edge count");

        double totalWeight = 0.0;
        for (DirectedEdge edge : path) {
            totalWeight += edge.weight();
        }

        assertEquals(5.0, totalWeight, "Shortest path total weight");
        assertEquals(0, path.get(0).from(), "Path starting vertex");
        assertEquals(3, path.get(path.size() - 1).to(),
                "Path destination");
    }

    /**
     * Tests that a path from a vertex to itself is empty.
     */
    private static void testSameStartAndEnd() {
        EdgeWeightedDigraph graph = new EdgeWeightedDigraph(2);

        graph.addEdge(new DirectedEdge(0, 1, 5));

        ArrayList<DirectedEdge> path =
                GraphAlgorithms.getShortestPath(graph, 0, 0);

        assertEquals(0, path.size(), "Same-vertex path");
    }

    /**
     * Tests that an unreachable destination has an empty path.
     */
    private static void testUnreachableVertex() {
        EdgeWeightedDigraph graph = new EdgeWeightedDigraph(3);

        graph.addEdge(new DirectedEdge(0, 1, 4));

        ArrayList<DirectedEdge> path =
                GraphAlgorithms.getShortestPath(graph, 0, 2);

        assertEquals(0, path.size(), "Unreachable path");
    }

    /**
     * Tests strongly connected and non-strongly connected graphs.
     */
    private static void testStrongConnectivity() {
        EdgeWeightedDigraph connected = new EdgeWeightedDigraph(3);

        connected.addEdge(new DirectedEdge(0, 1, 1));
        connected.addEdge(new DirectedEdge(1, 2, 1));
        connected.addEdge(new DirectedEdge(2, 0, 1));

        assertTrue(
                GraphAlgorithms.isStronglyConnected(connected),
                "Directed cycle should be strongly connected"
        );

        EdgeWeightedDigraph disconnected =
                new EdgeWeightedDigraph(3);

        disconnected.addEdge(new DirectedEdge(0, 1, 1));
        disconnected.addEdge(new DirectedEdge(1, 2, 1));

        assertFalse(
                GraphAlgorithms.isStronglyConnected(disconnected),
                "One-way chain should not be strongly connected"
        );
    }

    /**
     * Tests that reversing a graph reverses edge directions.
     */
    private static void testEdgeReversal() {
        EdgeWeightedDigraph graph = new EdgeWeightedDigraph(2);
        graph.addEdge(new DirectedEdge(0, 1, 7));

        EdgeWeightedDigraph reversed =
                GraphAlgorithms.graphEdgeReversal(graph);

        boolean foundReversedEdge = false;

        for (DirectedEdge edge : reversed.adj(1)) {
            if (edge.to() == 0 && edge.weight() == 7) {
                foundReversedEdge = true;
            }
        }

        assertTrue(foundReversedEdge, "Reversed edge should exist");
    }

    /**
     * Tests that an invalid vertex index is rejected.
     */
    private static void testInvalidVertex() {
        EdgeWeightedDigraph graph = new EdgeWeightedDigraph(2);

        assertThrows(
                () -> GraphAlgorithms.getShortestPath(graph, -1, 1),
                "Invalid starting vertex"
        );
    }

    /**
     * Tests that Dijkstra rejects negative edge weights.
     */
    private static void testNegativeEdgeWeight() {
        EdgeWeightedDigraph graph = new EdgeWeightedDigraph(2);
        graph.addEdge(new DirectedEdge(0, 1, -3));

        assertThrows(
                () -> GraphAlgorithms.dijkstra(graph, 0),
                "Negative edge weight"
        );
    }

    /**
     * Checks that two integer values are equal.
     *
     * @param expected expected value
     * @param actual actual value
     * @param description description of the test
     */
    private static void assertEquals(
            int expected, int actual, String description) {

        if (expected != actual) {
            throw new AssertionError(
                    description + ": expected " + expected
                            + ", but got " + actual
            );
        }
    }

    /**
     * Checks that two decimal values are approximately equal.
     *
     * @param expected expected value
     * @param actual actual value
     * @param description description of the test
     */
    private static void assertEquals(
            double expected, double actual, String description) {

        if (Math.abs(expected - actual) > 0.000001) {
            throw new AssertionError(
                    description + ": expected " + expected
                            + ", but got " + actual
            );
        }
    }

    /**
     * Checks that a condition is true.
     *
     * @param condition condition to check
     * @param description description of the test
     */
    private static void assertTrue(
            boolean condition, String description) {

        if (!condition) {
            throw new AssertionError(description);
        }
    }

    /**
     * Checks that a condition is false.
     *
     * @param condition condition to check
     * @param description description of the test
     */
    private static void assertFalse(
            boolean condition, String description) {

        assertTrue(!condition, description);
    }

    /**
     * Checks that an operation throws an IllegalArgumentException.
     *
     * @param operation operation expected to throw an exception
     * @param description description of the test
     */
    private static void assertThrows(
            Runnable operation, String description) {

        try {
            operation.run();
        } catch (IllegalArgumentException exception) {
            return;
        }

        throw new AssertionError(
                description + ": expected IllegalArgumentException"
        );
    }
}
