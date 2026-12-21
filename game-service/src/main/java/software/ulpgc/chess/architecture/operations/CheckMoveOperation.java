package software.ulpgc.chess.architecture.operations;

import org.jetbrains.annotations.NotNull;
import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Square;

public class CheckMoveOperation implements Operation {
    private final Position position;

    public CheckMoveOperation(Position position) {
        this.position = position;
    }

    @Override
    public Output execute(Input input) {
        Move move = new Move(fromIn(input), toIn(input));
        if (!new MoveValidator().isLegal(position, move)) return output(false);
        return output(true);
    }

    private Output output(boolean value) {
        return new Output() {
            @Override
            public int status() {
                return value ? 200 : 403;
            }

            @Override
            public byte[] result() {
                return new byte[0];
            }
        };
    }

    @NotNull
    private static Square toIn(Input input) {
        return Square.at(input.get("to"));
    }

    @NotNull
    private static Square fromIn(Input input) {
        return Square.at(input.get("from"));
    }
}
