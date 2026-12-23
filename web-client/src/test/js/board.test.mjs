import {test} from "node:test";
import assert from "node:assert/strict";
import {squaresFrom} from "../../main/resources/public/js/domain/board.js";

const AFTER_E4 = "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR";

test("a board always has 64 squares, from a8 to h1", () => {
    const squares = squaresFrom(AFTER_E4);

    assert.equal(squares.length, 64);
    assert.equal(squares[0].name, "a8");
    assert.equal(squares[63].name, "h1");
});

test("each piece is placed on its square and the rest are empty", () => {
    const pieceAt = name => squaresFrom(AFTER_E4).find(square => square.name === name).piece;

    assert.equal(pieceAt("e4"), "P");
    assert.equal(pieceAt("e2"), null);
    assert.equal(pieceAt("d8"), "q");
});

test("a1 is a dark square", () => {
    assert.equal(squaresFrom(AFTER_E4).find(square => square.name === "a1").isDark, true);
});