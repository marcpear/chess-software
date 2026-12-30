import {test} from "node:test";
import assert from "node:assert/strict";
import {GameSession} from "../../main/resources/public/js/application/gameSession.js";
import {statusText} from "../../main/resources/public/js/ui/roomView.js";

const room = {status: "IN_PROGRESS", white: "ana", black: "bob", turn: "ana", situation: "NORMAL"};

test("the status tells whose turn it is and warns about a check", () => {
    assert.equal(statusText(room, true), "Te toca mover");
    assert.equal(statusText({...room, situation: "CHECK"}, false), "¡Jaque! Turno de ana");
});

test("after a checkmate the winner is the player who is not on turn", () => {
    assert.equal(statusText({...room, situation: "CHECKMATE"}, false), "Jaque mate. Gana bob");
});

test("nobody is on turn once the game is over", async () => {
    for (const situation of ["CHECKMATE", "STALEMATE", "INSUFFICIENT_MATERIAL", "REPETITION", "FIFTY_MOVES"]) {
        const session = new GameSession({getRoom: async () => ({...room, situation})});

        await session.resume("K7Q2", "ana");

        assert.equal(session.isMyTurn, false, situation);
    }

});

test("a draw explains its reason", () => {
    assert.equal(statusText({...room, situation: "STALEMATE"}, false), "Tablas: rey ahogado");
    assert.match(statusText({...room, situation: "REPETITION"}, false), /^Tablas: .*repetido/);
});