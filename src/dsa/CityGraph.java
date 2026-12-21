package dsa;
import java.io.*;
import java.util.*;

public class CityGraph {
    static final double INF = 1e9;
    ArrayList<Location> locations = new ArrayList<>();
    ArrayList<ArrayList<Edge>> adjList = new ArrayList<>();
    ArrayList<Edge> allEdges = new ArrayList<>();
    HashTableChaining directory = new HashTableChaining(23);

    public void loadFromFile(String path) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(path));
        String firstLine = br.readLine().trim();
        String[] counts = firstLine.split("\\s+");
        int n = Integer.parseInt(counts[0]);
        int m = Integer.parseInt(counts[1]);

        for (int i = 0; i < n; i++) {
            String[] parts = br.readLine().trim().split("\\s+");
            String name = parts[0];
            char type = parts[1].charAt(0);
            addLocationInternal(name, type);
        }

        for (int i = 0; i < m; i++) {
            String[] parts = br.readLine().trim().split("\\s+");
            String from = parts[0];
            String to = parts[1];
            double w = Double.parseDouble(parts[2]);
            Integer u = directory.get(from);
            Integer v = directory.get(to);
            if (u != null && v != null) {
                addRoadInternal(u, v, w);
            }
        }
        br.close();
        System.out.println("Loaded " + n + " locations and " + m + " roads from " + path);
    }

    private void addLocationInternal(String name, char type) {
        int idx = locations.size();
        Location loc = new Location(name, type, idx);
        locations.add(loc);
        adjList.add(new ArrayList<>());
        directory.insert(name, idx);
    }

    private void addRoadInternal(int u, int v, double w) {
        Edge e1 = new Edge(u, v, w);
        Edge e2 = new Edge(v, u, w);
        adjList.get(u).add(e1);
        adjList.get(v).add(e2);
        allEdges.add(e1);
    }

    // --- MODULE 1 ---
    public void searchLocation(String name) {
        Integer idx = directory.get(name);
        if (idx == null || !locations.get(idx).active) {
            System.out.println("Location not found: " + name);
            return;
        }
        Location loc = locations.get(idx);
        System.out.println("Name: " + loc.name + " | Type: " + loc.getTypeLabel() + " | Index: " + idx);
        System.out.println("Connected roads:");
        for (Edge e : adjList.get(idx)) {
            if (!e.closed && locations.get(e.v).active) {
                System.out.printf("  -> %s (%.1f km)%n", locations.get(e.v).name, e.weight);
            }
        }
    }

    public void addLocation(String name, char type) {
        if (directory.get(name) != null) {
            System.out.println("Location already exists!");
            return;
        }
        addLocationInternal(name, type);
        System.out.println("Added location: " + name);
    }

    public void deleteLocation(String name) {
        Integer idx = directory.get(name);
        if (idx == null || !locations.get(idx).active) {
            System.out.println("Location not found!");
            return;
        }
        locations.get(idx).active = false;
        directory.remove(name);
        // Remove connected edges
        adjList.get(idx).clear();
        for (ArrayList<Edge> list : adjList) {
            list.removeIf(e -> e.v == idx);
        }
        allEdges.removeIf(e -> e.u == idx || e.v == idx);
        System.out.println("Deleted location: " + name);
    }

    // --- MODULE 2 ---
    public void displayAdjList() {
        System.out.println("\n--- Adjacency List ---");
        for (int i = 0; i < locations.size(); i++) {
            if (!locations.get(i).active) continue;
            System.out.print(locations.get(i).name + ": ");
            for (Edge e : adjList.get(i)) {
                if (!e.closed && locations.get(e.v).active) {
                    System.out.printf("[%s, %.1f km] ", locations.get(e.v).name, e.weight);
                }
            }
            System.out.println();
        }
    }

    public void displayAdjMatrix() {
        int n = locations.size();
        double[][] mat = new double[n][n];
        for (int i = 0; i < n; i++) Arrays.fill(mat[i], 0);
        for (Edge e : allEdges) {
            if (!e.closed && locations.get(e.u).active && locations.get(e.v).active) {
                mat[e.u][e.v] = e.weight;
                mat[e.v][e.u] = e.weight;
            }
        }
        System.out.println("\n--- Adjacency Matrix (km) ---");
        System.out.print("          ");
        for (int i = 0; i < n; i++) {
            if (locations.get(i).active)
                System.out.printf("%6s", locations.get(i).name.substring(0, Math.min(5, locations.get(i).name.length())));
        }
        System.out.println();
        for (int i = 0; i < n; i++) {
            if (!locations.get(i).active) continue;
            System.out.printf("%10s", locations.get(i).name.substring(0, Math.min(9, locations.get(i).name.length())));
            for (int j = 0; j < n; j++) {
                if (!locations.get(j).active) continue;
                System.out.printf("%6.1f", mat[i][j]);
            }
            System.out.println();
        }
    }

    public void addRoad(String from, String to, double w) {
        Integer u = directory.get(from);
        Integer v = directory.get(to);
        if (u == null || v == null || !locations.get(u).active || !locations.get(v).active) {
            System.out.println("One or both locations not found!");
            return;
        }
        addRoadInternal(u, v, w);
        System.out.println("Road added between " + from + " and " + to + " (" + w + " km)");
    }

    public void removeRoad(String from, String to) {
        Integer u = directory.get(from);
        Integer v = directory.get(to);
        if (u == null || v == null) {
            System.out.println("Locations not found!");
            return;
        }
        adjList.get(u).removeIf(e -> e.v == v);
        adjList.get(v).removeIf(e -> e.v == u);
        allEdges.removeIf(e -> (e.u == u && e.v == v) || (e.u == v && e.v == u));
        System.out.println("Road removed between " + from + " and " + to);
    }

    public void showStats() {
        int activeLocs = 0, maxDeg = -1;
        String busiest = "None";
        for (int i = 0; i < locations.size(); i++) {
            if (!locations.get(i).active) continue;
            activeLocs++;
            int deg = 0;
            for (Edge e : adjList.get(i)) {
                if (!e.closed && locations.get(e.v).active) deg++;
            }
            if (deg > maxDeg) {
                maxDeg = deg;
                busiest = locations.get(i).name;
            }
        }
        int activeRoads = 0;
        for (Edge e : allEdges) {
            if (!e.closed && locations.get(e.u).active && locations.get(e.v).active) activeRoads++;
        }
        System.out.println("Active Locations: " + activeLocs);
        System.out.println("Active Roads: " + activeRoads);
        System.out.println("Busiest Junction: " + busiest + " (" + maxDeg + " roads)");
    }

    // --- MODULE 3 ---
    public void bfs(String startName) {
        Integer start = directory.get(startName);
        if (start == null || !locations.get(start).active) {
            System.out.println("Invalid start location!");
            return;
        }
        boolean[] visited = new boolean[locations.size()];
        Queue<Integer> q = new LinkedList<>();
        visited[start] = true;
        q.add(start);
        System.out.print("BFS Order: ");
        while (!q.isEmpty()) {
            int u = q.poll();
            System.out.print(locations.get(u).name + " ");
            for (Edge e : adjList.get(u)) {
                if (!e.closed && locations.get(e.v).active && !visited[e.v]) {
                    visited[e.v] = true;
                    q.add(e.v);
                }
            }
        }
        System.out.println();
    }

    public void dfs(String startName) {
        Integer start = directory.get(startName);
        if (start == null || !locations.get(start).active) {
            System.out.println("Invalid start location!");
            return;
        }
        boolean[] visited = new boolean[locations.size()];
        System.out.print("DFS Order: ");
        dfsUtil(start, visited);
        System.out.println();
    }

    private void dfsUtil(int u, boolean[] visited) {
        visited[u] = true;
        System.out.print(locations.get(u).name + " ");
        for (Edge e : adjList.get(u)) {
            if (!e.closed && locations.get(e.v).active && !visited[e.v]) {
                dfsUtil(e.v, visited);
            }
        }
    }

    public void checkConnectivity() {
        boolean[] visited = new boolean[locations.size()];
        int components = 0;
        for (int i = 0; i < locations.size(); i++) {
            if (locations.get(i).active && !visited[i]) {
                components++;
                System.out.print("Area " + components + ": ");
                dfsUtil(i, visited);
                System.out.println();
            }
        }
        if (components == 1) {
            System.out.println("Result: The whole city is CONNECTED.");
        } else {
            System.out.println("Result: The city is DISCONNECTED into " + components + " separate areas.");
        }
    }

    public void fewestRoads(String srcName, String destName) {
        Integer src = directory.get(srcName);
        Integer dest = directory.get(destName);
        if (src == null || dest == null || !locations.get(src).active || !locations.get(dest).active) {
            System.out.println("Invalid locations!");
            return;
        }
        int n = locations.size();
        int[] dist = new int[n];
        int[] parent = new int[n];
        Arrays.fill(dist, -1);
        Arrays.fill(parent, -1);
        Queue<Integer> q = new LinkedList<>();
        dist[src] = 0;
        q.add(src);
        while (!q.isEmpty()) {
            int u = q.poll();
            if (u == dest) break;
            for (Edge e : adjList.get(u)) {
                if (!e.closed && locations.get(e.v).active && dist[e.v] == -1) {
                    dist[e.v] = dist[u] + 1;
                    parent[e.v] = u;
                    q.add(e.v);
                }
            }
        }
        if (dist[dest] == -1) {
            System.out.println("No path exists between " + srcName + " and " + destName);
            return;
        }
        System.out.print("Fewest roads (" + dist[dest] + "): ");
        printPath(parent, dest);
        System.out.println();
    }

    private void printPath(int[] parent, int v) {
        if (v == -1) return;
        if (parent[v] != -1) {
            printPath(parent, parent[v]);
            System.out.print(" -> ");
        }
        System.out.print(locations.get(v).name);
    }

    // --- MODULE 4 ---
    public void kruskalMST() {
        System.out.println("\n--- Kruskal's Algorithm (Disjoint Set) ---");
        ArrayList<Edge> sorted = new ArrayList<>();
        for (Edge e : allEdges) {
            if (!e.closed && locations.get(e.u).active && locations.get(e.v).active) {
                sorted.add(e);
            }
        }
        Collections.sort(sorted);
        DisjointSet dsu = new DisjointSet(locations.size());
        double total = 0;
        ArrayList<Edge> mst = new ArrayList<>();

        for (Edge e : sorted) {
            String nameU = locations.get(e.u).name;
            String nameV = locations.get(e.v).name;
            if (dsu.union(e.u, e.v)) {
                System.out.printf("ACCEPTED: %s - %s (%.1f km) | Connects two components%n", nameU, nameV, e.weight);
                mst.add(e);
                total += e.weight;
            } else {
                System.out.printf("REJECTED: %s - %s (%.1f km) | Creates a cycle%n", nameU, nameV, e.weight);
            }
        }
        System.out.printf("Kruskal Total Cable Length: %.1f km%n", total);
    }

    public void primMST(String startName) {
        System.out.println("\n--- Prim's Algorithm (Custom Min-Heap) ---");
        Integer start = directory.get(startName);
        if (start == null || !locations.get(start).active) {
            System.out.println("Invalid central office location!");
            return;
        }
        int n = locations.size();
        boolean[] inMST = new boolean[n];
        MinHeap pq = new MinHeap();
        pq.push(new MinHeap.HeapNode(start, -1, 0.0));
        double total = 0;

        while (!pq.isEmpty()) {
            MinHeap.HeapNode node = pq.pop();
            int u = node.vertex;
            if (inMST[u]) continue;
            inMST[u] = true;
            if (node.parent != -1) {
                System.out.printf("SELECTED: %s - %s (%.1f km)%n",
                        locations.get(node.parent).name, locations.get(u).name, node.key);
                total += node.key;
            }
            for (Edge e : adjList.get(u)) {
                if (!e.closed && locations.get(e.v).active && !inMST[e.v]) {
                    pq.push(new MinHeap.HeapNode(e.v, u, e.weight));
                }
            }
        }
        System.out.printf("Prim Total Cable Length: %.1f km%n", total);
    }

    // --- MODULE 5 ---
    public double emergencyDispatch(String targetName) {
        Integer target = directory.get(targetName);
        if (target == null || !locations.get(target).active) {
            System.out.println("Location not found!");
            return -1;
        }
        int n = locations.size();
        double[] dist = new double[n];
        int[] parent = new int[n];
        Arrays.fill(dist, INF);
        Arrays.fill(parent, -1);

        MinHeap pq = new MinHeap();
        // Multi-source Dijkstra from all active hospitals
        for (int i = 0; i < n; i++) {
            if (locations.get(i).active && locations.get(i).type == 'H') {
                dist[i] = 0;
                pq.push(new MinHeap.HeapNode(i, -1, 0.0));
            }
        }
        while (!pq.isEmpty()) {
            MinHeap.HeapNode curr = pq.pop();
            int u = curr.vertex;
            if (curr.key > dist[u]) continue;
            for (Edge e : adjList.get(u)) {
                if (!e.closed && locations.get(e.v).active) {
                    if (dist[u] + e.weight < dist[e.v]) {
                        dist[e.v] = dist[u] + e.weight;
                        parent[e.v] = u;
                        pq.push(new MinHeap.HeapNode(e.v, u, dist[e.v]));
                    }
                }
            }
        }
        if (dist[target] >= INF) {
            System.out.println("ALERT: " + targetName + " cannot be reached from any hospital!");
            return -1;
        }
        System.out.print("Ambulance Route: ");
        printPath(parent, target);
        System.out.printf(" : %.1f km%n", dist[target]);
        return dist[target];
    }

    public boolean setRoadClosed(String from, String to, boolean closed) {
        Integer u = directory.get(from);
        Integer v = directory.get(to);
        if (u == null || v == null) return false;
        boolean found = false;
        for (Edge e : adjList.get(u)) if (e.v == v) { e.closed = closed; found = true; }
        for (Edge e : adjList.get(v)) if (e.v == u) { e.closed = closed; found = true; }
        for (Edge e : allEdges) {
            if ((e.u == u && e.v == v) || (e.u == v && e.v == u)) e.closed = closed;
        }
        return found;
    }

    // --- MODULE 6 ---
    public void floydWarshall(String srcName, String destName) {
        int n = locations.size();
        double[][] dist = new double[n][n];
        int[][] next = new int[n][n];
        for (int i = 0; i < n; i++) {
            Arrays.fill(dist[i], INF);
            Arrays.fill(next[i], -1);
            if (locations.get(i).active) dist[i][i] = 0;
        }
        for (Edge e : allEdges) {
            if (!e.closed && locations.get(e.u).active && locations.get(e.v).active) {
                dist[e.u][e.v] = e.weight;
                dist[e.v][e.u] = e.weight;
                next[e.u][e.v] = e.v;
                next[e.v][e.u] = e.u;
            }
        }
        for (int k = 0; k < n; k++) {
            if (!locations.get(k).active) continue;
            for (int i = 0; i < n; i++) {
                if (!locations.get(i).active) continue;
                for (int j = 0; j < n; j++) {
                    if (!locations.get(j).active) continue;
                    if (dist[i][k] + dist[k][j] < dist[i][j]) {
                        dist[i][j] = dist[i][k] + dist[k][j];
                        next[i][j] = next[i][k];
                    }
                }
            }
        }

        System.out.println("\n--- All-Pairs Shortest Distance Table (Floyd-Warshall) ---");
        System.out.print("          ");
        for (int i = 0; i < n; i++) {
            if (locations.get(i).active)
                System.out.printf("%6s", locations.get(i).name.substring(0, Math.min(5, locations.get(i).name.length())));
        }
        System.out.println();
        for (int i = 0; i < n; i++) {
            if (!locations.get(i).active) continue;
            System.out.printf("%10s", locations.get(i).name.substring(0, Math.min(9, locations.get(i).name.length())));
            for (int j = 0; j < n; j++) {
                if (!locations.get(j).active) continue;
                if (dist[i][j] >= INF) System.out.printf("%6s", "INF");
                else System.out.printf("%6.1f", dist[i][j]);
            }
            System.out.println();
        }

        // Best Fire Station location (minimum eccentricity)
        double bestEcc = INF;
        String bestLoc = "None";
        for (int i = 0; i < n; i++) {
            if (!locations.get(i).active) continue;
            double maxDist = 0;
            for (int j = 0; j < n; j++) {
                if (!locations.get(j).active) continue;
                if (dist[i][j] > maxDist) maxDist = dist[i][j];
            }
            if (maxDist < bestEcc) {
                bestEcc = maxDist;
                bestLoc = locations.get(i).name;
            }
        }
        System.out.printf("%nRecommended Fire Station Location: %s (Farthest distance: %.1f km)%n", bestLoc, bestEcc);

        if (srcName != null && destName != null) {
            Integer u = directory.get(srcName);
            Integer v = directory.get(destName);
            if (u == null || v == null || next[u][v] == -1) {
                System.out.println("No route between " + srcName + " and " + destName);
            } else {
                System.out.print("Shortest Path: " + locations.get(u).name);
                int curr = u;
                while (curr != v) {
                    curr = next[curr][v];
                    System.out.print(" -> " + locations.get(curr).name);
                }
                System.out.printf(" (%.1f km)%n", dist[u][v]);
            }
        }
    }
}