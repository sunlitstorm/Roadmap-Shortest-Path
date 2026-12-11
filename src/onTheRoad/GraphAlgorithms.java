
package onTheRoad;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;

/**
 * Provides graph algorithms for weighted directed graphs, including
 * breadth-first search, edge reversal, strong connectivity, and
 * Dijkstra's shortest-path algorithm.
 */
public class GraphAlgorithms {

    /**
     * Reverses every directed edge in a graph while preserving
     * its weight.
     *
     * @param graph the weighted directed graph
     * @return a new graph with all edges reversed
     * @throws IllegalArgumentException if the graph is null
     */
    public static EdgeWeightedDigraph graphEdgeReversal(
            EdgeWeightedDigraph graph) {

        if (graph == null) {
            throw new IllegalArgumentException("Graph cannot be null");
        }

        EdgeWeightedDigraph reversed =
                new EdgeWeightedDigraph(graph.V());

        for (int v = 0; v < graph.V(); v++) {
            for (DirectedEdge edge : graph.adj(v)) {
                reversed.addEdge(
                        new DirectedEdge(
                                edge.to(), edge.from(), edge.weight()
                        )
                );
            }
        }

        return reversed;
    }

    /**
     * Performs breadth-first search from a starting vertex.
     * Records which vertices are reachable from the start.
     *
     * @param graph the weighted directed graph
     * @param start the starting vertex index
     * @throws IllegalArgumentException if the graph is null or
     *         the starting vertex is invalid
     */
    public static void breadthFirstSearch(
            EdgeWeightedDigraph graph, int start) {

        validateVertex(graph, start);

        Deque<Integer> queue = new ArrayDeque<>();

        graph.reset();
        graph.visit(new DirectedEdge(start, start, 0), 0);
        queue.add(start);

        while (!queue.isEmpty()) {
            int current = queue.remove();

            for (DirectedEdge edge : graph.adj(current)) {
                int next = edge.to();

                if (!graph.isVisited(next)) {
                    graph.visit(edge, graph.getDist(current)
                            + edge.weight());
                    queue.add(next);
                }
            }
        }
    }

    /**
     * Determines whether every vertex in a directed graph can reach
     * every other vertex.
     *
     * Uses breadth-first search on both the original graph and
     * its reversed graph.
     *
     * @param graph the weighted directed graph
     * @return true if the graph is strongly connected; false otherwise
     * @throws IllegalArgumentException if the graph is null
     */
    public static boolean isStronglyConnected(
            EdgeWeightedDigraph graph) {

        if (graph == null) {
            throw new IllegalArgumentException("Graph cannot be null");
        }

        if (graph.V() == 0) {
            return false;
        }

        breadthFirstSearch(graph, 0);

        for (int v = 0; v < graph.V(); v++) {
            if (!graph.isVisited(v)) {
                return false;
            }
        }

        EdgeWeightedDigraph reversed = graphEdgeReversal(graph);
        breadthFirstSearch(reversed, 0);

        for (int v = 0; v < reversed.V(); v++) {
            if (!reversed.isVisited(v)) {
                return false;
            }
        }

        return true;
    }

    /**
     * Runs Dijkstra's algorithm from a starting vertex and
     * reconstructs the shortest path to every reachable vertex.
     *
     * All edge weights must be nonnegative.
     *
     * @param graph the weighted directed graph
     * @param start the starting vertex
     * @return a map from each vertex to its shortest path from start;
     *         unreachable vertices have empty paths
     * @throws IllegalArgumentException if the graph is null, the
     *         starting vertex is invalid, or an edge has a negative
     *         or non-finite weight
     */
    public static HashMap<Integer, ArrayList<DirectedEdge>> dijkstra(
            EdgeWeightedDigraph graph, int start) {

        validateVertex(graph, start);
        validateEdgeWeights(graph);

        graph.reset();

        for (int v = 0; v < graph.V(); v++) {
            graph.setDist(v, Double.POSITIVE_INFINITY);
        }

        graph.setDist(start, 0.0);

        IndexMinPQ<Double> pq = new IndexMinPQ<>(graph.V());
        pq.insert(start, 0.0);

        while (!pq.isEmpty()) {
            int current = pq.delMin();

            DirectedEdge previous = graph.getEdgeTo(current);

            if (previous == null) {
                graph.visit(
                        new DirectedEdge(current, current, 0),
                        graph.getDist(current)
                );
            } else {
                graph.visit(previous, graph.getDist(current));
            }

            for (DirectedEdge edge : graph.adj(current)) {
                int next = edge.to();
                double newDistance =
                        graph.getDist(current) + edge.weight();

                if (!graph.isVisited(next)
                        && newDistance < graph.getDist(next)) {

                    graph.setDist(next, newDistance);
                    graph.setEdgeTo(edge);

                    if (pq.contains(next)) {
                        pq.changeKey(next, newDistance);
                    } else {
                        pq.insert(next, newDistance);
                    }
                }
            }
        }

        HashMap<Integer, ArrayList<DirectedEdge>> paths =
                new HashMap<>();

        for (int v = 0; v < graph.V(); v++) {
            ArrayList<DirectedEdge> path = new ArrayList<>();

            if (v != start
                    && graph.getDist(v) != Double.POSITIVE_INFINITY) {

                int current = v;

                while (current != start) {
                    DirectedEdge edge = graph.getEdgeTo(current);

                    if (edge == null) {
                        path.clear();
                        break;
                    }

                    path.add(0, edge);
                    current = edge.from();
                }
            }

            paths.put(v, path);
        }

        return paths;
    }

    /**
     * Finds the shortest path between two vertices using Dijkstra's
     * algorithm.
     *
     * @param graph the weighted directed graph
     * @param start the starting vertex
     * @param end the destination vertex
     * @return the ordered list of edges in the shortest path;
     *         an empty list if start equals end or no path exists
     */
    public static ArrayList<DirectedEdge> getShortestPath(
            EdgeWeightedDigraph graph, int start, int end) {

        validateVertex(graph, start);
        validateVertex(graph, end);

        HashMap<Integer, ArrayList<DirectedEdge>> paths =
                dijkstra(graph, start);

        return paths.get(end);
    }

    /**
     * Prints a shortest path, including each location visited and
     * the total distance or travel time.
     *
     * @param path the ordered shortest-path edges
     * @param isDistance true to display distance, false to display time
     * @param vertices the location names corresponding to graph vertices
     * @throws IllegalArgumentException if the vertices list is null
     *         or the path contains invalid vertex indices
     */
    public static void printShortestPath(
            ArrayList<DirectedEdge> path,
            boolean isDistance,
            List<String> vertices) {

        if (vertices == null) {
            throw new IllegalArgumentException(
                    "Vertex list cannot be null"
            );
        }

        if (path == null) {
            System.out.println("No path found.");
            return;
        }

        if (path.isEmpty()) {
            System.out.println("No route needed. Start and destination "
                    + "are the same, or no path exists.");
            return;
        }

        int start = path.get(0).from();
        int end = path.get(path.size() - 1).to();

        validateDisplayVertex(start, vertices);
        validateDisplayVertex(end, vertices);

        if (isDistance) {
            System.out.println("Shortest distance from "
                    + vertices.get(start) + " to "
                    + vertices.get(end) + " is");
        } else {
            System.out.println("Shortest driving time from "
                    + vertices.get(start) + " to "
                    + vertices.get(end) + " is");
        }

        System.out.println();
        System.out.println(" Begin at " + vertices.get(start));

        double total = 0.0;

        for (DirectedEdge edge : path) {
            int destination = edge.to();
            validateDisplayVertex(destination, vertices);

            double weight = edge.weight();

            if (isDistance) {
                System.out.println(" Continue to "
                        + vertices.get(destination)
                        + " (" + weight + " miles)");
            } else {
                System.out.println(" Continue to "
                        + vertices.get(destination)
                        + " (" + hoursToHMS(weight) + ")");
            }

            total += weight;
        }

        System.out.println();

        if (isDistance) {
            System.out.println("Total distance: "
                    + total + " miles");
        } else {
            System.out.println("Total time: " + hoursToHMS(total));
        }

        System.out.println();
    }

    /**
     * Converts decimal hours into hours, minutes, and seconds,
     * rounded to the nearest tenth of a second.
     *
     * @param rawHours elapsed time in decimal hours
     * @return formatted elapsed time
     */
    private static String hoursToHMS(double rawHours) {
        int hours = (int) rawHours;

        double remainingMinutes = (rawHours - hours) * 60;
        int minutes = (int) remainingMinutes;

        double seconds =
                (remainingMinutes - minutes) * 60;

        seconds = Math.round(seconds * 10.0) / 10.0;

        if (seconds >= 60.0) {
            seconds = 0.0;
            minutes++;
        }

        if (minutes >= 60) {
            minutes -= 60;
            hours++;
        }

        if (hours > 0) {
            return hours + " hrs " + minutes
                    + " mins " + seconds + " secs";
        } else if (minutes > 0) {
            return minutes + " mins " + seconds + " secs";
        }

        return seconds + " secs";
    }

    /**
     * Checks that a graph exists and a vertex index is valid.
     *
     * @param graph the graph to validate
     * @param vertex the vertex index
     * @throws IllegalArgumentException if the graph is null or
     *         the vertex index is invalid
     */
    private static void validateVertex(
            EdgeWeightedDigraph graph, int vertex) {

        if (graph == null) {
            throw new IllegalArgumentException("Graph cannot be null");
        }

        if (vertex < 0 || vertex >= graph.V()) {
            throw new IllegalArgumentException(
                    "Invalid vertex index: " + vertex
            );
        }
    }

    /**
     * Checks that every edge has a finite, nonnegative weight.
     *
     * @param graph the graph whose edges are checked
     * @throws IllegalArgumentException if an edge has an invalid weight
     */
    private static void validateEdgeWeights(
            EdgeWeightedDigraph graph) {

        for (int v = 0; v < graph.V(); v++) {
            for (DirectedEdge edge : graph.adj(v)) {
                if (!Double.isFinite(edge.weight())
                        || edge.weight() < 0) {
                    throw new IllegalArgumentException(
                            "Dijkstra's algorithm requires finite, "
                            + "nonnegative edge weights"
                    );
                }
            }
        }
    }

    /**
     * Checks that a vertex index is valid for a list of location names.
     *
     * @param vertex the vertex index
     * @param vertices the location names
     * @throws IllegalArgumentException if the index is invalid
     */
    private static void validateDisplayVertex(
            int vertex, List<String> vertices) {

        if (vertex < 0 || vertex >= vertices.size()) {
            throw new IllegalArgumentException(
                    "Path contains invalid vertex index: " + vertex
            );
        }
    }
}
