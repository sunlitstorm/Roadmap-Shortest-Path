# Roadmap: Shortest Path Navigation Engine

A Java-based navigation engine that models road networks as weighted directed graphs and calculates optimal routes based on distance or estimated driving time.

## Overview

Roadmap represents intersections and road locations as vertices and roads connecting them as weighted directed edges. Given a map and a set of trip requests, the engine finds the most efficient route between locations.

The project explores how graph algorithms can solve practical navigation problems.

## Features

- Models road networks using weighted directed graphs.
- Calculates shortest routes by distance.
- Calculates fastest routes by estimated driving time.
- Supports multiple trip requests from an input file.
- Checks whether a road network is strongly connected.
- Reconstructs and displays the sequence of locations along each route.

## Algorithms and Data Structures

| Algorithm / Structure | Purpose |
|---|---|
| Breadth-First Search (BFS) | Traverses the graph to check reachability |
| Edge Reversal | Reverses directed edges |
| Strong Connectivity | Checks whether every vertex is reachable from every other vertex |
| Dijkstra's Algorithm | Finds shortest paths using non-negative edge weights |
| Indexed Min Priority Queue | Efficiently selects the next vertex with the smallest tentative distance |
| Weighted Directed Graph | Represents intersections and road connections |

## Project Structure

```text
Roadmap-Shortest-Path/
├── data/
│   └── sample.txt
├── src/
│   └── onTheRoad/
│       ├── Bag.java
│       ├── DirectedEdge.java
│       ├── EdgeWeightedDigraph.java
│       ├── FileParser.java
│       ├── GraphAlgorithms.java
│       ├── IndexMinPQ.java
│       ├── Optimizer.java
│       ├── Segment.java
│       ├── TestGraphs.java
│       └── TripRequest.java
├── .gitignore
└── README.md
```

## Getting Started

### Requirements

- Java Development Kit (JDK)
- Terminal or another command-line environment

### Compile

From the project root, run:

```bash
javac -d out src/onTheRoad/*.java
```

### Run

Run the navigation engine with the sample input file:

```bash
java -cp out onTheRoad.Optimizer data/sample.txt
```

## Example Output

For the included sample map, the engine calculates routes such as:

```text
Shortest distance from 1st St & 101st Ave to 3rd St & 103rd Ave is

 Begin at 1st St & 101st Ave
 Continue to Freeway South @ 101st Ave (0.06 miles)
 Continue to Freeway South @ 102nd Ave (2.75 miles)
 Continue to Freeway South @ 103rd Ave (3.2 miles)
 Continue to 3rd St & 103rd Ave (0.08 miles)

Total distance: 6.09 miles
```

The engine also supports fastest-route calculations using estimated travel times.

## Future Improvements

- Interactive map visualization of calculated routes.
- A web-based interface for entering trip requests.
- Visual representation of graph traversal and shortest-pat` algorithms.
- Expanded testing with larger road networks.

## Technologies

Java · Graph Algorithms · Data Structures · Dijkstra's Algorithm