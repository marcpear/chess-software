import {beforeEach, test} from "node:test";
import assert from "node:assert/strict";
import {MockChessService} from "../../main/resources/public/js/adapters/mockChessService.js";
import {GameSession} from "../../main/resources/public/js/application/gameSession.js";

let ana, answer, questions;

beforeEach(async () => {
    const service = new MockChessService();
    questions = 0;
    ana = new GameSession(service, async () => {
        questions++;
        return answer;
    });
    await ana.create("ana");
    await service.joinRoom(ana.room.code, "bob");
    await service.makeMove(ana.room.code, "ana", "a2", "a7");
    await service.makeMove(ana.room.code, "bob", "h7", "h6");
    await ana.refresh();
});

test("a pawn that reaches the last rank becomes the chosen piece", async () => {
    answer = "n";
    await ana.clickSquare("a7");
    await ana.clickSquare("b8");

    assert.equal(ana.room.moves.at(-1), "a7b8n");
    assert.equal(ana.room.board.split("/")[0], "rNbqkbnr");
});

test("closing the question without choosing cancels the move", async () => {
    answer = "";
    await ana.clickSquare("a7");
    await ana.clickSquare("b8");

    assert.equal(ana.room.moves.length, 2);
    assert.equal(ana.isMyTurn, true);
});

test("other moves do not ask anything", async () => {
    await ana.clickSquare("e2");
    await ana.clickSquare("e4");

    assert.equal(questions, 0);
    assert.equal(ana.room.moves.at(-1), "e2e4");
});