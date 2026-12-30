import {beforeEach, test} from "node:test";
import assert from "node:assert/strict";
import {MockChessService} from "../../main/resources/public/js/adapters/mockChessService.js";
import {GameSession} from "../../main/resources/public/js/application/gameSession.js";
import {drawText} from "../../main/resources/public/js/ui/roomView.js";

let ana, bob;

beforeEach(async () => {
    const service = new MockChessService();
    ana = new GameSession(service);
    bob = new GameSession(service);
    await ana.create("ana");
    await bob.join(ana.room.code, "bob");
    await ana.refresh();
});

test("resigning ends the game and the opponent wins", async () => {
    assert.equal(ana.isPlaying, true);

    await ana.resign();

    assert.equal(ana.isPlaying, false);
    assert.equal(ana.room.winner, "bob");
});

test("a draw is offered by one player and accepted by the other", async () => {
    await ana.offerDraw();
    await bob.refresh();
    assert.equal(bob.isPlaying, true);

    await bob.offerDraw();

    assert.equal(bob.isPlaying, false);
    assert.equal(bob.room.situation, "AGREEMENT");
});

test("the draw button tells each player what it does", () => {
    assert.equal(drawText({}, "ana"), "Ofrecer tablas");
    assert.equal(drawText({drawOffer: "ana"}, "ana"), "Tablas ofrecidas");
    assert.equal(drawText({drawOffer: "ana"}, "bob"), "Aceptar las tablas de ana");
});