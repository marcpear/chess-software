import {isWhite} from "../domain/board.js";

const SYMBOLS = {k: "♚", q: "♛", r: "♜", b: "♝", n: "♞", p: "♟"};
const AS_TEXT = "\uFE0E";

export function renderBoard(container, squares) {
    container.replaceChildren(...squares.map(squareElement));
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