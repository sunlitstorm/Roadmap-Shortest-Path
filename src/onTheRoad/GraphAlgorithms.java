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
                // Swap the endpoints to reverse the direction of each edge.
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
                    // Mark each vertex when discovered so it is queued only once.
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

        // Reachability in the original graph checks that vertex 0
        // can reach every vertex.
        EdgeWeightedDigraph reversed = graphEdgeReversal(graph);
        breadthFirstSearch(reversed, 0);

        // Reachability in the reversed graph checks that every vertex
        // can reach vertex 0 in the original graph.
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
            // Initially, no vertex has a known path from the source.
            graph.setDist(v, Double.POSITIVE_INFINITY);
        }

        graph.setDist(start, 0.0);

        IndexMinPQ<Double> pq = new IndexMinPQ<>(graph.V());
        pq.insert(start, 0.0);

        while (!pq.isEmpty()) {
            // The priority queue selects the unprocessed vertex
            // with the smallest currently known path cost.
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

                // Relax the edge only if it improves the known path.
                // Visited vertices already have their finalized shortest distance.
                if (!graph.isVisited(next)
                        && newDistance < graph.getDist(next)) {

                    graph.setDist(next, newDistance);
                    graph.setEdgeTo(edge);

                    // Update an existing priority queue entry rather than
                    // inserting a duplicate for the same vertex.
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

                // Follow predecessor edges backward from the destination
                // to the source, inserting each edge at the front to
                // restore the route's forward order.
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
     * Prints a shortest path and its total distance or travel time.
     *
     * @param path shortest path edges, or null if no path exists
     * @param isDistance true to display distance; false to display travel time
     * @param vertices names of graph vertices
     * @param start starting vertex index
     * @param end destination vertex index
     */
    public static void printShortestPath(
            ArrayList<DirectedEdge> path,
            boolean isDistance,
            List<String> vertices,
            int start,
            int end) {

        if (vertices == null) {
            throw new IllegalArgumentException("Vertex list cannot be null.");
        }

        validateDisplayVertex(start, vertices);
        validateDisplayVertex(end, vertices);

        if (path == null || (path.isEmpty() && start != end)) {
            System.out.println("No path found.");
            return;
        }

        if (path.isEmpty()) {
            System.out.println(
                    "Start and destination are the same: " + vertices.get(start)
            );

            if (isDistance) {
                System.out.println("Total distance: 0.0 miles");
            } else {
                System.out.println("Total time: 0.0 secs");
            }
            return;
        }

        double total = 0.0;

        System.out.print(vertices.get(path.get(0).from()));

        for (DirectedEdge edge : path) {
            System.out.print(" -> " + vertices.get(edge.to()));
            total += edge.weight();
        }

        System.out.println();

        if (isDistance) {
            System.out.printf("Total distance: %.2f miles%n", total);
        } else {
            System.out.println("Total time: " + hoursToHMS(total));
        }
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

        // Carry rounded seconds and minutes into the next unit when needed.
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