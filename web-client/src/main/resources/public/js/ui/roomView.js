import {squaresFrom} from "../domain/board.js";
import {renderBoard} from "./boardView.js";
import {drawReason, isDraw} from "../domain/situation.js";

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

export function statusText(room, isMyTurn) {
    if (room.status === "WAITING") return "Esperando rival. Comparte el código de la sala.";
    if (room.situation === "CHECKMATE") return `Jaque mate. Gana ${room.turn === room.white ? room.black : room.white}`;
    if (isDraw(room.situation)) return `Tablas: ${drawReason(room.situation)}`;
    const turn = isMyTurn ? "Te toca mover" : `Turno de ${room.turn}`;
    return room.situation === "CHECK" ? `¡Jaque! ${turn}` : turn;
}