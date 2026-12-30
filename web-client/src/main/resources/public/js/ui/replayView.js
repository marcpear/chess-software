import {squaresFrom} from "../domain/board.js";
import {renderBoard} from "./boardView.js";
import {statusText} from "./roomView.js";

export function onReplayControls(container, {goTo, move, close}) {
    const on = (id, event, action) => container.querySelector(id).addEventListener(event, action);
    on("#replay-step", "input", event => goTo(Number(event.target.value)));
    on("#replay-previous", "click", () => move(-1));
    on("#replay-next", "click", () => move(1));
    on("#replay-close", "click", close);
}

export function renderReplay(container, {room, step, lastStep, board, move}) {
    const show = (id, text) => container.querySelector(id).textContent = text;
    show("#replay-players", `Blancas: ${room.white} · Negras: ${room.black ?? "—"}`);
    show("#replay-result", statusText(room, false));
    show("#replay-move", step === 0 ? "Inicio" : `Jugada ${step} de ${lastStep}: ${move}`);

    const slider = container.querySelector("#replay-step");
    slider.max = lastStep;
    slider.value = step;
    renderBoard(container.querySelector("#replay-board"), squaresFrom(board), {lastMove: move});
}