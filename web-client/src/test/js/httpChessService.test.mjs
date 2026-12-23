import {test} from "node:test";
import assert from "node:assert/strict";
import {HttpChessService} from "../../main/resources/public/js/adapters/httpChessService.js";

test("joining a room sends the request agreed in the contract", async () => {
    let sent;
    const service = new HttpChessService("http://server", async (url, options) => {
        sent = {url, ...options};
        return Response.json({code: "K7Q2"});
    });

    const room = await service.joinRoom("K7Q2", "bob");

    assert.deepEqual(sent, {url: "http://server/rooms/K7Q2/join", method: "POST", body: '{"player":"bob"}'});
    assert.equal(room.code, "K7Q2");
});

test("an http error becomes a message for the user", async () => {
    const service = new HttpChessService("http://server", async () => new Response("{}", {status: 404}));

    await assert.rejects(service.getRoom("ZZZZ"), /Esa sala no existe/);
});

test("a server that does not answer becomes a message for the user", async () => {
    const service = new HttpChessService("http://server", async () => { throw new TypeError("Failed to fetch"); });

    await assert.rejects(service.getRoom("K7Q2"), /No se puede conectar/);
});