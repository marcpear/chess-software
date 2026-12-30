import {test} from "node:test";
import assert from "node:assert/strict";
import {HttpChessService} from "../../main/resources/public/js/adapters/httpChessService.js";
import {MockChessService} from "../../main/resources/public/js/adapters/mockChessService.js";

const PORT_METHODS = ["createRoom", "joinRoom", "getRoom", "getPositions", "makeMove", "resign", "offerDraw"];

for (const adapter of [new HttpChessService("http://server"), new MockChessService()]) {
    test(`${adapter.constructor.name} fulfils the ChessService port`, () => {
        for (const method of PORT_METHODS) assert.equal(typeof adapter[method], "function", method);
    });
}