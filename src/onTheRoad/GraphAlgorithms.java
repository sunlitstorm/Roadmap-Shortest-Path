package onTheRoad;

/**
 * Common algorithms for Graphs. 
 * They all assume working with a EdgeWeightedDirected graph.
 */

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;

public class GraphAlgorithms {

	/**
	 * Reverses the edges of a graph
	 * 
	 * @param g
	 *            edge weighted directed graph
	 * @return graph like g except all edges are reversed
	 */
	public static EdgeWeightedDigraph graphEdgeReversal(EdgeWeightedDigraph G) {
		EdgeWeightedDigraph reversed = new EdgeWeightedDigraph(G.V());

		for (int v = 0; v < G.V(); v++) {
			for (DirectedEdge edge : G.adj(v)) {
				reversed.addEdge(
					new DirectedEdge(edge.to(), edge.from(), edge.weight())
				);
			}
		}

		return reversed;
	}

	/**
	 * Performs breadth-first search of g from vertex start.
	 * 
	 * @param g
	 *            directed edge weighted graph
	 * @param start
	 *            index of starting vertex for search
	 */
	public static void breadthFirstSearch(EdgeWeightedDigraph G, int s) {
		Deque<Integer> queue = new ArrayDeque<>();

		G.reset();

		queue.add(s);
		G.setDist(s, 0);
		G.visit(new DirectedEdge(s, s, 0), 0);

		while (!queue.isEmpty()) {
			int v = queue.remove();

			for (DirectedEdge edge : G.adj(v)) {
				int w = edge.to();

				if (!G.isVisited(w)) {
					G.visit(edge, G.getDist(v) + edge.weight());
					queue.add(w);
				}
			}
		}
	}

	/**
	 * Calculates whether the graph is strongly connected
	 * 
	 * @param g
	 *            directed edge weighted graph
	 * @return whether graph g is strongly connected.
	 */
	public static boolean isStronglyConnected(EdgeWeightedDigraph G) {
		breadthFirstSearch(G, 0);

		for (int v = 0; v < G.V(); v++) {
			if (!G.isVisited(v)) {
				return false;
			}
		}

		EdgeWeightedDigraph reversed = graphEdgeReversal(G);
		breadthFirstSearch(reversed, 0);

		for (int v = 0; v < reversed.V(); v++) {
			if (!reversed.isVisited(v)) {
				return false;
			}
		}

		return true;
	}

	/**
	 * Runs Dijkstra's algorithm on path to calculate the shortest path from
	 * starting vertex to every other vertex of the graph.
	 * 
	 * @param g
	 *            directed edge weighted graph
	 * @param s
	 *            starting vertex
	 * @return a hashmap where a key-value pair <i, path_i> corresponds to the i-th
	 *         vertex and path_i is an arraylist that contains the edges along the
	 *         shortest path from s to i.
	 */
	public static HashMap<Integer, ArrayList<DirectedEdge>> dijkstra(EdgeWeightedDigraph g, int s) {

		g.reset();

		// Start every vertex at infinity.
		for (int v = 0; v < g.V(); v++) {
			g.setDist(v, Double.POSITIVE_INFINITY);
		}

		// The starting vertex has distance zero.
		g.setDist(s, 0.0);

		IndexMinPQ<Double> pq = new IndexMinPQ<>(g.V());
		pq.insert(s, 0.0);

		// Find shortest distances.
		while (!pq.isEmpty()) {
			int v = pq.delMin();

			// Mark this vertex as visited.
			DirectedEdge previous = g.getEdgeTo(v);

			if (previous == null) {
				g.visit(new DirectedEdge(v, v, 0), g.getDist(v));
			} else {
				g.visit(previous, g.getDist(v));
			}

			// Check every outgoing edge.
			for (DirectedEdge edge : g.adj(v)) {
				int w = edge.to();
				double newDist = g.getDist(v) + edge.weight();

				if (!g.isVisited(w) && newDist < g.getDist(w)) {
					g.setDist(w, newDist);
					g.setEdgeTo(edge);

					if (pq.contains(w)) {
						pq.changeKey(w, newDist);
					} else {
						pq.insert(w, newDist);
					}
				}
			}
		}

		// Build the shortest path to each vertex.
		HashMap<Integer, ArrayList<DirectedEdge>> paths = new HashMap<>();

		for (int v = 0; v < g.V(); v++) {
			ArrayList<DirectedEdge> path = new ArrayList<>();
			int current = v;

			while (current != s) {
				DirectedEdge edge = g.getEdgeTo(current);

				// No path exists to this vertex.
				if (edge == null) {
					path.clear();
					break;
				}

				path.add(0, edge);
				current = edge.from();
			}

			paths.put(v, path);
		}

		return paths;

	}

	/**
	 * Computes shortest path from start to end using Dijkstra's algorithm.
	 *
	 * @param g
	 *            directed graph
	 * @param start
	 *            starting node in search for shortest path
	 * @param end
	 *            ending node in search for shortest path
	 * @return a list of edges in that shortest path in correct order
	 */
	public static ArrayList<DirectedEdge> getShortestPath(
			EdgeWeightedDigraph g, int start, int end) {

		// Run Dijkstra to find paths from the starting vertex.
		HashMap<Integer, ArrayList<DirectedEdge>> paths = dijkstra(g, start);

		// Get the path to the destination.
		return paths.get(end);
	}

	/**
	 * Using the output from getShortestPath, print the shortest path
	 * between two nodes
	 * 
	 * @param path shortest path from start to end
	 * @param isDistance prints it based on distance (true) or time (false)
	 */
	public static void printShortestPath(
			ArrayList<DirectedEdge> path, boolean isDistance, List<String> vertices) {

		if (path == null || path.isEmpty()) {
			System.out.println("No path found.");
			return;
		}

		int start = path.get(0).from();

		if (isDistance) {
			System.out.println("Shortest distance from " + vertices.get(start)
					+ " to " + vertices.get(path.get(path.size() - 1).to()) + " is");
		} else {
			System.out.println("Shortest driving time from " + vertices.get(start)
					+ " to " + vertices.get(path.get(path.size() - 1).to()) + " is");
		}

		System.out.println();
		System.out.println(" Begin at " + vertices.get(start));

		double total = 0.0;

		for (DirectedEdge edge : path) {
			int destination = edge.to();
			double weight = edge.weight();

			if (isDistance) {
				System.out.println(" Continue to " + vertices.get(destination)
						+ " (" + weight + " miles)");
			} else {
				System.out.println(" Continue to " + vertices.get(destination)
						+ " (" + hoursToHMS(weight) + ")");
			}

			total += weight;
		}

		System.out.println();

		if (isDistance) {
			System.out.println("Total distance: " + total + " miles");
		} else {
			System.out.println("Total time: " + hoursToHMS(total));
		}

		System.out.println();
	}

	/**
	 * Converts hours (in decimal) to hours, minutes, and seconds
	 * 
	 * @param rawhours
	 *            time elapsed
	 * @return Equivalent of rawhours in hours, minutes, and seconds (to nearest
	 *         10th of a second)
	 */
	private static String hoursToHMS(double rawhours) {
		int hours = (int) rawhours;

		double remainingMinutes = (rawhours - hours) * 60;
		int minutes = (int) remainingMinutes;

		double seconds = (remainingMinutes - minutes) * 60;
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
			return hours + " hrs " + minutes + " mins " + seconds + " secs";
		} else if (minutes > 0) {
			return minutes + " mins " + seconds + " secs";
		} else {
			return seconds + " secs";
		}
	}

}
