
package onTheRoad;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Random;
import java.util.ArrayList;

/**
 * Benchmarks Dijkstra's shortest-path implementation on
 * increasingly large weighted directed graphs.
 */
public class GraphAlgorithmsBenchmark {

    private static final int WARMUP_RUNS = 3;
    private static final int MEASURED_RUNS = 7;

    /**
     * Prevents instances of this utility class.
     */
    private GraphAlgorithmsBenchmark() {
    }

    /**
     * Runs benchmarks for graphs of different sizes.
     *
     * @param args command-line arguments, not used
     */
    public static void main(String[] args) {
        int[] graphSizes = {1000, 5000, 10000};

        System.out.println("Dijkstra Performance Benchmark");
        System.out.println("Vertices, Edges, Median Runtime (ms)");

        for (int size : graphSizes) {
            EdgeWeightedDigraph graph = buildGraph(size);

            for (int i = 0; i < WARMUP_RUNS; i++) {
                GraphAlgorithms.dijkstra(graph, 0);
            }

            double[] runtimes = new double[MEASURED_RUNS];

            for (int i = 0; i < MEASURED_RUNS; i++) {
                long startTime = System.nanoTime();

                HashMap<Integer, ArrayList<DirectedEdge>> paths =
                        GraphAlgorithms.dijkstra(graph, 0);

                long endTime = System.nanoTime();

                runtimes[i] = (endTime - startTime) / 1_000_000.0;

                if (paths.size() != size) {
                    throw new AssertionError(
                            "Unexpected number of paths returned."
                    );
                }
            }

            double median = median(runtimes);

            System.out.printf(
                    "%d, %d, %.3f%n",
                    graph.V(),
                    graph.E(),
                    median
            );
        }
    }

    /**
     * Builds a reproducible directed graph with nonnegative weights.
     *
     * Each vertex has one edge to the next vertex and three
     * additional randomly generated outgoing edges.
     *
     * @param vertexCount number of vertices
     * @return generated weighted directed graph
     */
    private static EdgeWeightedDigraph buildGraph(int vertexCount) {
        EdgeWeightedDigraph graph =
                new EdgeWeightedDigraph(vertexCount);

        Random random = new Random(20261211L + vertexCount);

        for (int vertex = 0; vertex < vertexCount; vertex++) {
            int next = (vertex + 1) % vertexCount;

            graph.addEdge(
                    new DirectedEdge(vertex, next,
                            1 + random.nextDouble() * 9)
            );

            for (int i = 0; i < 3; i++) {
                int destination = random.nextInt(vertexCount);
                double weight = 1 + random.nextDouble() * 9;

                graph.addEdge(
                        new DirectedEdge(vertex, destination, weight)
                );
            }
        }

        return graph;
    }

    /**
     * Calculates the median of measured runtimes.
     *
     * @param values measured runtimes
     * @return median runtime
     */
    private static double median(double[] values) {
        double[] sorted = values.clone();
        Arrays.sort(sorted);

        return sorted[sorted.length / 2];
    }
}
