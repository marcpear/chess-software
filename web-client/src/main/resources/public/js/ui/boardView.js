import {isWhite} from "../domain/board.js";

const SYMBOLS = {k: "♚", q: "♛", r: "♜", b: "♝", n: "♞", p: "♟"};
const AS_TEXT = "\uFE0E";

export function onSquareClick(container, action) {
    container.addEventListener("click", event => {
        const square = event.target.closest("[data-square]");
        if (square) action(square.dataset.square);
    });
}

export function renderBoard(container, squares, {selected, lastMove}) {
    container.replaceChildren(...squares.map(squareElement));
    container.querySelector(`[data-square="${selected}"]`)?.classList.add("selected");
    for (const name of [lastMove.slice(0, 2), lastMove.slice(2, 4)])
        container.querySelector(`[data-square="${name}"]`)?.classList.add("last-move");
}

function squareElement({name, piece, isDark}) {
    const element = document.createElement("button");
    element.type = "button";
    element.dataset.square = name;
    element.title = name;
    element.classList.add("square", isDark ? "dark" : "light");
    if (piece) {
        element.classList.add(isWhite(piece) ? "white-piece" : "black-piece");
        element.textContent = SYMBOLS[piece.toLowerCase()] + AS_TEXT;
    }
    return element;
}