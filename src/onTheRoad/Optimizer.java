package onTheRoad;
/**
 * Class whose main method reads in description of graph and trip requests,
 * and then returns shortest paths (according to distance or time) from one
 * given vertex to another.  The input file is given by a command line argument.
 * @author Grace Ndlovu
 * @date 12/01/2026
 */

public class Optimizer {
	public static void main(String[] args) {
		if (args.length != 1) {
			System.out.println("Please provide an input file.");
			return;
		}

		FileParser parser = new FileParser(args[0]);

		// Get the locations and build both graphs.
		java.util.List<String> vertices = parser.getVertices();
		EdgeWeightedDigraph distanceGraph = parser.makeGraph(true);
		EdgeWeightedDigraph timeGraph = parser.makeGraph(false);

		// Check whether the graph is strongly connected.
		if (!GraphAlgorithms.isStronglyConnected(distanceGraph)) {
			System.out.println("The graph is not strongly connected.");
			return;
		}

		// Process each trip request.
		for (TripRequest trip : parser.getTrips()) {
			EdgeWeightedDigraph graph;

			if (trip.isDistance()) {
				graph = distanceGraph;
			} else {
				graph = timeGraph;
			}

			java.util.ArrayList<DirectedEdge> path =
					GraphAlgorithms.getShortestPath(
							graph, trip.getStart(), trip.getEnd()
					);

			GraphAlgorithms.printShortestPath(
					path, trip.isDistance(), vertices
			);
		}
	}
}
