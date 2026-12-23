import {squaresFrom} from "./domain/board.js";
import {renderBoard} from "./ui/boardView.js";

const STARTING_BOARD = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR";

renderBoard(document.querySelector("#board"), squaresFrom(STARTING_BOARD));