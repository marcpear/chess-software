import {beforeEach, test} from "node:test";
import assert from "node:assert/strict";
import {GameSession} from "../../main/resources/public/js/application/gameSession.js";
import {timeText} from "../../main/resources/public/js/domain/clock.js";

const room = {status: "IN_PROGRESS", white: "ana", black: "bob", turn: "ana", situation: "NORMAL"};
let time, session;

beforeEach(() => {
    time = 1000;
    session = new GameSession({}, undefined, () => time);
});

test("only the clock of the player on turn runs", () => {
    session.update({...room, clock: {white: 60000, black: 50000}});

    time += 2000;

    assert.equal(session.timeLeft("white"), 58000);
    assert.equal(session.timeLeft("black"), 50000);
    assert.equal(session.isTimeUp, false);
});

test("the time is up when the clock on turn reaches zero", () => {
    session.update({...room, clock: {white: 60000, black: 50000}});

    time += 60001;

    assert.equal(session.timeLeft("white"), 0);
    assert.equal(session.isTimeUp, true);
});

test("a game that is over or has no clock does not show it", () => {
    session.update(room);
    assert.equal(session.hasClock, false);

    session.update({...room, situation: "TIMEOUT", clock: {white: 0, black: 50000}});
    assert.equal(session.hasClock, false);
    assert.equal(session.isTimeUp, false);
});

test("the time is shown in minutes and seconds", () => {
    assert.equal(timeText(600000), "10:00");
    assert.equal(timeText(59001), "1:00");
    assert.equal(timeText(5000), "0:05");
    assert.equal(timeText(0), "0:00");
});