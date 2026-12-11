
package onTheRoad;

import java.util.List;

/**
 * Represents a trip request containing a starting vertex, an ending
 * vertex, and the optimization criterion (distance or travel time).
 */
public class TripRequest {

    private final int start;
    private final int end;
    private final boolean isDistance;

    /**
     * Constructs a trip request from a string containing three
     * whitespace-separated values: starting vertex, ending vertex,
     * and optimization type ("D" for distance or "T" for time).
     *
     * @param req string containing the trip request
     * @param vertices list of graph vertex labels, used to validate
     *                 the requested vertex indices
     * @throws IllegalArgumentException if the request is null, empty,
     *         incorrectly formatted, contains invalid vertex indices,
     *         or specifies an unsupported optimization type
     */
    public TripRequest(String req, List<String> vertices) {
        if (req == null || req.isBlank()) {
            throw new IllegalArgumentException(
                "Trip request cannot be empty"
            );
        }

        if (vertices == null || vertices.isEmpty()) {
            throw new IllegalArgumentException(
                "Vertex list cannot be null or empty"
            );
        }

        String[] reqPieces = req.trim().split("\\s+");

        if (reqPieces.length != 3) {
            throw new IllegalArgumentException(
                "A trip request must contain exactly three values"
            );
        }

        try {
            start = Integer.parseInt(reqPieces[0]);
            end = Integer.parseInt(reqPieces[1]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                "Starting and ending vertices must be integers", e
            );
        }

        if (start < 0 || start >= vertices.size()) {
            throw new IllegalArgumentException(
                "Starting vertex index is outside the graph"
            );
        }

        if (end < 0 || end >= vertices.size()) {
            throw new IllegalArgumentException(
                "Ending vertex index is outside the graph"
            );
        }

        if (!reqPieces[2].equals("D") && !reqPieces[2].equals("T")) {
            throw new IllegalArgumentException(
                "Optimization type must be D or T"
            );
        }

        isDistance = reqPieces[2].equals("D");
    }

    /**
     * Returns the starting vertex index.
     *
     * @return starting vertex index
     */
    public int getStart() {
        return start;
    }

    /**
     * Returns the ending vertex index.
     *
     * @return ending vertex index
     */
    public int getEnd() {
        return end;
    }

    /**
     * Indicates whether the trip should optimize distance rather
     * than travel time.
     *
     * @return true if optimizing distance, false if optimizing time
     */
    public boolean isDistance() {
        return isDistance;
    }

    /**
     * Returns a readable description of the trip request.
     *
     * @return string describing the starting vertex, ending vertex,
     *         and optimization criterion
     */
    @Override
    public String toString() {
        return "Request going from " + start + " to " + end + " by "
                + (isDistance ? "distance" : "time");
    }
}
