import {beforeEach, test} from "node:test";
import assert from "node:assert/strict";
import {MockChessService} from "../../main/resources/public/js/adapters/mockChessService.js";
import {Replay} from "../../main/resources/public/js/application/replay.js";

let service, replay;

beforeEach(async () => {
    service = new MockChessService();
    const {code} = await service.createRoom("ana");
    await service.joinRoom(code, "bob");
    await service.makeMove(code, "ana", "e2", "e4");
    await service.makeMove(code, "bob", "e7", "e5");
    replay = await Replay.load(service, ` ${code.toLowerCase()} `);
});

test("a replay starts at the beginning of the game", () => {
    assert.equal(replay.board, "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR");
    assert.equal(replay.move, "");
});

test("each step shows the board after a move", () => {
    replay.goTo(1);

    assert.equal(replay.board, "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR");
    assert.equal(replay.move, "e2e4");
});

test("a replay never goes past the first or the last move", () => {
    replay.goTo(99);
    assert.equal(replay.step, 2);

    replay.goTo(-1);
    assert.equal(replay.step, 0);
});

test("a replay needs an existing room code", async () => {
    await assert.rejects(Replay.load(service, " "), /Escribe el código/);
    await assert.rejects(Replay.load(service, "ZZZZ"), /no existe/);
});