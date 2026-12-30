import {squaresFrom} from "../domain/board.js";
import {isOver, resultText} from "../domain/situation.js";
import {renderBoard} from "./boardView.js";

export function renderRoom(container, {room, player, playsBlack, isMyTurn, isPlaying, selected}) {
    const show = (id, text) => container.querySelector(id).textContent = text;
    show("#code", room.code);
    show("#players", `Blancas: ${room.white} · Negras: ${room.black ?? "—"}`);
    show("#status", statusText(room, isMyTurn));
    show("#rival", isPlaying ? rivalText(room, player) : "");
    show("#draw", drawText(room, player));
    container.querySelector("#draw").disabled = room.drawOffer === player;
    container.querySelector("#playing").hidden = !isPlaying;

    const squares = squaresFrom(room.board);
    renderBoard(container.querySelector("#board"), playsBlack ? squares.toReversed() : squares, {
        selected,
        lastMove: room.moves.at(-1) ?? ""
    });
}

export function statusText(room, isMyTurn) {
    if (room.status === "WAITING") return "Esperando rival. Comparte el código de la sala.";
    if (isOver(room.situation)) return resultText(room);
    const turn = isMyTurn ? "Te toca mover" : `Turno de ${room.turn}`;
    return room.situation === "CHECK" ? `¡Jaque! ${turn}` : turn;
}

export function rivalText({white, black, connected}, player) {
    const rival = player === white ? black : white;
    return connected.includes(rival) ? "" : `${rival} no está conectado`;
}

export function drawText({drawOffer}, player) {
    if (!drawOffer) return "Ofrecer tablas";
    return drawOffer === player ? "Tablas ofrecidas" : `Aceptar las tablas de ${drawOffer}`;
}