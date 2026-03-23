package Lab3_202410101200059;

import Lab3_202410101200059.GameEvent;
import Lab3_202410101200059.Player;
import Lab3_202410101200059.SnakesAndLaddersBoard;

import java.util.*;
import java.util.function.BiConsumer;

/**
 * Simulates a complete multiplayer Snakes and Ladders game.
 *
 * Key Design Patterns Used:
 * 1. Observer Pattern — Lambda event listeners (BiConsumer<GameEvent, String>)
 * 2. Optional<Player> — winner might not exist (max turns exceeded)
 * 3. Functional approach — getJumpDestination().map().orElseGet()
 *
 * BiConsumer<GameEvent, String>:
 * - Takes 2 inputs: the event type + a descriptive message
 * - Returns nothing (void)
 * - Perfect for event listeners!
 */
public class GameSimulator {

    private final SnakesAndLaddersBoard board;
    private final List<Player> players;
    private final Random dice = new Random();

    // List of event listeners — each is a lambda!
    private final List<BiConsumer<GameEvent, String>> eventListeners
        = new ArrayList<>();

    // ─────────────────────────────────────────────────────────────────────────
    // CONSTRUCTOR
    // ─────────────────────────────────────────────────────────────────────────

    public GameSimulator(SnakesAndLaddersBoard board, List<Player> players) {
        if (board == null)
            throw new IllegalArgumentException("Board cannot be null!");
        if (players == null || players.isEmpty())
            throw new IllegalArgumentException("Need at least one player!");

        this.board   = board;
        this.players = new ArrayList<>(players);  // Defensive copy
    }

    // ─────────────────────────────────────────────────────────────────────────
    // EVENT LISTENER SYSTEM
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Register a lambda event listener.
     * Example usage:
     *   simulator.addEventListener((event, msg) -> System.out.println(msg));
     */
    public void addEventListener(BiConsumer<GameEvent, String> listener) {
        eventListeners.add(listener);
    }

    /**
     * Fires an event to ALL registered listeners.
     */
    private void fireEvent(GameEvent event, String message) {
        eventListeners.forEach(listener -> listener.accept(event, message));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // SIMULATION
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Simulates a complete game with all players taking turns.
     *
     * @param maxTurns safety limit — prevents infinite games
     * @return Optional<Player> the winner, or empty() if max turns exceeded
     */
    public Optional<Player> simulate(int maxTurns) {

        System.out.println("\n========== GAME START ==========");
        System.out.println("Players: " + players);
        System.out.println("================================\n");

        int turn = 0;

        while (turn < maxTurns) {
            System.out.println("--- Turn " + (turn + 1) + " ---");

            for (Player player : players) {

                // Step 1: Roll the dice (1–6)
                int roll    = dice.nextInt(6) + 1;
                int rawNext = player.getPosition() + roll;

                fireEvent(GameEvent.ROLLED_DICE,
                    player.getName() + " rolled " + roll
                    + " | Position: " + player.getPosition()
                    + " → Raw: " + rawNext);

                // Step 2: Check if move is valid (can't go beyond board)
                if (rawNext > board.getBoardSize()) {
                    fireEvent(GameEvent.NORMAL_MOVE,
                        player.getName() + " STAYS at " + player.getPosition()
                        + " (needs exact roll to reach " + board.getBoardSize() + ")");
                    continue;
                }

                // Step 3: Apply snake or ladder jump if present
                // Using Optional.map() for the jump case and orElseGet() for plain move
                int finalPos = board.getJumpDestination(rawNext)
                    .map(dest -> {
                        // Jump exists — is it a snake or ladder?
                        if (board.hasSnake(rawNext)) {
                            fireEvent(GameEvent.HIT_SNAKE,
                                player.getName() + " 🐍 SNAKE BITE! "
                                + rawNext + " → " + dest);
                        } else {
                            fireEvent(GameEvent.CLIMBED_LADDER,
                                player.getName() + " 🪜 CLIMBS LADDER! "
                                + rawNext + " → " + dest);
                        }
                        return dest;
                    })
                    .orElseGet(() -> {
                        // No jump — normal move
                        fireEvent(GameEvent.NORMAL_MOVE,
                            player.getName() + " moves to " + rawNext);
                        return rawNext;
                    });

                // Step 4: Update player position
                player.setPosition(finalPos);

                // Step 5: Check win condition
                if (finalPos == board.getBoardSize()) {
                    fireEvent(GameEvent.WON,
                        "🎉🎉🎉 " + player.getName()
                        + " WINS in " + (turn + 1) + " rounds!");

                    System.out.println("\n========== GAME OVER ==========");
                    System.out.println("🏆 Winner: " + player.getName());
                    System.out.println("================================\n");

                    return Optional.of(player);
                }
            }
            turn++;
        }

        System.out.println("\n⏱ Game exceeded " + maxTurns + " turns — no winner declared.");
        return Optional.empty();
    }
}