export class GameSession {
    #service;
    #player;
    #room;

    constructor(service) {
        this.#service = service;
    }

    async create(player) {
        this.#enter(player, await this.#service.createRoom(player));
    }

    async join(code, player) {
        this.#enter(player, await this.#service.joinRoom(code.trim().toUpperCase(), player));
    }

    async refresh() {
        this.#room = await this.#service.getRoom(this.#room.code);
    }

    get room() {
        return this.#room;
    }

    get playsBlack() {
        return this.#player === this.#room.black;
    }

    get isMyTurn() {
        return this.#room.status === "IN_PROGRESS" && this.#room.turn === this.#player;
    }

    #enter(player, room) {
        this.#player = player;
        this.#room = room;
    }
}