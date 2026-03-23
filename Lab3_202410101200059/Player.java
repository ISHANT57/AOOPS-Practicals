package Lab3_202410101200059;


/**
 * Represents a player in the game.
 * - name is IMMUTABLE (final) — a player's name never changes
 * - position is MUTABLE — changes every turn
 */
public class Player {

    private final String name;   // Immutable
    private int position;        // Mutable — game state

    public Player(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Player name cannot be empty!");
        }
        this.name = name;
        this.position = 1;  // Everyone starts at square 1
    }

    public String getName()          { return name; }
    public int getPosition()         { return position; }
    public void setPosition(int pos) { this.position = pos; }

    @Override
    public String toString() {
        return name + " @ Square " + position;
    }
}