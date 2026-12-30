const DRAWS = {
    STALEMATE: "rey ahogado",
    INSUFFICIENT_MATERIAL: "no quedan piezas para dar mate",
    REPETITION: "la posición se ha repetido tres veces",
    FIFTY_MOVES: "50 jugadas sin capturas ni avances de peón",
    AGREEMENT: "acuerdo entre los jugadores"
};
const VICTORIES = {
    CHECKMATE: "Jaque mate",
    RESIGNATION: "Abandono",
    TIMEOUT: "Tiempo agotado"
};

export function isOver(situation) {
    return situation in VICTORIES || situation in DRAWS;
}

export function resultText({situation, winner}) {
    return situation in DRAWS ? `Tablas: ${DRAWS[situation]}` : `${VICTORIES[situation]}. Gana ${winner}`;
}