package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Color;

import java.time.Instant;
import java.util.Optional;

public class Room {
    private final String code;
    private final Player white;
    private final Game game;
    private final Instant createdAt;
    private Player black;
    private Player resigned;
    private Player drawOffer;
    private boolean drawAgreed;
    private GameClock clock;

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
        requireStarted();
        if (!player.equals(playerToMove())) throw new NotYourTurnException(player);
        game.add(move);
        if (!player.equals(drawOffer)) drawOffer = null;
    }

    public void resign(Player player) {
        requireStarted();
        requirePlayer(player);
        resigned = player;
    }

    public void offerDraw(Player player) {
        requireStarted();
        requirePlayer(player);
        if (opponentOf(player).equals(drawOffer)) drawAgreed = true;
        else drawOffer = player;
    }

    public void startClock(GameClock clock) {
        this.clock = clock;
    }

    public void pressClock(Instant now) {
        if (clock != null) clock = clock.press(now);
    }

    public Optional<GameClock> clock() {
        return Optional.ofNullable(clock);
    }

    public Player opponentOf(Player player) {
        return player.equals(white) ? black : white;
    }

    private void requireStarted() {
        if (status() != RoomStatus.IN_PROGRESS) throw new IllegalStateException("The game has not started yet");
    }

    private void requirePlayer(Player player) {
        if (!player.equals(white) && !player.equals(black)) throw new NotAPlayerException(player);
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

    public Optional<Player> resigned() {
        return Optional.ofNullable(resigned);
    }

    public Optional<Player> drawOffer() {
        return Optional.ofNullable(drawOffer);
    }

    public boolean isDrawAgreed() {
        return drawAgreed;
    }

    public Game game() {
        return game;
    }

    public Instant createdAt() {
        return createdAt;
    }
}