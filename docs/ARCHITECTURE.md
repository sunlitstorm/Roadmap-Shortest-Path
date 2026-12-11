# Architecture

## Overview

Roadmap is a Java-based navigation engine that finds shortest routes through a weighted, directed graph. Locations are represented as vertices, and road segments are represented as directed edges.

The application supports two route optimization criteria:

- **Distance:** minimizes total distance.
- **Travel time:** minimizes total estimated travel time using each segment's distance and speed.

## System Structure

### Core Classes

| Class | Responsibility |
|---|---|
| `Optimizer` | Application entry point. Coordinates input parsing, graph construction, connectivity checks, and route calculations. |
| `FileParser` | Reads location names, road segments, and trip requests from an input file. |
| `Segment` | Represents a road segment with start, end, distance, and speed. |
| `TripRequest` | Stores a requested route and its optimization criterion. |
| `GraphAlgorithms` | Implements graph traversal, edge reversal, strong connectivity, and Dijkstra's shortest-path algorithm. |
| `EdgeWeightedDigraph` | Represents the road network as a weighted directed graph. |
| `DirectedEdge` | Represents a directed connection between two vertices with an associated weight. |
| `IndexMinPQ` | Supports efficient vertex selection during Dijkstra's algorithm. |
| `Bag` | Stores adjacency-list entries for graph vertices. |
| `TestGraphs` | Demonstrates graph operations and shortest-path output. |
| `GraphAlgorithmsTest` | Runs automated tests for graph algorithm behavior. |

## Data Flow

1. `Optimizer` receives the input file path.
2. `FileParser` reads the locations, road segments, and trip requests.
3. The parser constructs graph representations for distance and travel time.
4. `Optimizer` checks whether the road network is strongly connected.
5. For each trip request, `GraphAlgorithms` runs Dijkstra's algorithm using the appropriate graph.
6. The shortest path is reconstructed and printed with its total distance or travel time.

## Algorithm Design

### Dijkstra's Shortest-Path Algorithm

Dijkstra's algorithm calculates minimum-weight paths from a starting vertex to every reachable vertex.

The implementation uses an indexed minimum priority queue to efficiently select the next vertex with the smallest tentative distance. When a shorter route is discovered, the distance and predecessor edge are updated.

The algorithm requires finite, nonnegative edge weights.

### Strong Connectivity

A directed graph is strongly connected when every vertex can reach every other vertex.

The implementation performs breadth-first search on the original graph and its reversed graph. If every vertex is reachable from vertex zero in both traversals, the graph is strongly connected.

### Distance and Travel-Time Graphs

The application builds separate weighted graphs for its two optimization criteria:

- Distance edges use the road segment's distance.
- Travel-time edges use distance divided by speed.

This allows the same shortest-path algorithm to optimize either criterion without changing its implementation.

## Design Decisions

- **Adjacency lists:** Store outgoing edges for each vertex without requiring a dense adjacency matrix.
- **Indexed priority queue:** Supports efficient priority updates during Dijkstra's algorithm.
- **Separate optimization graphs:** Keeps distance and travel-time calculations independent.
- **Input validation:** Rejects invalid vertices, malformed input, and edge weights that Dijkstra's algorithm cannot safely process.
- **Dependency-free tests:** The automated test class runs without an external testing framework.

## Testing

Run the automated graph algorithm tests:

```bash
javac -d out src/onTheRoad/*.java
java -cp out onTheRoad.GraphAlgorithmsTest
```

The tests cover shortest-path selection, path reconstruction, same-vertex routes, unreachable destinations, strong connectivity, edge reversal, invalid vertices, and negative edge weights.