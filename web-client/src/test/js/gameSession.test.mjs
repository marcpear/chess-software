import {test} from "node:test";
import assert from "node:assert/strict";
import {GameSession} from "../../main/resources/public/js/application/gameSession.js";
import {MockChessService} from "../../main/resources/public/js/adapters/mockChessService.js";

test("the creator waits for an opponent and plays white", async () => {
    const ana = new GameSession(new MockChessService());

    await ana.create("ana");

    assert.equal(ana.room.status, "WAITING");
    assert.equal(ana.playsBlack, false);
    assert.equal(ana.isMyTurn, false);
});

test("the opponent joins by code, in lower case and with spaces, and plays black", async () => {
    const service = new MockChessService();
    const ana = new GameSession(service);
    const bob = new GameSession(service);
    await ana.create("ana");

    await bob.join(` ${ana.room.code.toLowerCase()} `, "bob");
    await ana.refresh();

    assert.equal(bob.playsBlack, true);
    assert.equal(bob.isMyTurn, false);
    assert.equal(ana.isMyTurn, true);
});

test("a failed join does not leave the player in a room", async () => {
    const bob = new GameSession(new MockChessService());

    await assert.rejects(bob.join("ZZZZ", "bob"), /no existe/);

    assert.equal(bob.room, undefined);
});