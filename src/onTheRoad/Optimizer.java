
package onTheRoad;

import java.util.ArrayList;
import java.util.List;

/**
 * Reads a road network and processes trip requests by calculating
 * shortest routes based on distance or estimated travel time.
 *
 * The input file path must be provided as a command-line argument.
 *
 * @author Grace Ndlovu
 * @date 12/01/2026
 */
public class Optimizer {

    /**
     * Runs the route optimizer.
     *
     * Reads the input file, constructs distance and travel-time graphs,
     * checks whether the network is strongly connected, and processes
     * each trip request using Dijkstra's shortest-path algorithm.
     *
     * @param args command-line arguments; expects one input file path
     */
    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Please provide an input file.");
            return;
        }

        try {
            FileParser parser = new FileParser(args[0]);

            // Get locations and build both graphs.
            List<String> vertices = parser.getVertices();
            EdgeWeightedDigraph distanceGraph = parser.makeGraph(true);
            EdgeWeightedDigraph timeGraph = parser.makeGraph(false);

            // Check whether the graph is strongly connected.
            if (!GraphAlgorithms.isStronglyConnected(distanceGraph)) {
                System.out.println("The graph is not strongly connected.");
                return;
            }

            // Process each trip request.
            for (TripRequest trip : parser.getTrips()) {
                EdgeWeightedDigraph graph = trip.isDistance()
                        ? distanceGraph : timeGraph;

                ArrayList<DirectedEdge> path =
                        GraphAlgorithms.getShortestPath(
                                graph, trip.getStart(), trip.getEnd()
                        );

                GraphAlgorithms.printShortestPath(
						path,
						trip.isDistance(),
						vertices,
						trip.getStart(),
						trip.getEnd()
				);
            }

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
