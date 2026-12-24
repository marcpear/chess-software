import {isWhite, squaresFrom} from "../domain/board.js";

export class GameSession {
    #service;
    #player;
    #room;
    #selected;

    constructor(service) {
        this.#service = service;
    }

    async create(player) {
        this.#enter(player, await this.#service.createRoom(player));
    }

    async join(code, player) {
        this.#enter(player, await this.#service.joinRoom(code.trim().toUpperCase(), player));
    }

    async resume(code, player) {
        this.#enter(player, await this.#service.getRoom(code));
    }

    async refresh() {
        this.#room = await this.#service.getRoom(this.#room.code);
    }

    update(room) {
        this.#room = room;
    }

    leave() {
        this.#enter(undefined, undefined);
    }

    async clickSquare(name) {
        if (!this.isMyTurn) return;
        const from = this.#selected;
        this.#selected = undefined;
        if (from === name) return;
        if (this.#isMyPiece(name)) this.#selected = name;
        else if (from) this.#room = await this.#service.makeMove(this.#room.code, this.#player, from, name);
    }

    get player() {
        return this.#player;
    }

    get room() {
        return this.#room;
    }

    get selected() {
        return this.#selected;
    }

    get playsBlack() {
        return this.#player === this.#room.black;
    }

    get isMyTurn() {
        return this.#room.status === "IN_PROGRESS" && !this.#isOver && this.#room.turn === this.#player;
    }

    get #isOver() {
        return ["CHECKMATE", "STALEMATE"].includes(this.#room.situation);
    }

    #isMyPiece(name) {
        const {piece} = squaresFrom(this.#room.board).find(square => square.name === name);
        return piece !== null && isWhite(piece) !== this.playsBlack;
    }

    #enter(player, room) {
        this.#player = player;
        this.#room = room;
        this.#selected = undefined;
    }
}