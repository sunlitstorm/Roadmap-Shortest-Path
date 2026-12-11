
package onTheRoad;

/**
 * Represents a directed road segment connecting two vertices.
 * Each segment stores its starting vertex, ending vertex,
 * distance, and travel speed.
 */
public class Segment {

    private final int start;
    private final int end;
    private final double distance;
    private final double speed;

    /**
     * Constructs a road segment from a string containing four
     * whitespace-separated values: start vertex, end vertex,
     * distance, and speed.
     *
     * @param segmentString string containing the segment data
     * @throws IllegalArgumentException if the input is null, empty,
     *         contains an incorrect number of values, contains
     *         invalid numbers, or has invalid vertex indices,
     *         distance, or speed
     */
    public Segment(String segmentString) {
        if (segmentString == null || segmentString.isBlank()) {
            throw new IllegalArgumentException(
                "Segment data cannot be empty"
            );
        }

        String[] values = segmentString.trim().split("\\s+");

        if (values.length != 4) {
            throw new IllegalArgumentException(
                "A segment must contain exactly four values"
            );
        }

        try {
            start = Integer.parseInt(values[0]);
            end = Integer.parseInt(values[1]);
            distance = Double.parseDouble(values[2]);
            speed = Double.parseDouble(values[3]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                "Segment values must be valid numbers", e
            );
        }

        if (start < 0 || end < 0) {
            throw new IllegalArgumentException(
                "Vertex indices must be nonnegative"
            );
        }

        if (!Double.isFinite(distance) || distance <= 0) {
            throw new IllegalArgumentException(
                "Distance must be positive and finite"
            );
        }

        if (!Double.isFinite(speed) || speed <= 0) {
            throw new IllegalArgumentException(
                "Speed must be positive and finite"
            );
        }
    }

    /**
     * Returns the starting vertex index.
     *
     * @return the starting vertex index
     */
    public int getStart() {
        return start;
    }

    /**
     * Returns the ending vertex index.
     *
     * @return the ending vertex index
     */
    public int getEnd() {
        return end;
    }

    /**
     * Returns the distance of this road segment.
     *
     * @return the segment distance
     */
    public double getDistance() {
        return distance;
    }

    /**
     * Returns the travel speed for this road segment.
     *
     * @return the segment speed
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * Returns a readable description of this road segment.
     *
     * @return a string describing the endpoints, distance, and speed
     */
    @Override
    public String toString() {
        return "from " + start + " to " + end
                + " is " + distance + " units"
                + " & goes at speed " + speed;
    }
}
