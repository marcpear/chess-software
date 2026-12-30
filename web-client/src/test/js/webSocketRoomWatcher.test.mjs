import {beforeEach, test} from "node:test";
import assert from "node:assert/strict";
import {setTimeout as wait} from "node:timers/promises";
import {WebSocketRoomWatcher} from "../../main/resources/public/js/adapters/webSocketRoomWatcher.js";

let sockets, received, stop;

beforeEach(() => {
    sockets = [];
    received = [];
    const open = url => {
        const socket = {url, close: () => socket.onclose()};
        sockets.push(socket);
        return socket;
    };
    stop = new WebSocketRoomWatcher("http://server", open, 1).watch("K7Q2", "josé", room => received.push(room));});

test("every message of the room reaches the application", () => {
    sockets[0].onmessage({data: '{"turn":"bob"}'});

    assert.equal(sockets[0].url, "ws://server/ws/rooms/K7Q2?player=jos%C3%A9");
    assert.deepEqual(received, [{turn: "bob"}]);
});

test("a lost connection is opened again", async () => {
    sockets[0].onclose();
    await wait(20);

    assert.equal(sockets.length, 2);
});

test("after stopping, nothing is received and it does not reconnect", async () => {
    stop();
    sockets[0].onmessage({data: "{}"});
    await wait(20);

    assert.equal(sockets.length, 1);
    assert.deepEqual(received, []);
});