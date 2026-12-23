import {squaresFrom} from "../domain/board.js";
import {renderBoard} from "./boardView.js";

export function renderRoom(container, {room, playsBlack, isMyTurn, selected}) {
    const show = (id, text) => container.querySelector(id).textContent = text;
    show("#code", room.code);
    show("#players", `Blancas: ${room.white} · Negras: ${room.black ?? "—"}`);
    show("#status", statusText(room, isMyTurn));

    const squares = squaresFrom(room.board);
    renderBoard(container.querySelector("#board"), playsBlack ? squares.toReversed() : squares, {
        selected,
        lastMove: room.moves.at(-1) ?? ""
    });
}

function statusText(room, isMyTurn) {
    if (room.status === "WAITING") return "Esperando rival. Comparte el código de la sala.";
    return isMyTurn ? "Te toca mover" : `Turno de ${room.turn}`;
}