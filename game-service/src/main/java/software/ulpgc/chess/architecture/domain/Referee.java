package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.Situation;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Square;

import java.time.Instant;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Referee {
    private final MoveValidator validator = new MoveValidator();

    public Situation situationOf(Room room, Instant now) {
        if (room.resigned().isPresent()) return Situation.RESIGNATION;
        if (room.isDrawAgreed()) return Situation.AGREEMENT;
        Situation situation = situationOf(room.game());
        return !situation.isOver() && isOutOfTime(room, now) ? Situation.TIMEOUT : situation;
    }

    public Optional<Player> winnerOf(Room room, Instant now) {
        return switch (situationOf(room, now)) {
            case RESIGNATION -> room.resigned().map(room::opponentOf);
            case CHECKMATE, TIMEOUT -> Optional.of(room.opponentOf(room.playerToMove()));
            default -> Optional.empty();
        };
    }

    public Situation situationOf(Game game) {
        Situation situation = situationOf(game.position());
        if (situation.isOver()) return situation;
        if (DrawDetector.isRepeatedThreeTimes(game)) return Situation.REPETITION;
        if (DrawDetector.hasFiftyMovesWithoutProgress(game)) return Situation.FIFTY_MOVES;
        return situation;
    }

    public Situation situationOf(Position position) {
        if (DrawDetector.hasInsufficientMaterial(position.board())) return Situation.INSUFFICIENT_MATERIAL;
        boolean isInCheck = CheckDetector.isInCheck(position.board(), position.state().side());
        if (hasLegalMoves(position)) return isInCheck ? Situation.CHECK : Situation.NORMAL;
        return isInCheck ? Situation.CHECKMATE : Situation.STALEMATE;
    }

    private static boolean isOutOfTime(Room room, Instant now) {
        Color side = room.game().position().state().side();
        return room.clock().filter(clock -> clock.timeLeft(side, now).isZero()).isPresent();
    }

    private boolean hasLegalMoves(Position position) {
        return position.board().pieces().keySet().stream()
                .flatMap(from -> allSquares().map(to -> new Move(from, to)))
                .anyMatch(move -> validator.isLegal(position, move));
    }

    private static Stream<Square> allSquares() {
        return IntStream.range(0, 64).mapToObj(i -> Square.at(i % 8, i / 8));
    }
}