package dsa;
import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        CityGraph city = new CityGraph();
        try {
            city.loadFromFile("data/city.txt");
        } catch (IOException e) {
            System.out.println("Error loading data/city.txt: " + e.getMessage());
            return;
        }

        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n========================================");
            System.out.println("   IsbGridX - Smart City Network Planner");
            System.out.println("========================================");
            System.out.println("1. Location Directory (Hashing)");
            System.out.println("2. City Map (Graph Representation)");
            System.out.println("3. Network Check (BFS & DFS)");
            System.out.println("4. Fibre Network Planner (Kruskal & Prim)");
            System.out.println("5. Emergency Dispatch (Dijkstra)");
            System.out.println("6. Fire Station Planner (Floyd-Warshall)");
            System.out.println("0. Exit");
            System.out.print("Choose module: ");
            int choice = sc.nextInt();
            sc.nextLine();

            if (choice == 0) {
                System.out.println("Exiting IsbGridX...");
                break;
            }

            switch (choice) {
                case 1:
                    System.out.println("a) Search Location  b) Add Location  c) Delete Location  d) Display Hash Table");
                    String m1 = sc.nextLine().trim();
                    if (m1.equalsIgnoreCase("a")) {
                        System.out.print("Enter location name: ");
                        city.searchLocation(sc.nextLine().trim());
                    } else if (m1.equalsIgnoreCase("b")) {
                        System.out.print("Name: ");
                        String name = sc.nextLine().trim();
                        System.out.print("Type (H/N): ");
                        char t = sc.nextLine().trim().charAt(0);
                        city.addLocation(name, t);
                    } else if (m1.equalsIgnoreCase("c")) {
                        System.out.print("Name to delete: ");
                        city.deleteLocation(sc.nextLine().trim());
                    } else if (m1.equalsIgnoreCase("d")) {
                        city.directory.display();
                    }
                    break;

                case 2:
                    System.out.println("a) Adjacency List  b) Adjacency Matrix  c) Add Road  d) Remove Road  e) Stats");
                    String m2 = sc.nextLine().trim();
                    if (m2.equalsIgnoreCase("a")) city.displayAdjList();
                    else if (m2.equalsIgnoreCase("b")) city.displayAdjMatrix();
                    else if (m2.equalsIgnoreCase("c")) {
                        System.out.print("From: "); String u = sc.nextLine().trim();
                        System.out.print("To: "); String v = sc.nextLine().trim();
                        System.out.print("Distance (km): "); double w = sc.nextDouble(); sc.nextLine();
                        city.addRoad(u, v, w);
                    } else if (m2.equalsIgnoreCase("d")) {
                        System.out.print("From: "); String u = sc.nextLine().trim();
                        System.out.print("To: "); String v = sc.nextLine().trim();
                        city.removeRoad(u, v);
                    } else if (m2.equalsIgnoreCase("e")) city.showStats();
                    break;

                case 3:
                    System.out.print("Start location for BFS/DFS: ");
                    String start = sc.nextLine().trim();
                    city.bfs(start);
                    city.dfs(start);
                    city.checkConnectivity();
                    System.out.print("Fewest roads - Source: "); String s = sc.nextLine().trim();
                    System.out.print("Fewest roads - Destination: "); String d = sc.nextLine().trim();
                    city.fewestRoads(s, d);
                    break;

                case 4:
                    city.kruskalMST();
                    System.out.print("Enter central office for Prim's: ");
                    city.primMST(sc.nextLine().trim());
                    break;

                case 5:
                    System.out.print("Enter emergency location: ");
                    String em = sc.nextLine().trim();
                    double initial = city.emergencyDispatch(em);
                    if (initial >= 0) {
                        System.out.print("Close a road? (y/n): ");
                        if (sc.nextLine().trim().equalsIgnoreCase("y")) {
                            System.out.print("From: "); String u = sc.nextLine().trim();
                            System.out.print("To: "); String v = sc.nextLine().trim();
                            if (city.setRoadClosed(u, v, true)) {
                                double after = city.emergencyDispatch(em);
                                if (after >= 0) {
                                    System.out.printf("Route is %.1f km longer.%n", (after - initial));
                                }
                                city.setRoadClosed(u, v, false);
                            } else {
                                System.out.println("Road not found!");
                            }
                        }
                    }
                    break;

                case 6:
                    System.out.print("Shortest path - From (or press Enter to skip): ");
                    String p1 = sc.nextLine().trim();
                    String p2 = null;
                    if (!p1.isEmpty()) {
                        System.out.print("To: ");
                        p2 = sc.nextLine().trim();
                    }
                    city.floydWarshall(p1.isEmpty() ? null : p1, p2);
                    break;

                default:
                    System.out.println("Invalid option!");
            }
        }
        sc.close();
    }
}