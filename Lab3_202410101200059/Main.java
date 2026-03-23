package Lab3_202410101200059;


import Lab3_202410101200059.SnakesAndLaddersBoard;


import java.util.*;

/**
 * Driver class — Tests everything:
 * 1. Board creation and validation
 * 2. Board analysis using functional methods
 * 3. BFS solving (minimum rolls)
 * 4. Path reconstruction
 * 5. Full game simulation with lambda listeners
 */
public class Main {

    public static void main(String[] args) {

        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║   SNAKES AND LADDERS — JAVA OOP      ║");
        System.out.println("╚══════════════════════════════════════╝\n");

        // ─── Step 1: Build the Board ──────────────────────────────────────────
        Map<Integer, Integer> snakes = new HashMap<>();
        snakes.put(99, 7);   // Near-win snake — most devastating!
        snakes.put(54, 17);
        snakes.put(62, 19);
        snakes.put(14, 3);
        snakes.put(31, 6);
        snakes.put(98, 78);  // Second near-win snake

        Map<Integer, Integer> ladders = new HashMap<>();
        ladders.put(4,  26);
        ladders.put(13, 46);
        ladders.put(33, 49);
        ladders.put(42, 63);
        ladders.put(50, 69);
        ladders.put(74, 92);  // Near-win ladder!

        SnakesAndLaddersBoard board =
            new SnakesAndLaddersBoard(snakes, ladders);

        System.out.println("Board created: " + board);

        // ─── Step 2: Board Analysis ───────────────────────────────────────────
        System.out.println("\n── Snake Positions ──");
        board.getSnakePositions().forEach(pos ->
            System.out.printf("  🐍 Square %3d  →  Square %3d  (drop: -%d)%n",
                pos,
                board.getSnakes().get(pos),
                pos - board.getSnakes().get(pos))
        );

        System.out.println("\n── Ladder Positions ──");
        board.getLadderPositions().forEach(pos ->
            System.out.printf("  🪜 Square %3d  →  Square %3d  (boost: +%d)%n",
                pos,
                board.getLadders().get(pos),
                board.getLadders().get(pos) - pos)
        );

        System.out.println("\n── Best Ladder ──");
        // Optional.ifPresent() — lambda runs only if value exists
        board.findBestLadder().ifPresent(entry ->
            System.out.printf("  Best: Square %d → Square %d (boost: +%d)%n",
                entry.getKey(),
                entry.getValue(),
                entry.getValue() - entry.getKey())
        );

        System.out.println("\n── Worst Snake ──");
        board.findWorstSnake().ifPresent(entry ->
            System.out.printf("  Worst: Square %d → Square %d (drop: -%d)%n",
                entry.getKey(),
                entry.getValue(),
                entry.getKey() - entry.getValue())
        );

        System.out.println("\n── Dangerous Squares ──");
        System.out.println("  Count: " + board.countDangerousSquares()
            + " squares can lead to a snake!");

        // ─── Step 3: BFS — Minimum Rolls ─────────────────────────────────────
        System.out.println("\n── BFS: Minimum Dice Rolls to Win ──");
        BFSSolver solver = new BFSSolver();
        Optional<Integer> minRolls = solver.findMinimumRolls(board);

        // Method A: ifPresent — runs lambda if value exists
        minRolls.ifPresent(rolls ->
            System.out.println("  ✅ Minimum rolls: " + rolls));

        // Method B: orElse — provides default if empty
        int resultA = minRolls.orElse(-1);
        System.out.println("  orElse(-1) result: " + resultA);

        // Method C: orElseThrow — throw exception if empty
        try {
            int resultB = minRolls.orElseThrow(() ->
                new RuntimeException("Board is unsolvable!"));
            System.out.println("  orElseThrow result: " + resultB);
        } catch (RuntimeException e) {
            System.out.println("  Exception: " + e.getMessage());
        }

        // ─── Step 4: BFS with Path ────────────────────────────────────────────
        System.out.println("\n── BFS: Optimal Path ──");
        solver.findMinimumRollsWithPath(board).ifPresent(path -> {
            System.out.println("  Path: " + path);
            System.out.println("  Steps: " + (path.size() - 1) + " rolls");
        });

        // ─── Step 5: Optional.map() chaining demo ────────────────────────────
        System.out.println("\n── Optional.map() Demo ──");
        int[] testSquares = {4, 99, 55, 13, 74};
        for (int sq : testSquares) {
            String description = board.getJumpDestination(sq)
                .map(dest -> {
                    String type = board.hasSnake(sq) ? "SNAKE 🐍" : "LADDER 🪜";
                    return type + " from " + sq + " → " + dest;
                })
                .orElse("Plain square — no jump");

            System.out.printf("  Square %3d: %s%n", sq, description);
        }

        // ─── Step 6: Full Game Simulation ────────────────────────────────────
        System.out.println("\n══════════════════════════════════════");
        System.out.println("      MULTIPLAYER GAME SIMULATION");
        System.out.println("══════════════════════════════════════");

        List<Player> players = List.of(
            new Player("Ishant"),
            new Player("Kp"),
            new Player("Gaurav")
        );

        GameSimulator simulator = new GameSimulator(board, players);

        // Lambda Listener 1 — print all events
        simulator.addEventListener((event, message) ->
            System.out.printf("  [%-16s] %s%n", event, message));

        // Lambda Listener 2 — highlight snakes with extra warning
        simulator.addEventListener((event, message) -> {
            if (event == GameEvent.HIT_SNAKE) {
                System.out.println("  ⚠️  OUCH! Snake bit someone!");
            }
        });

        // Lambda Listener 3 — track wins only
        simulator.addEventListener((event, message) -> {
            if (event == GameEvent.WON) {
                System.out.println("\n  🏆 GAME OVER: " + message);
            }
        });

        Optional<Player> winner = simulator.simulate(500);

        // ifPresentOrElse — Java 9+ — handle both cases
        winner.ifPresentOrElse(
            p -> System.out.println("Final Winner: " + p.getName()),
            () -> System.out.println("No winner — max turns exceeded!")
        );
    }
}