
package onTheRoad;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Reads and parses a road network input file.
 *
 * The input file contains location names, road segments, and trip
 * requests. The parsed information can be used to construct weighted
 * directed graphs for distance and travel-time optimization.
 */
public class FileParser {

    private final List<String> vertices = new ArrayList<>();
    private final List<Segment> segments = new ArrayList<>();
    private final List<TripRequest> trips = new ArrayList<>();

    /**
     * Reads and parses the specified input file.
     *
     * @param fileName path to the file containing the road network data
     * @throws IllegalArgumentException if the file cannot be read or
     *         contains invalid or incomplete data
     */
    public FileParser(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException(
                "Input file name cannot be empty"
            );
        }

        try (BufferedReader input =
                new BufferedReader(new FileReader(fileName))) {

            // Read locations.
            int numLocations = parseCount(
                getDataLine(input), "number of locations"
            );

            if (numLocations == 0) {
                throw new IllegalArgumentException(
                    "The road network must contain at least one location"
                );
            }

            for (int count = 0; count < numLocations; count++) {
                vertices.add(getDataLine(input).trim());
            }

            // Read road segments.
            int numSegments = parseCount(
                getDataLine(input), "number of segments"
            );

            for (int count = 0; count < numSegments; count++) {
                Segment segment = new Segment(getDataLine(input));

                validateVertexIndex(segment.getStart(), "segment start");
                validateVertexIndex(segment.getEnd(), "segment end");

                segments.add(segment);
            }

            // Read trip requests.
            int numTrips = parseCount(
                getDataLine(input), "number of trip requests"
            );

            for (int count = 0; count < numTrips; count++) {
                trips.add(new TripRequest(getDataLine(input), vertices));
            }

        } catch (IOException e) {
            throw new IllegalArgumentException(
                "Unable to read road network file: " + fileName, e
            );
        }
    }

    /**
     * Reads the next nonempty, non-comment line from the input file.
     * Lines beginning with # and blank lines are skipped.
     *
     * @param input reader for the input file
     * @return the next valid line, without surrounding whitespace
     * @throws IOException if the file ends before the expected data
     *         is found or an input error occurs
     */
    private String getDataLine(BufferedReader input) throws IOException {
        String line;

        while ((line = input.readLine()) != null) {
            line = line.trim();

            if (!line.isEmpty() && !line.startsWith("#")) {
                return line;
            }
        }

        throw new IOException("Unexpected end of input file");
    }

    /**
     * Converts a count value from the input file into a nonnegative
     * integer.
     *
     * @param line input line containing the count
     * @param description description of the count being parsed
     * @return the parsed count
     * @throws IllegalArgumentException if the count is invalid
     */
    private int parseCount(String line, String description) {
        try {
            int count = Integer.parseInt(line);

            if (count < 0) {
                throw new IllegalArgumentException(
                    description + " cannot be negative"
                );
            }

            return count;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                "Invalid " + description + ": " + line, e
            );
        }
    }

    /**
     * Checks whether a vertex index refers to an existing location.
     *
     * @param index vertex index to validate
     * @param description description of the vertex index
     * @throws IllegalArgumentException if the index is outside
     *         the valid range
     */
    private void validateVertexIndex(int index, String description) {
        if (index < 0 || index >= vertices.size()) {
            throw new IllegalArgumentException(
                "Invalid " + description + ": " + index
            );
        }
    }

    /**
     * Returns the locations read from the input file.
     *
     * @return an unmodifiable list of vertex labels
     */
    public List<String> getVertices() {
        return Collections.unmodifiableList(
            new ArrayList<>(vertices)
        );
    }

    /**
     * Returns the road segments read from the input file.
     *
     * @return an unmodifiable list of road segments
     */
    public List<Segment> getSegments() {
        return Collections.unmodifiableList(
            new ArrayList<>(segments)
        );
    }

    /**
     * Returns the trip requests read from the input file.
     *
     * @return an unmodifiable list of trip requests
     */
    public List<TripRequest> getTrips() {
        return Collections.unmodifiableList(
            new ArrayList<>(trips)
        );
    }

    /**
     * Constructs a weighted directed graph from the parsed road network.
     *
     * Each location becomes a vertex. Each road segment becomes a
     * directed edge weighted by either its distance or its estimated
     * travel time.
     *
     * @param isDistance true to use distance as the edge weight;
     *                   false to use travel time
     * @return the constructed weighted directed graph
     */
    public EdgeWeightedDigraph makeGraph(boolean isDistance) {
        EdgeWeightedDigraph graph =
            new EdgeWeightedDigraph(vertices.size());

        for (Segment segment : segments) {
            double weight;

            if (isDistance) {
                weight = segment.getDistance();
            } else {
                weight = segment.getDistance() / segment.getSpeed();
            }

            graph.addEdge(new DirectedEdge(
                segment.getStart(),
                segment.getEnd(),
                weight
            ));
        }

        return graph;
    }

    /**
     * Runs a demonstration of the file parser using the sample input.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        FileParser parser = new FileParser("data/sample.txt");

        EdgeWeightedDigraph distanceGraph = parser.makeGraph(true);
        EdgeWeightedDigraph timeGraph = parser.makeGraph(false);

        System.out.println("Distance graph:\n" + distanceGraph);
        System.out.println("Time graph:\n" + timeGraph);
    }
}
