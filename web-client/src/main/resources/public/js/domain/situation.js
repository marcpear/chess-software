const DRAWS = {
    STALEMATE: "rey ahogado",
    INSUFFICIENT_MATERIAL: "no quedan piezas para dar mate",
    REPETITION: "la posición se ha repetido tres veces",
    FIFTY_MOVES: "50 jugadas sin capturas ni avances de peón"
};

export function isOver(situation) {
    return situation === "CHECKMATE" || isDraw(situation);
}

export function isDraw(situation) {
    return situation in DRAWS;
}

export function drawReason(situation) {
    return DRAWS[situation];
}