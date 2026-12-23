export function squaresFrom(fen) {
    return fen.split("/").flatMap((rank, row) => piecesIn(rank).map((piece, column) => ({
        name: "abcdefgh"[column] + (8 - row),
        piece,
        isDark: (row + column) % 2 === 1
    })));
}

export function isWhite(piece) {
    return piece === piece.toUpperCase();
}

function piecesIn(rank) {
    return [...rank].flatMap(symbol => /\d/.test(symbol) ? Array(Number(symbol)).fill(null) : [symbol]);
}