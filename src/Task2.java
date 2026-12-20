import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Scanner;

public class Task2 {
    /** Одно направленное представление дороги в списке соседей. */
    private static class Road {
        final int destination;
        final long length;

        Road(int destination, long length) {
            this.destination = destination;
            this.length = length;
        }
    }

    /** Модель сети дорог: для каждой вершины хранит соседей и длины дорог. */
    private static class RoadGraph {
        private final List<List<Road>> roads;

        RoadGraph(int vertexCount) {
            roads = new ArrayList<>();
            for (int i = 0; i < vertexCount; i++) roads.add(new ArrayList<>());
        }

        int vertexCount() { return roads.size(); }

        void addUndirectedRoad(int a, int b, long length) {
            roads.get(a).add(new Road(b, length));
            roads.get(b).add(new Road(a, length));
        }

        List<Road> roadsFrom(int vertex) {
            return roads.get(vertex);
        }
    }

    /** Дейкстра — алгоритм; RoadGraph — данные, к которым он обращается. */
    private static class Dijkstra {
        private final RoadGraph graph;

        Dijkstra(RoadGraph graph) {
            this.graph = graph;
        }

        long shortestDistance(int start, int target) {
            long[] distance = new long[graph.vertexCount()];
            Arrays.fill(distance, Long.MAX_VALUE);
            distance[start] = 0;
            PriorityQueue<State> nextVertices = new PriorityQueue<>();
            nextVertices.add(new State(start, 0));

            while (!nextVertices.isEmpty()) {
                State current = nextVertices.remove();
                if (current.distance != distance[current.vertex]) continue;
                if (current.vertex == target) return current.distance;

                for (Road road : graph.roadsFrom(current.vertex)) {
                    // Дейкстра рассчитана на неотрицательные веса.
                    if (road.length < 0 || current.distance > Long.MAX_VALUE - road.length) continue;
                    long candidate = current.distance + road.length;
                    if (candidate < distance[road.destination]) {
                        distance[road.destination] = candidate;
                        nextVertices.add(new State(road.destination, candidate));
                    }
                }
            }
            return -1;
        }
    }

    /** Элемент очереди: вершина и известное расстояние до неё. */
    private static class State implements Comparable<State> {
        final int vertex;
        final long distance;

        State(int vertex, long distance) {
            this.vertex = vertex;
            this.distance = distance;
        }

        @Override
        public int compareTo(State other) {
            return Long.compare(distance, other.distance);
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) return;
        int n = scanner.nextInt();
        int m = scanner.nextInt();
        int start = scanner.nextInt();
        int target = scanner.nextInt();

        RoadGraph graph = new RoadGraph(n);
        for (int i = 0; i < m; i++) {
            int a = scanner.nextInt();
            int b = scanner.nextInt();
            long length = scanner.nextLong();
            graph.addUndirectedRoad(a, b, length);
        }

        Dijkstra algorithm = new Dijkstra(graph);
        System.out.println("distance=" + algorithm.shortestDistance(start, target));
    }
}
