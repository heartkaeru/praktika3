import java.util.ArrayDeque;
import java.util.Scanner;

public class Task1 {
    private static class GridGraph {
        private final String[] cells;
        private final int height;
        private final int width;

        GridGraph(String[] cells) {
            this.cells = cells.clone();
            this.height = cells.length;
            this.width = cells[0].length();
        }

        int size() {
            return height * width;
        }

        boolean contains(int row, int col) {
            return row >= 0 && row < height && col >= 0 && col < width;
        }

        boolean isFree(int cell) {
            int row = cell / width;
            int col = cell % width;
            return cells[row].charAt(col) == '.';
        }

        int rowOf(int cell) { return cell / width; }
        int colOf(int cell) { return cell % width; }
        int cellAt(int row, int col) { return row * width + col; }

        int neighbor(int cell, int direction) {
            int row = rowOf(cell);
            int col = colOf(cell);
            if (direction == 0) row--;
            else if (direction == 1) row++;
            else if (direction == 2) col--;
            else col++;
            return contains(row, col) ? cellAt(row, col) : -1;
        }
    }


    private static class GridSearch {
        private final GridGraph graph;

        GridSearch(GridGraph graph) {
            this.graph = graph;
        }

        SearchResult depthFirst(int start, int target) {
            return search(start, target, false);
        }

        SearchResult breadthFirst(int start, int target) {
            return search(start, target, true);
        }

        private SearchResult search(int start, int target, boolean breadthFirst) {
            boolean[] visited = new boolean[graph.size()];
            ArrayDeque<Integer> frontier = new ArrayDeque<>();
            frontier.addLast(start);
            visited[start] = true;
            int count = 0;

            while (!frontier.isEmpty()) {
                int current = breadthFirst ? frontier.removeFirst() : frontier.removeLast();
                count++;
                for (int direction = 0; direction < 4; direction++) {
                    int next = graph.neighbor(current, direction);
                    if (next != -1 && graph.isFree(next) && !visited[next]) {
                        visited[next] = true;
                        frontier.addLast(next);
                    }
                }
            }
            return new SearchResult(count, visited[target]);
        }
    }

    private static class SearchResult {
        final int visitedCount;
        final boolean targetReached;

        SearchResult(int visitedCount, boolean targetReached) {
            this.visitedCount = visitedCount;
            this.targetReached = targetReached;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) return;
        int height = scanner.nextInt();
        int width = scanner.nextInt();
        if (height <= 0 || width <= 0) {
            System.out.println("NO 0 0");
            return;
        }

        String[] cells = new String[height];
        for (int row = 0; row < height; row++) {
            cells[row] = scanner.next();
            if (cells[row].length() != width) {
                System.out.println("NO 0 0");
                return;
            }
        }
        int startRow = scanner.nextInt();
        int startCol = scanner.nextInt();
        int targetRow = scanner.nextInt();
        int targetCol = scanner.nextInt();

        GridGraph graph = new GridGraph(cells);
        if (!graph.contains(startRow, startCol) || !graph.contains(targetRow, targetCol)) {
            System.out.println("NO 0 0");
            return;
        }
        int start = graph.cellAt(startRow, startCol);
        int target = graph.cellAt(targetRow, targetCol);
        if (!graph.isFree(start) || !graph.isFree(target)) {
            System.out.println("NO 0 0");
            return;
        }

        GridSearch search = new GridSearch(graph);
        SearchResult stackResult = search.depthFirst(start, target);
        if (!stackResult.targetReached) {
            System.out.println("NO 0 0");
            return;
        }
        SearchResult queueResult = search.breadthFirst(start, target);
        System.out.println("YES " + stackResult.visitedCount + " " + queueResult.visitedCount);
    }
}
