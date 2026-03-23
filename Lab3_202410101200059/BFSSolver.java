package Lab3_202410101200059;


import Lab3_202410101200059.SnakesAndLaddersBoard;

import java.util.*;

/**
 * BFS-based solver to find the MINIMUM number of dice rolls
 * needed to travel from square 1 to the final square (boardSize).
 *
 * WHY BFS?
 * - The board is a directed UNWEIGHTED graph (every roll costs exactly 1 turn)
 * - BFS explores nodes level by level (level = number of rolls)
 * - The FIRST TIME BFS reaches destination = MINIMUM rolls guaranteed
 * - DFS would NOT guarantee shortest path
 * - Dijkstra would work but is overkill for equal-weight edges
 *
 * Time Complexity:  O(boardSize × 6) = O(N)
 * Space Complexity: O(N) for visited array + queue
 */
public class BFSSolver {

    /**
     * Finds minimum dice rolls from square 1 to square boardSize.
     *
     * @param board the configured game board
     * @return Optional<Integer> minimum rolls, or empty if unreachable
     */
    public Optional<Integer> findMinimumRolls(SnakesAndLaddersBoard board) {

        int boardSize = board.getBoardSize();
        int start     = 1;
        int end       = boardSize;

        // Edge case: board of size 1 — already at destination!
        if (start == end) return Optional.of(0);

        // visited[i] = true means we've already explored square i
        // CRITICAL: Mark visited BEFORE adding to queue
        // WHY? If we mark after polling, the same square can be added multiple times
        //      → exponential blowup → possibly infinite loop!
        boolean[] visited = new boolean[boardSize + 1];

        // Queue stores: int[] { squareNumber, rollsSoFar }
        Queue<int[]> queue = new LinkedList<>();

        // Seed BFS with starting position
        queue.offer(new int[]{start, 0});
        visited[start] = true;

        System.out.println("=== BFS Starting ===");
        System.out.println("Start: Square " + start + " | Goal: Square " + end);

        while (!queue.isEmpty()) {
            int[] current = queue.poll();
            int square    = current[0];
            int rolls     = current[1];

            // Explore all 6 dice rolls from current square
            for (int nextSquare : board.getPossibleMoves(square)) {

                if (!visited[nextSquare]) {
                    visited[nextSquare] = true;

                    // Check if we reached the destination
                    if (nextSquare == end) {
                        System.out.println("=== Destination Reached! ===");
                        System.out.println("Minimum Rolls: " + (rolls + 1));
                        return Optional.of(rolls + 1);
                    }

                    queue.offer(new int[]{nextSquare, rolls + 1});
                }
            }
        }

        // BFS exhausted all reachable squares — destination unreachable
        // On a valid board, this should NOT happen
        System.out.println("WARNING: Destination unreachable!");
        return Optional.empty();
    }

    /**
     * BONUS: Finds minimum rolls AND returns the actual path taken.
     * Uses a parent map to reconstruct the path after BFS.
     *
     * @param board the game board
     * @return Optional<List<Integer>> the sequence of squares visited, or empty
     */
    public Optional<List<Integer>> findMinimumRollsWithPath(SnakesAndLaddersBoard board) {

        int boardSize = board.getBoardSize();
        int start     = 1;
        int end       = boardSize;

        if (start == end) return Optional.of(List.of(start));

        boolean[] visited = new boolean[boardSize + 1];

        // parent.get(square) = the square we came FROM to reach 'square'
        Map<Integer, Integer> parent = new HashMap<>();

        Queue<Integer> queue = new LinkedList<>();
        queue.offer(start);
        visited[start] = true;
        parent.put(start, -1);  // start has no parent

        while (!queue.isEmpty()) {
            int square = queue.poll();

            for (int nextSquare : board.getPossibleMoves(square)) {
                if (!visited[nextSquare]) {
                    visited[nextSquare] = true;
                    parent.put(nextSquare, square);

                    if (nextSquare == end) {
                        // Reconstruct path by walking back through parent map
                        List<Integer> path = new ArrayList<>();
                        int curr = end;
                        while (curr != -1) {
                            path.add(curr);
                            curr = parent.get(curr);
                        }
                        Collections.reverse(path);
                        return Optional.of(path);
                    }

                    queue.offer(nextSquare);
                }
            }
        }

        return Optional.empty();
    }
}