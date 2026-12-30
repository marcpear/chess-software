import {isWhite, squaresFrom} from "../domain/board.js";
import {isOver} from "../domain/situation.js";

export class GameSession {
    #service;
    #choosePromotion;
    #player;
    #room;
    #selected;
    #now;
    #receivedAt;

    constructor(service, choosePromotion, now = Date.now) {
        this.#service = service;
        this.#choosePromotion = choosePromotion;
        this.#now = now;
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
        this.#show(await this.#service.getRoom(this.#room.code));
    }

    async resign() {
        this.#show(await this.#service.resign(this.#room.code, this.#player));
    }

    async offerDraw() {
        this.#show(await this.#service.offerDraw(this.#room.code, this.#player));
    }

    update(room) {
        this.#show(room);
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
        else if (from) await this.#move(from, name);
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
        return this.isPlaying && this.#room.turn === this.#player;
    }

    get isPlaying() {
        return this.#room.status === "IN_PROGRESS" && !isOver(this.#room.situation);
    }

    get hasClock() {
        return this.isPlaying && this.#room.clock !== undefined;
    }

    get isTimeUp() {
        return this.hasClock && (this.timeLeft("white") === 0 || this.timeLeft("black") === 0);
    }

    timeLeft(color) {
        const {clock, turn} = this.#room;
        const elapsed = this.isPlaying && turn === this.#room[color] ? this.#now() - this.#receivedAt : 0;
        return Math.max(0, clock[color] - elapsed);
    }

    async #move(from, to) {
        const promotion = this.#isPromotion(from, to) ? await this.#choosePromotion() : undefined;
        if (promotion === "") return;
        this.#show(await this.#service.makeMove(this.#room.code, this.#player, from, to, promotion));
    }

    #isPromotion(from, to) {
        const [rankBeforeLast, lastRank] = this.playsBlack ? ["2", "1"] : ["7", "8"];
        return this.#pieceAt(from).toLowerCase() === "p" && from[1] === rankBeforeLast && to[1] === lastRank;
    }

    #pieceAt(name) {
        return squaresFrom(this.#room.board).find(square => square.name === name).piece;
    }

    #isMyPiece(name) {
        const piece = this.#pieceAt(name);
        return piece !== null && isWhite(piece) !== this.playsBlack;
    }

    #show(room) {
        this.#room = room;
        this.#receivedAt = this.#now();
    }

    #enter(player, room) {
        this.#player = player;
        this.#show(room);
        this.#selected = undefined;
    }
}