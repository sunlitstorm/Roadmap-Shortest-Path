# Roadmap: Shortest Path Navigation Engine

A Java-based navigation engine that models road networks as weighted directed graphs and calculates optimal routes based on distance or estimated driving time.

The project implements graph algorithms and data structures to analyze road networks, validate connectivity, and process multiple route requests.

## Features

- **Shortest-distance routing:** Finds routes with the lowest total distance.
- **Shortest-time routing:** Calculates travel time using road distance and speed.
- **Graph connectivity analysis:** Checks whether every location is reachable from every other location.
- **Path reconstruction:** Reconstructs and displays optimal routes between locations.
- **Input validation:** Handles invalid locations, malformed trip requests, and invalid road data.
- **Multiple trip requests:** Processes multiple routing requests from a single input file.

## Algorithms and Data Structures

| Component | Purpose |
|---|---|
| Breadth-First Search | Traverses the graph and checks reachability |
| Graph Reversal | Reverses directed edges for connectivity analysis |
| Strong Connectivity | Determines whether the entire network is strongly connected |
| Dijkstra's Algorithm | Finds minimum-weight paths |
| Indexed Min Priority Queue | Efficiently selects the next vertex during Dijkstra's algorithm |
| Weighted Directed Graph | Represents locations and road segments |

## Project Structure

```text
Roadmap-Shortest-Path/
├── data/
│   └── sample.txt
├── docs/
│   ├── ARCHITECTURE.md
│   ├── BENCHMARKS.md
│   └── sample-output.txt
├── src/
│   └── onTheRoad/
│       ├── Bag.java
│       ├── DirectedEdge.java
│       ├── EdgeWeightedDigraph.java
│       ├── FileParser.java
│       ├── GraphAlgorithms.java
│       ├── GraphAlgorithmsBenchmark.java
│       ├── GraphAlgorithmsTest.java
│       ├── IndexMinPQ.java
│       ├── Optimizer.java
│       ├── Segment.java
│       ├── TestGraphs.java
│       └── TripRequest.java
├── .gitignore
└── README.md
```

## Requirements

- Java Development Kit (JDK)
- Terminal or Java IDE

## Getting Started

Clone the repository:

```bash
git clone https://github.com/sunlitstorm/Roadmap-Shortest-Path.git
cd Roadmap-Shortest-Path
```

Compile the source files:

```bash
javac -d out src/onTheRoad/*.java
```

Run the optimizer with the sample dataset:

```bash
java -cp out onTheRoad.Optimizer data/sample.txt
```

Run the graph algorithm demonstration:

```bash
java -cp out onTheRoad.TestGraphs
```

## Input File Format

The optimizer reads three sections from a text file: locations, road segments, and trip requests.

Lines beginning with `#` are treated as comments and ignored.

### 1. Locations

Specify the number of locations, followed by one location name per line.

Locations receive integer indices starting at `0`, based on their order in the file.

### 2. Road Segments

Specify the number of road segments, followed by one segment per line.

Each segment contains four values:

```text
start_vertex end_vertex distance speed
```

- `start_vertex`: Starting location index.
- `end_vertex`: Destination location index.
- `distance`: Segment length in miles.
- `speed`: Travel speed in miles per hour.

Edges are directed. Two-way roads must be represented by separate edges in both directions.

### 3. Trip Requests

Specify the number of trips, followed by one request per line.

Each request contains:

```text
start_vertex end_vertex optimization
```

- `start_vertex`: Starting location index.
- `end_vertex`: Destination location index.
- `optimization`: `D` for shortest distance or `T` for shortest travel time.

The optimizer processes each request and displays the selected route and its total cost.

## Running the Tests

Compile the project:

```bash
javac -d out src/onTheRoad/*.java
```

Run the automated graph algorithm tests:

```bash
java -cp out onTheRoad.GraphAlgorithmsTest
```

A successful run prints:

```text
All GraphAlgorithms tests passed.
```

The tests cover shortest-path calculation, source-to-source paths, unreachable destinations, strong connectivity, edge reversal, invalid vertices, and negative edge weights.

## Running the Benchmark

Compile the project:

```bash
javac -d out src/onTheRoad/*.java
```

Run the Dijkstra performance benchmark:

```bash
java -cp out onTheRoad.GraphAlgorithmsBenchmark
```

The benchmark generates reproducible weighted directed graphs of increasing sizes, performs warm-up runs, and measures the median execution time across multiple runs.

Graph construction is excluded from the timed section. The measurements include graph validation and shortest-path computation.

See [Benchmark Results](docs/BENCHMARKS.md) for the benchmark methodology, measured runtimes, and performance analysis.

## Sample Output

The sample dataset contains 15 locations, 40 directed road segments, and 4 trip requests.

Example:

```text
Shortest distance from 1st St & 101st Ave to 3rd St & 103rd Ave is

Begin at 1st St & 101st Ave
Continue to Freeway South @ 101st Ave (0.06 miles)
Continue to Freeway South @ 102nd Ave (2.75 miles)
Continue to Freeway South @ 103rd Ave (3.2 miles)
Continue to 3rd St & 103rd Ave (0.08 miles)

Total distance: 6.09 miles
```

See [Sample Output](docs/sample-output.txt) for the complete output.

## Documentation

- [Architecture and Design](docs/ARCHITECTURE.md): Explains the system architecture, class responsibilities, graph representation, algorithm implementation, and design decisions.
- [Benchmark Results](docs/BENCHMARKS.md): Describes the benchmark methodology and performance measurements.
- [Sample Output](docs/sample-output.txt): Contains the complete output from the sample dataset.


## Practical Applications

This navigation engine can model road networks for applications such as:

- **Campus navigation:** Finding efficient routes between buildings and campus roads.
- **Delivery routing:** Identifying distance-efficient or time-efficient routes between delivery locations.
- **Local road networks:** Modeling intersections, one-way streets, and highway access points.

The included `data/sample.txt` file uses a synthetic road network with intersections, freeway access points, road distances, and speed estimates. It demonstrates how the engine handles different route choices without relying on a live mapping service or real-time traffic data.

## Design Considerations

The project separates graph representation, input parsing, routing algorithms, and application execution into distinct classes.

- **Graph representation:** Locations are represented as vertices, while road segments are represented as weighted directed edges.
- **Separate optimization weights:** Distance-based routing uses road distance as its edge weight. Time-based routing uses distance divided by speed.
- **Shortest-path computation:** Dijkstra's algorithm uses an indexed minimum priority queue to efficiently select the next vertex with the smallest known distance.
- **Connectivity validation:** Strong connectivity is checked using breadth-first search on both the original graph and its reversed graph.
- **Input validation:** Parsing and model classes validate input before routing begins, helping prevent malformed data from entering the graph.
- **Path reconstruction:** Predecessor information is used to reconstruct the selected route and calculate its total cost.

For a more detailed explanation of the system and algorithm flow, see [Architecture and Design](docs/ARCHITECTURE.md).