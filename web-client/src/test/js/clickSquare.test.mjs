import {beforeEach, test} from "node:test";
import assert from "node:assert/strict";
import {GameSession} from "../../main/resources/public/js/application/gameSession.js";
import {MockChessService} from "../../main/resources/public/js/adapters/mockChessService.js";

let service, ana, bob;

beforeEach(async () => {
    service = new MockChessService();
    ana = new GameSession(service);
    bob = new GameSession(service);
    await ana.create("ana");
    await bob.join(ana.room.code, "bob");
    await ana.refresh();
});

test("the first click selects a piece and the second one moves it", async () => {
    await ana.clickSquare("e2");
    assert.equal(ana.selected, "e2");

    await ana.clickSquare("e4");

    assert.equal(ana.selected, undefined);
    assert.deepEqual(ana.room.moves, ["e2e4"]);
    assert.equal(ana.room.board, "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR");
    assert.equal(ana.isMyTurn, false);
});

test("clicking another own piece changes the selection, and clicking it again removes it", async () => {
    await ana.clickSquare("e2");
    await ana.clickSquare("g1");
    assert.equal(ana.selected, "g1");

    await ana.clickSquare("g1");

    assert.equal(ana.selected, undefined);
});

test("empty squares and enemy pieces cannot be selected", async () => {
    await ana.clickSquare("e4");
    await ana.clickSquare("e7");

    assert.equal(ana.selected, undefined);
});

test("nothing can be selected out of turn", async () => {
    await bob.clickSquare("e7");

    assert.equal(bob.selected, undefined);
});

test("a rejected move removes the selection and keeps the board", async () => {
    service.makeMove = async () => { throw new Error("Esa jugada no está permitida"); };
    await ana.clickSquare("e2");

    await assert.rejects(ana.clickSquare("e5"), /no está permitida/);

    assert.equal(ana.selected, undefined);
    assert.deepEqual(ana.room.moves, []);
});

test("a player who reloads the page recovers the game", async () => {
    const reloaded = new GameSession(service);

    await reloaded.resume(ana.room.code, "bob");

    assert.equal(reloaded.playsBlack, true);
});