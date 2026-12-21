package software.ulpgc.chess.architecture.model;

import java.time.Instant;
import java.util.Optional;
import software.ulpgc.chess.architecture.model.board.Color;

public class Room {
    private final String code;
    private final Player white;
    private final Game game;
    private final Instant createdAt;
    private Player black;

    public Room(String code, Player white, Game game, Instant createdAt) {
        this.code = code;
        this.white = white;
        this.game = game;
        this.createdAt = createdAt;
    }

    public void join(Player player) {
        if (black != null) throw new RoomFullException(code);
        if (player.equals(white)) throw new IllegalArgumentException("You cannot join your own room");
        this.black = player;
    }

    public void move(Player player, Move move) {
        if (status() != RoomStatus.IN_PROGRESS) throw new IllegalStateException("The game has not started yet");
        if (!player.equals(playerToMove())) throw new NotYourTurnException(player);
        game.add(move);
    }

    public Player playerToMove() {
        return game.position().state().side() == Color.White ? white : black;
    }

    public RoomStatus status() {
        return black == null ? RoomStatus.WAITING : RoomStatus.IN_PROGRESS;
    }

    public String code() {
        return code;
    }

    public Player white() {
        return white;
    }

    public Optional<Player> black() {
        return Optional.ofNullable(black);
    }

    public Game game() {
        return game;
    }

    public Instant createdAt() {
        return createdAt;
    }
}