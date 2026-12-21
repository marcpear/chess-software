package software.ulpgc.chess.architecture.model;

import java.util.Set;

public interface CastlingRights {
    static Set<CastlingRight> all() {
        return CastlingRight.all();
    }

    boolean whiteCanCastleByKingSide();
    boolean whiteCanCastleByQueenSide();
    boolean blackCanCastleByKingSide();
    boolean blackCanCastleByQueenSide();
}
