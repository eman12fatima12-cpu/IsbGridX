# IsbGridX — Smart City Network Planner

**IsbGridX** is a Java (Eclipse IDE) console application built for the **CS 216L: Data Structures Lab** mini project. It models an Islamabad-inspired city road network (16 locations, 27 two-way roads) as a weighted, undirected graph to help manage locations, check connectivity, plan low-cost fibre optic cabling, dispatch ambulances via the shortest route, and recommend the best site for a new fire station.

## City Graph Diagram
![City Graph](docs/city-graph.png)

*(Upload your graph diagram image as `docs/city-graph.png`)*

## Features (Modules)
1. **Location Directory (Hashing):** Custom string hash function with separate chaining, fast name-to-index lookup during file loading, search/add/delete locations, and hash table display (buckets, collisions, load factor).
2. **City Map (Graph Representation):** Dual storage using an Adjacency List and Adjacency Matrix, add/remove roads, and city statistics (total locations, roads, busiest junction).
3. **Network Check (BFS & DFS):** BFS and DFS traversal from any location, connectivity check (lists separate components if disconnected), and fewest-roads (minimum hop) path between two locations.
4. **Fibre Network Planner (Kruskal & Prim):** Minimum Spanning Tree using Kruskal's algorithm (custom Disjoint Set / Union-Find with accept/reject reasons) and Prim's algorithm (custom Min-Heap). Both produce the exact same total cable length.
5. **Emergency Dispatch (Dijkstra):** Finds the nearest hospital to an emergency location, prints the full route and distance, supports closing a road to recalculate the detour and extra distance, and handles unreachable locations.
6. **Fire Station Planner (Floyd-Warshall):** Computes and displays the all-pairs shortest distance table (`INF` for unreachable pairs), prints the shortest path between any two chosen locations, and recommends the optimal fire station location (minimum eccentricity).

## Project Structure
```text
IsbGridX/
├── src/
│   └── dsa/
│       ├── Main.java
│       ├── CityGraph.java
│       ├── Location.java
│       ├── Edge.java
│       ├── HashTableChaining.java
│       ├── DisjointSet.java
│       └── MinHeap.java
├── data/
│   └── city.txt
├── docs/
│   ├── city-graph.png
│   ├── mod1.png
│   ├── mod2.png
│   ├── mod3.png
│   ├── mod4.png
│   ├── mod5.png
│   └── mod6.png
└── README.md
```

## How to Run (Eclipse IDE)
1. Clone or download this repository and open/import it as a Java Project in **Eclipse IDE**.
2. Verify that `src/` is configured as a Source Folder and `data/city.txt` is located directly inside the project root's `data/` folder.
3. Open `src/dsa/Main.java` and click **Run** (`Ctrl + F11`).
4. Ensure the **Working Directory** in `Run Configurations` is set to the project root so `data/city.txt` loads properly.

## Module Screenshots
* **Module 1 — Location Directory (Hashing):**  
  ![Module 1](docs/mod1.png)
* **Module 2 — City Map (Graph Representation):**  
  ![Module 2](docs/mod2.png)
* **Module 3 — Network Check (BFS & DFS):**  
  ![Module 3](docs/mod3.png)
* **Module 4 — Fibre Network Planner (Kruskal & Prim):**  
  ![Module 4](docs/mod4.png)
* **Module 5 — Emergency Dispatch (Dijkstra):**  
  ![Module 5](docs/mod5.png)
* **Module 6 — Fire Station Planner (Floyd-Warshall):**  
  ![Module 6](docs/mod6.png)

## Time Complexities
| Algorithm / Data Structure | Time Complexity |
| :--- | :--- |
| Hash Table (Separate Chaining) | O(1) average, O(n) worst |
| BFS / DFS | O(V + E) |
| Kruskal's MST (with Disjoint Set) | O(E log E) |
| Prim's MST (with Min-Heap) | O((V + E) log V) |
| Dijkstra's Shortest Path (with Min-Heap) | O((V + E) log V) |
| Floyd-Warshall (All-Pairs Shortest Path) | O(V^3) |

---
**Author:** Eman Fatima  
**Course:** CS 216L — Data Structures Lab (Air University)
