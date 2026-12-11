# Roadmap: Shortest Path Navigation Engine

A Java-based navigation engine that models road networks as weighted directed graphs and calculates optimal routes based on distance or estimated driving time.

The project implements graph algorithms and data structures to analyze road networks, validate connectivity, and process multiple route requests.

## Features

- **Shortest-distance routing:** Finds the route with the lowest total distance.
- **Shortest-time routing:** Calculates travel time using road distance and speed.
- **Graph connectivity analysis:** Checks whether every location is reachable from every other location.
- **Path reconstruction:** Reconstructs and displays the optimal route between two locations.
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
|       ├── GraphAlgorithmsTest.java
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

Lines beginning with `#` are comments and are ignored.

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

## Design Considerations

The project separates graph representation,