# Performance Benchmarks

## Overview

This document records the performance of the Roadmap shortest-path implementation using Dijkstra's algorithm and an indexed minimum priority queue.

## Benchmark Methodology

The benchmark generates reproducible weighted directed graphs with increasing numbers of vertices.

Each vertex has:
- One edge connecting it to the next vertex.
- Three additional randomly generated outgoing edges.

Edge weights are finite, positive values. A fixed random seed makes graph generation reproducible.

For each graph size:
- The graph is constructed before timing begins.
- Dijkstra's algorithm runs three warm-up iterations.
- Seven measured iterations are performed.
- The median runtime is reported.

Graph construction is excluded from the measured runtime. The measurement includes Dijkstra's graph validation and shortest-path computation.

## Results

| Vertices | Edges | Median Runtime |
|---:|---:|---:|
| 1,000 | 4,000 | 4.762 ms |
| 5,000 | 20,000 | 6.519 ms |
| 10,000 | 40,000 | 8.879 ms |

## Analysis

The benchmark shows that runtime increases as the graph grows, but not proportionally to the number of vertices in these measurements.

Increasing the graph size from 1,000 to 10,000 vertices, and from 4,000 to 40,000 edges, increased median runtime from 4.762 ms to 8.879 ms.

This is consistent with the expected efficiency of Dijkstra's algorithm when implemented with an indexed minimum priority queue.

The results are specific to the machine and Java runtime used during testing. They should be treated as an observed benchmark rather than a universal performance guarantee.

## Reproducing the Benchmark

Compile the project:

```bash
javac -d out src/onTheRoad/*.java
```

Run the benchmark:

```bash
java -cp out onTheRoad.GraphAlgorithmsBenchmark
```

The benchmark uses a fixed random seed and prints the vertex count, edge count, and median runtime for each graph size.