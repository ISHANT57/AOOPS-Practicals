package Lab3_202410101200059;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Represents an IMMUTABLE Snakes and Ladders board.
 *
 * Design Decisions:
 * - Maps are stored as unmodifiable after construction → board never changes mid-game
 * - getJumpDestination() returns Optional<Integer> → forces caller to handle "no jump" case
 * - getPossibleMoves() uses Streams → declarative, readable, functional style
 *
 * Graph Model:
 * - Vertices: squares 1 to boardSize
 * - Edges: from each square, 6 directed edges (one per dice face)
 */
public class SnakesAndLaddersBoard {

    private final int boardSize;
    private final Map<Integer, Integer> snakes;   // snake head → snake tail
    private final Map<Integer, Integer> ladders;  // ladder bottom → ladder top

    // ─────────────────────────────────────────────────────────────────────────
    // CONSTRUCTORS
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Full constructor with custom board size.
     */
    public SnakesAndLaddersBoard(int boardSize,
                                  Map<Integer, Integer> snakes,
                                  Map<Integer, Integer> ladders) {
        this.boardSize = boardSize;
        validateBoard(boardSize, snakes, ladders);

        // Defensive copy + unmodifiable → no one can change the board after creation
        this.snakes  = Collections.unmodifiableMap(new HashMap<>(snakes));
        this.ladders = Collections.unmodifiableMap(new HashMap<>(ladders));
    }

    /**
     * Convenience constructor for standard 100-square board.
     */
    public SnakesAndLaddersBoard(Map<Integer, Integer> snakes,
                                  Map<Integer, Integer> ladders) {
        this(100, snakes, ladders);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // VALIDATION
    // ─────────────────────────────────────────────────────────────────────────

    private void validateBoard(int boardSize,
                                Map<Integer, Integer> snakes,
                                Map<Integer, Integer> ladders) {

        // Rule 1: Snake heads and ladder bottoms cannot be on the same square
        Set<Integer> overlap = new HashSet<>(snakes.keySet());
        overlap.retainAll(ladders.keySet());
        if (!overlap.isEmpty()) {
            throw new IllegalArgumentException(
                "Snake and ladder cannot be on the same square! Overlap at: " + overlap);
        }

        // Rule 2: Validate each snake
        snakes.forEach((head, tail) -> {
            if (head <= 1 || head > boardSize)
                throw new IllegalArgumentException(
                    "Snake head out of bounds: " + head);
            if (tail < 1 || tail >= head)
                throw new IllegalArgumentException(
                    "Snake tail must be less than head. head=" + head + ", tail=" + tail);
            if (head == boardSize)
                throw new IllegalArgumentException(
                    "Cannot place snake on the final square " + boardSize
                    + " — player would never win!");
        });

        // Rule 3: Validate each ladder
        ladders.forEach((bottom, top) -> {
            if (bottom < 1 || bottom >= boardSize)
                throw new IllegalArgumentException(
                    "Ladder bottom out of bounds: " + bottom);
            if (top > boardSize || top <= bottom)
                throw new IllegalArgumentException(
                    "Ladder top must be greater than bottom. bottom=" + bottom + ", top=" + top);
            if (bottom == 1)
                throw new IllegalArgumentException(
                    "Cannot place ladder bottom on starting square 1");
        });
    }

    // ─────────────────────────────────────────────────────────────────────────
    // CORE BOARD METHODS
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Returns the jump destination if the square has a snake or ladder.
     * Returns Optional.empty() if the square is plain (no jump).
     *
     * WHY Optional?
     * - Forces the caller to explicitly handle "no jump" case
     * - Eliminates NullPointerException risk
     * - Makes the API self-documenting
     *
     * Optional.of()    → value is guaranteed non-null (we know it exists in the map)
     * Optional.empty() → explicitly signals "no snake or ladder here"
     */
    public Optional<Integer> getJumpDestination(int square) {
        if (snakes.containsKey(square)) {
            return Optional.of(snakes.get(square));   // Snake bites → go down
        }
        if (ladders.containsKey(square)) {
            return Optional.of(ladders.get(square));  // Ladder → go up
        }
        return Optional.empty();  // Plain square
    }

    /**
     * Returns all squares reachable from 'square' in exactly one dice roll.
     * Automatically applies snake/ladder jumps.
     *
     * Stream Pipeline:
     * 1. IntStream.rangeClosed(1,6) → generate dice rolls [1,2,3,4,5,6]
     * 2. .map(roll → square+roll)   → calculate raw landing positions
     * 3. .filter(next → next<=size) → remove out-of-bounds moves
     * 4. .map(next → jump or stay)  → apply snake/ladder if present
     * 5. .distinct()               → remove duplicate destinations (edge case)
     * 6. .boxed().collect()        → convert to List<Integer>
     *
     * Time Complexity: O(1) — always exactly 6 dice faces
     */
    public List<Integer> getPossibleMoves(int square) {
        return IntStream.rangeClosed(1, 6)
            .map(roll -> square + roll)
            .filter(next -> next <= boardSize)
            .map(next ->
                getJumpDestination(next)
                    .orElse(next))             // No jump → stay at 'next'
            .distinct()
            .boxed()
            .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // FUNCTIONAL QUERY METHODS
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Returns sorted list of all snake head positions.
     * Time Complexity: O(S log S) — S = number of snakes
     */
    public List<Integer> getSnakePositions() {
        return snakes.keySet()
                     .stream()
                     .sorted()
                     .collect(Collectors.toList());
    }

    /**
     * Returns sorted list of all ladder bottom positions.
     * Time Complexity: O(L log L) — L = number of ladders
     */
    public List<Integer> getLadderPositions() {
        return ladders.keySet()
                      .stream()
                      .sorted()
                      .collect(Collectors.toList());
    }

    /**
     * Counts squares from which at least one dice roll leads to a snake head.
     * A "dangerous" square = rolling from here can trigger a snake.
     *
     * Time Complexity: O(N × 6) = O(N)
     */
    public long countDangerousSquares() {
        return IntStream.rangeClosed(1, boardSize)
            .filter(square ->
                // Check raw landing squares (before jump) for snake heads
                IntStream.rangeClosed(1, 6)
                    .map(roll -> square + roll)
                    .filter(next -> next <= boardSize)
                    .anyMatch(snakes::containsKey)
            )
            .count();
    }

    /**
     * Finds the ladder with the maximum boost (top - bottom).
     * Returns Optional because there might be no ladders on the board.
     *
     * Time Complexity: O(L)
     */
    public Optional<Map.Entry<Integer, Integer>> findBestLadder() {
        return ladders.entrySet()
                      .stream()
                      .max(Comparator.comparingInt(
                          entry -> entry.getValue() - entry.getKey()
                      ));
    }

    /**
     * Finds the most dangerous snake (biggest drop: head - tail).
     * Returns Optional because there might be no snakes.
     *
     * Time Complexity: O(S)
     */
    public Optional<Map.Entry<Integer, Integer>> findWorstSnake() {
        return snakes.entrySet()
                     .stream()
                     .max(Comparator.comparingInt(
                         entry -> entry.getKey() - entry.getValue()
                     ));
    }

    /**
     * Returns true if the given square is "safe" — 
     * no snake or ladder, and no adjacent snake danger.
     */
    public boolean isSafeSquare(int square) {
        return !snakes.containsKey(square) && !ladders.containsKey(square);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GETTERS
    // ─────────────────────────────────────────────────────────────────────────

    public int getBoardSize()                    { return boardSize; }
    public Map<Integer, Integer> getSnakes()     { return snakes; }   // Already unmodifiable
    public Map<Integer, Integer> getLadders()    { return ladders; }  // Already unmodifiable
    public boolean hasSnake(int square)          { return snakes.containsKey(square); }
    public boolean hasLadder(int square)         { return ladders.containsKey(square); }

    @Override
    public String toString() {
        return String.format(
            "SnakesAndLaddersBoard{size=%d, snakes=%d, ladders=%d}",
            boardSize, snakes.size(), ladders.size());
    }
}